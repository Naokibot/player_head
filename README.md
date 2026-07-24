# PlayerHeadsLite 1.0.0

Spigot 1.21.1 向けの軽量な独立プラグインです。

## 機能

### /phead <プレイヤー名>
- 実行者はプレイヤー限定
- 必要権限: `playerheads.use`
- オンラインプレイヤーは現在の PlayerProfile を使用
- オフライン名は `PlayerProfile#update()` で非同期取得
- `PLAYER_HEAD` に対象プレイヤーのプロフィールを設定
- 表示名: `§e<プレイヤー名> の頭`
- インベントリ満杯時は足元にドロップ

### プレイヤー死亡時の頭ドロップ
- 他プレイヤーが原因の死亡に対応
- Mobが原因の死亡に対応
- 矢などの間接攻撃は `DamageSource#getCausingEntity()` で攻撃元を判定
- 自然死・落下・溶岩など、原因Entityがない死亡は対象外
- ドロップ確率は `config.yml` で設定可能
- 初期値は100%
- keepInventory環境でも頭だけ直接ドロップ

## ビルド

Java 21 と Gradle を使用する場合:

```bash
gradle build
```

生成JAR:

```text
build/libs/PlayerHeadsLite-1.0.0.jar
```

## 設定

`src/main/resources/config.yml` を参照してください。
