package com.example.adminmod.client;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientProtectionCache {
    private static final Set<Integer> PROTECTED_ENTITY_IDS = ConcurrentHashMap.newKeySet();

    private ClientProtectionCache() {}

    public static void set(int entityId, boolean isProtected) {
        if (isProtected) {
            PROTECTED_ENTITY_IDS.add(entityId);
        } else {
            PROTECTED_ENTITY_IDS.remove(entityId);
        }
    }

    public static boolean isProtected(int entityId) {
        return PROTECTED_ENTITY_IDS.contains(entityId);
    }

    public static void clear() {
        PROTECTED_ENTITY_IDS.clear();
    }
}
