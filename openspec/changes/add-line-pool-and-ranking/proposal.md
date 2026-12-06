# Proposal

## Why

自己和朋友用的 Android TV / 电视盒子观影 App，形态对标 TVBox。FongMi/TV 已经解决了配置接入、站源搜索、播放、直播和失败降级，但没有回答最关键的问题：**同一部片这么多线路，哪一条内容是对的、哪一条真的快**。用户只能在站源和线路之间手动试。

这个变更把「线路」变成一等公民：把同一部片跨站源的线路聚合成一个池，先判定内容是否正确、再实测速度，让用户一点就播到正确且最快的线路。

## What Changes

- **基线**：Fork `FongMi/TV`（GPLv3），`applicationId` 改为 `com.tuntv.app`，新增 tag 触发的 CI 构建与签名。
- **线路候选池**：同一部片在多个站源的线路进入同一池子；站源降级为线路属性，用户不再需要按站源选择。
- **正确性判定**：标题归一化 + 年份/演员匹配 + 集名/序号映射 + 真实分片可播探测 + HLS 时长合理性；置信度 ≥70 才可自动选，低置信度进「可能相关」，用户可拉黑错误线路。
- **测速**：快速档（清单 TTFB + 512KB）用于排名，确认档（1.5MB）用于点播前复核；EWMA 平滑；成功缓存 30 分钟、失败 3 分钟。
- **搜索页重构**：搜索结果按标题聚类成卡片，卡片内直接列出排名后的线路与速度，主按钮「播放最快」；不按站源逐条追加，重排不抢遥控器焦点。
- **详情页**：线路区改为跨站聚合池，主按钮「播放最快」。
- **播放**：点播前复核第一名；60 秒内连续 2 次缓冲 >3 秒时自动切到健康线路并保留进度；续播优先历史线路，但通过健康检查才使用。
- **源市场**：远程可更新的仓/配置索引，首装引导导入；同一时刻只激活一个配置（不做多配置同时合并）。
- **数据与设置**：Room v37 新增 `line_probe`、`line_blocklist`；新增线路与测速设置项。

**不做**：多配置同时加载合并、全站源后台巡检、内容托管、账号与支付。

## Capabilities

### New Capabilities

- `line-discovery`: 跨站源发现同一部片的线路候选，完成标题聚类、内容正确性校验、集映射与错误线路黑名单。
- `line-speed`: 对线路做真实分片测速，维护 EWMA 排名、两档采样、缓存与预算/并发/取消策略。
- `line-playback`: 以「播放最快」起播、线路面板换源、卡顿自动切换、续播映射与失败降级。
- `source-catalog`: 远程源索引、首装导入、单激活配置切换与可选可达性检测。

### Modified Capabilities

无。项目此前没有 OpenSpec 规格。

## Impact

- **UI（leanback）**：`CollectActivity` / `CollectFragment` / `CollectAdapter`（搜索结果改为标题卡）、`VideoActivity`（线路聚合区）、播放器线路面板与设置页。
- **新增包**：`com.fongmi.android.tv.line`（归一化、聚类、集映射、候选构建、探测、排名、缓存、调度）。
- **复用**：`SiteApi.searchContent` / `detailContent` / `playerContent`、`VodFallbackPolicy`、`Episode.getScore()`、`History`、现有 OkHttp 与爬虫加载器。
- **数据库**：`AppDatabase` 36→37，新增两张表与迁移。
- **构建/分发**：`applicationId`、CI workflow、签名 Secrets；GPLv3 源码公开。
- **无服务端**：源索引是静态 JSON，托管在仓库 Pages / jsDelivr；App 不依赖自建后端。
