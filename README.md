# minecraft-tsuicam-adapter

Minecraft（Fabric + Visor）を tsuicam のカメラに対応させる mod です。カメラの位置から見た映像を Spout2 で送ります。
Minecraft 26.3 と Visor 0.6.1 で動作を確認しています。

## ビルド

[tsuicam-adapter-kit](https://github.com/tsuicam/tsuicam-adapter-kit) が必要です。`kit/` にサブモジュールとして入っているので、取得には `git clone --recursive` を使ってください。`TsuicamKit.dll` は含まれないので、`kit/README.md` の手順でビルドして、`kit/bin/TsuicamKit.dll` に置きます。

```
gradlew build
```

`build\libs` にできた jar を `mods` に入れます。DLL は jar の中に入ります。

## 使い方

Visor のミラーモードを **Third Person** にします。

設定は `config/tsuicam_minecraft.properties` です。ゲームを閉じてから書き換えてください。

| 項目 | 内容 |
|---|---|
| `port` | 受信ポート（初期値 39570） |
| `offsetX/Y/Z`, `yawOffsetDeg` | カメラ位置と向きの補正 |
| `showAvatar` | `false` で自分のアバターを消す（手に持った物は残る） |
| `spoutEnabled` | `false` で Spout2 の送信を止める |

## ライセンス

MIT（`LICENSE`）。Gradle Wrapper（`gradlew`, `gradlew.bat`, `gradle/wrapper/`）は Apache License 2.0 です。
