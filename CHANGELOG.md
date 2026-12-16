# 更新日志

每发布一个版本，在此新增一节 `## <tag>`，Release 发布时自动取该节作为发布说明。

## v1.2-honor-alin.1

### 本版更新信息

- 新增荣耀 ALIN-LGRP1-CHN 9.0.0.230 内核 profile
  `5.10.236-android12-9-g4b262e5255ed`（multicast_waiter 路线，
  recommend_shizuku=1），由官方 OTA boot.img 静态推导，候选未真机验证。
- 适配 KernelSU：KMI `android12-5.10`，管理器用 KernelSU v3.3.2，
  提权后由 `ksud late-load --kmi android12-5.10` 加载。
- App 流程：检测 Shizuku 权限 → 设备/内核适配检测 → 通过后一键提权 →
  显示日志；日志支持复制与导出为文本文件。
- 云端构建优化：ONDK/Gradle/Cargo 缓存命中后不再重复下载，
  砍掉 macOS/Windows/Pre-release 无关任务；每发布一次更新一次版本号
  （tag 注入 versionName，versionCode 为 git 提交数）。
- 资产：签名 arm64 APK、单独的 profile `.conf`、SHA256SUMS。

### 使用顺序

1. 先装 KernelSU 管理器 v3.3.2（不用刷 boot）。
2. 启动 Shizuku，打开 LSPrivilege，点击状态卡授权。
3. 确认内核适配通过后点击执行；日志可复制/导出回传。

### 风险

- profile 尚未真机验证，可能失败或重启；请备份、冷机测试、
  一次开机只运行一次，失败后重启再试并回传导出日志。
- 临时 root / KernelSU LKM 仅本次开机有效。
