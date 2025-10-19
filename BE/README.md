# BCC

サーバ(BijinCloudCasting)

- Java 8
- Gradle 4.7
- Spring Boot 2.0.2.RELEASE

### ローカルデバッグ起動 | local debug

```
./gradlew bcc:bootRun
```
### 本番用起動 | production boot

```
gradle bootBcc
```

### Jarファイル生成 | build Jar file

```
./gradlew bcc:build
```

### クリーン | clean

```
./gradlew clean
```

### Entity 作成方法 | how to make entity

```
cd gc-common
mvn hibernate3:hbm2java
```

### zip ダウンロード時の注意 | download zip

```
macで行う場合は
chromeからダウンロードすること
if download on Mac, please use Chrome
```

以上
