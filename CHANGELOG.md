# 更新日志

每发布一个版本，在此新增一节 `## <tag>`，Release 发布时自动取该节作为发布说明。

## v1.2-honor-alin.5

### 本版更新信息

- 根据自动上传的 Issue #1 日志：alin.4 仍 W1 写失败。
  `waiter_off` 回到提取器静态几何值 128（alin.2/4 的 160
  与 compact_waiter 传递 bug 混杂，未能单变量验证；
  compact 已在 alin.3/4 修复，本版单独验证 128）。
- 版本号随 tag 更新：versionName `1.2-honor-alin.5`。

### 使用顺序

1. 关于页检测更新下载安装，或手动覆盖安装。
2. 重启冷机，启动 Shizuku 后执行；失败自动上传日志。

### 风险

- 候选适配，未真机验证成功；一次开机只跑一次。

## v1.2-honor-alin.4

### 本版更新信息

- 修复 alin.3 构建报错：profile 顶层 `compact_waiter` 不被校验
  接受（unknown top-level key），已移除；compact 传递靠 alin.3
  的 Kotlin 映射修正（route 节字段直达 native）。
- 新增内置更新检测：关于页「检测更新」查 GitHub Releases，
  有新版可直接下载 APK 并拉起安装。
- 新增报错日志自动上传 GitHub：关于页填入自己的 fine-grained
  Token（仅本仓库 Issues 读写）并开启开关后，提权失败自动
  创建 Issue 上传日志，不用再手动复制。
- 版本号随 tag 更新：versionName `1.2-honor-alin.4`。

### 使用顺序

1. 覆盖安装本版 APK，重启冷机后测试提权。
2. 关于页可检测更新；填 Token 后报错自动上传。

### 风险

- 仍为候选适配，尚未真机验证成功；失败请重启再试。
- 临时 root / KernelSU LKM 仅本次开机有效。

## v1.2-honor-alin.3

### 本版更新信息

- 修复真机仍报 `Write 1 failed` 的真因：`compact_waiter=1` 写在
  profile 的 route 节里，但编码时被映射成 `mcast.compact_waiter`，
  native 的 kernel 节读不到，payload 一直按 6.6 非 compact 布局
  构建，W1 写不进去。现修正 Kotlin 映射（multicast 的
  compact_waiter 直达顶层），profile 顶层也补上该字段。
- `waiter_off=160` 保持不变（逐函数栈帧复核值）。
- 版本号随 tag 更新：versionName `1.2-honor-alin.3`。

### 使用顺序

1. 覆盖安装本版 APK。
2. 重启手机冷机，启动 Shizuku，打开 LSPrivilege 授权。
3. 确认适配通过后点击执行；一次开机只跑一次，日志可复制/导出。

### 风险

- 仍为候选适配，尚未真机验证成功；可能失败或重启，
  请备份后冷机测试，失败回传导出日志。
- 临时 root / KernelSU LKM 仅本次开机有效。

## v1.2-honor-alin.2

### 本版更新信息

- 修复真机报错 `Write 1 failed`（W1 SELinux 写失败）：上一版
  `waiter_off=128` 少算 32 字节，multicast 路线干净完成但 stamp
  没落到 waiter 的 task/lock 上。按本机内核逐函数栈帧复核
  （setsockopt 链深度 0x380、futex 链深度 0x2e0），修正为
  `waiter_off=160`。
- 删除其他所有设备 profile（90 个文件，含 5.15/6.1/6.6/6.12
  模板与 credential/kernelsnitch 6x 配置），仅适配 OTA 链接的
  荣耀 ALIN-LGRP1-CHN 9.0.0.230 一台设备；共享的 execution
  调参配置保留（native 解码需要）。
- 版本号随 tag 更新：versionName `1.2-honor-alin.2`。

### 使用顺序

1. 覆盖安装本版 APK（KernelSU 管理器 v3.3.2 已装可跳过）。
2. 重启手机冷机后，启动 Shizuku，打开 LSPrivilege 授权。
3. 确认适配通过后点击执行；一次开机只跑一次，日志可复制/导出。

### 风险

- 仍为候选适配：waiter_off 修正基于静态栈帧复核 + 上一版真机
  日志，尚未真机验证成功；可能失败或重启，请备份后冷机测试，
  失败回传导出日志。
- 临时 root / KernelSU LKM 仅本次开机有效。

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
