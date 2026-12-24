package com.example.adminmod.util;

import com.example.adminmod.mixin.EntityAccessor;
import com.example.adminmod.mixin.LivingEntityAccessor;
import com.example.adminmod.mixin.PersistentEntitySectionManagerAccessor;
import com.example.adminmod.mixin.ServerLevelAccessor;
import com.example.adminmod.protection.ProtectionManager;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.entity.PartEntity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ObliterationEngine {
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);
    private static final Set<UUID> BLOCKED_TOTEM_UUIDS = new HashSet<>();

    private ObliterationEngine() {}

    public static boolean isObliterating() {
        return ACTIVE.get();
    }

    public static boolean shouldCancelTotem(LivingEntity entity) {
        return ACTIVE.get() || BLOCKED_TOTEM_UUIDS.contains(entity.getUUID());
    }

    public static void execute(ServerLevel level, Player attacker, Entity rawTarget) {
        if (ProtectionManager.isProtected(rawTarget)) {
            return;
        }

        ACTIVE.set(true);
        try {
            Entity primary = rawTarget;
            if (rawTarget instanceof PartEntity<?> part && part.getParent() != null) {
                primary = part.getParent();
                if (ProtectionManager.isProtected(primary)) {
                    return;
                }
            }

            Set<Entity> targets = new HashSet<>();
            targets.add(rawTarget);
            targets.add(primary);

            if (primary.isMultipartEntity() && primary.getParts() != null) {
                for (PartEntity<?> p : primary.getParts()) {
                    if (p != null && !ProtectionManager.isProtected(p)) {
                        targets.add(p);
                    }
                }
            }

            AABB sweepBox = primary.getBoundingBox().inflate(2.5D);
            List<Entity> nearby = level.getEntities(attacker, sweepBox, e ->
                    !(e instanceof Player) && !ProtectionManager.isProtected(e));
            targets.addAll(nearby);

            for (Entity target : targets) {
                if (target instanceof Player || ProtectionManager.isProtected(target)) {
                    continue;
                }
                obliterateSingle(level, attacker, target);
            }
        } finally {
            ACTIVE.set(false);
        }
    }

    @SuppressWarnings("unchecked")
    private static void obliterateSingle(ServerLevel level, Player attacker, Entity target) {
        UUID uuid = target.getUUID();
        BLOCKED_TOTEM_UUIDS.add(uuid);

        // Layer 1: Maximum piercing damage
        target.invulnerableTime = 0;
        DamageSource source = level.damageSources().genericKill();
        if (target instanceof LivingEntity living) {
            living.invulnerableTime = 0;
            living.hurtTime = 0;
            living.hurt(source, Float.MAX_VALUE);
        } else {
            target.hurt(source, Float.MAX_VALUE);
        }

        // Layer 2: Direct HP / state rewrite
        if (target instanceof LivingEntity living) {
            try {
                living.getEntityData().set(LivingEntityAccessor.adminmod$getDataHealthId(), 0.0F);
                living.setHealth(0.0F);
            } catch (Throwable ignored) {}
            living.deathTime = 20;
            living.hurtTime = 0;
            ((LivingEntityAccessor) living).adminmod$setDead(true);
            try {
                living.die(source);
            } catch (Throwable ignored) {}
        }

        // Layer 3: Force remove / discard
        target.stopRiding();
        target.ejectPassengers();
        try {
            target.remove(Entity.RemovalReason.KILLED);
        } catch (Throwable ignored) {}
        try {
            target.setRemoved(Entity.RemovalReason.KILLED);
        } catch (Throwable ignored) {}
        try {
            target.discard();
        } catch (Throwable ignored) {}
        ((EntityAccessor) target).adminmod$setRemovalReason(Entity.RemovalReason.DISCARDED);

        // Layer 4: Remove directly from ServerLevel tick & tracking lists
        ServerLevelAccessor levelAcc = (ServerLevelAccessor) level;
        levelAcc.adminmod$getEntityTickList().remove(target);
        level.getChunkSource().removeEntity(target);

        PersistentEntitySectionManager<Entity> manager = levelAcc.adminmod$getEntityManager();
        PersistentEntitySectionManagerAccessor<Entity> managerAcc =
                (PersistentEntitySectionManagerAccessor<Entity>) manager;

        try {
            managerAcc.adminmod$stopTicking(target);
        } catch (Throwable ignored) {}
        try {
            managerAcc.adminmod$stopTracking(target);
        } catch (Throwable ignored) {}

        managerAcc.adminmod$getVisibleEntityStorage().remove(target);
        managerAcc.adminmod$getKnownUuids().remove(uuid);

        long sectionKey = SectionPos.asLong(target.blockPosition());
        EntitySection<Entity> section = managerAcc.adminmod$getSectionStorage().getSection(sectionKey);
        if (section != null) {
            section.remove(target);
        }

        ((EntityAccessor) target).adminmod$setLevelCallback(EntityInLevelCallback.NULL);

        // Layer 6: Erase persistent NBT & tags
        try {
            target.getPersistentData().getAllKeys().clear();
        } catch (Throwable ignored) {}
        try {
            target.getTags().clear();
        } catch (Throwable ignored) {}
        target.setCustomName(null);
        target.setNoGravity(true);
        target.setInvisible(true);

        BLOCKED_TOTEM_UUIDS.remove(uuid);
    }
}
