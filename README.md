# 影視TV

Android TV、手機、平板都能用，支援本地檔案與網址播放。

[使用指南](https://fongmi.github.io/TV) · [討論群組](https://t.me/fongmi_official)

## 主要功能

- **瀏覽**：分類篩選、跨站搜尋、收藏、播放記錄與無痕模式。
- **播放**：倍速、字幕、彈幕、片段跳過、畫中畫與背景音訊。
- **直播**：分組選台、節目表、頻道收藏與線路切換。
- **操作**：電視遙控器、手機手勢、DLNA 投放與接收。
- **互通**：網頁遙控、檔案傳輸、記錄同步與 Android Auto。

爬蟲開發說明與 Java、Python、QuickJS 範例見 [CatVodSpider](https://github.com/FongMi/CatVodSpider)。

## Star History

<a href="https://www.star-history.com/?repos=FongMi%2FTV&amp;type=date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=FongMi/TV&amp;type=date&amp;theme=dark" />
    <img alt="FongMi/TV Star History" src="https://api.star-history.com/chart?repos=FongMi/TV&amp;type=date" />
  </picture>
</a>

---

# TunTV

TunTV 是 [FongMi/TV](https://github.com/FongMi/TV) 的个人 fork，用于自己和朋友使用。目标是把「同一部片的多条线路」做成一个候选池：先判断内容是否正确，再实测速度，搜索页和详情页直接给出排名后的线路与「播放最快」。

- 产品与技术设计：`docs/superpowers/specs/2026-12-06-tuntv-design.md`
- 本次变更的规格与任务：`openspec/changes/add-line-pool-and-ranking/`

## 与上游的关系

- 基线：FongMi/TV `5.9.2`（GPLv3），默认分支 `fongmi`，保留 `upstream` remote 以便合并。
- 应用包名改为 `com.tuntv.app`，可以与官方 FongMi 同时安装。
- 不做应用商店分发；GPLv3 要求向使用者提供完整源码。

## 构建

环境：JDK 21、Android SDK 37。`app/build.gradle` 会强制读取根目录的 `local.properties`，debug 构建也使用 release 签名。

```properties
sdk.dir=/path/to/android-sdk
storeFile=/absolute/path/to/tuntv.keystore
keyAlias=tuntv
storePassword=your-password
```

```bash
./gradlew assembleLeanbackRelease
```

产物：`app/build/outputs/apk/leanback/release/leanback-arm64_v8a.apk` 与 `leanback-armeabi_v7a.apk`。

CI 见 `.github/workflows/android.yml`：push `v*` tag 或手动触发，构建 leanback 两个 ABI 并上传/发布 APK。签名 Secrets：

- `KEYSTORE_BASE64`：keystore 的 base64
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`

未配置 Secrets 时会生成一次性临时签名，只适合验证构建，不适合长期升级。

## 自动更新与运行时模块

- 应用内更新读取 Gradle 属性 `tuntvUpdateRepo`（默认 `TunTV/Release`）。发版时 Release assets 名称必须是 `leanback-arm64_v8a.apk` 和 `leanback-armeabi_v7a.apk`，tag 使用 `vX.Y.Z`。
- Python / QuickJS / Node.js 等运行时模块目录默认沿用上游 `FongMi/Release`，可用 `-PtvRuntimeCatalog=<url>` 覆盖。

## 许可

GPLv3。分发 APK 时请同时公开对应源码，并保留上游版权声明。

> 说明：上游源码不包含 `app/libs/lib-mpvplayer-release.aar` 与 `lib-decoder-ffmpeg-release.aar`（被 `.gitignore` 排除）。本 fork 的 CI 在没有这两个文件时会跳过 MPV 校验并以 ExoPlayer 构建；需要 MPV 硬解时，把两个 AAR 放到 `app/libs/` 再构建。
