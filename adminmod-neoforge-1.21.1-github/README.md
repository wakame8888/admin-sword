# Admin Mod (NeoForge 1.21.1)

## GitHub Actions で自動ビルド（PC環境構築不要）
1. この zip を展開し、中のファイル（`.github/` を含む）をすべて新しい GitHub リポジトリのルートにアップロード（Push）します。
2. リポジトリの **Actions** タブを開き、`Build NeoForge 1.21.1 Mod` の完了を待ちます（`workflow_dispatch` で手動実行も可能）。
3. Artifacts の **`adminmod-1.21.1-jar`** をダウンロードし、中にある `adminmod-1.0.0.jar` を Minecraft / CurseForge / Prism Launcher の `mods/` フォルダに入れてください。

## ローカルでビルドする場合
1. Gradle 8.8+ と Java 21 を用意（または NeoForge 1.21.1 MDK の `gradlew` を配置）。
2. `./gradlew build`（または `gradle build`）を実行。
3. `build/libs/adminmod-1.0.0.jar` を `mods/` フォルダに入れます。

## 操作方法
- 入手：クリエイティブタブ **Admin Mod** または `/adminmod give`（OPレベル4）
- 左クリック：6層抹殺（保護有効時は完全キャンセル）
- 右クリック（エンティティ）：保護フラグ `[Protected: ON]` / `[Protected: OFF]` トグル（永続保存・マルチ同期）
- 見た目：Admin Sword を手に持って保護対象にクロスヘアを合わせている間だけ強制発光
