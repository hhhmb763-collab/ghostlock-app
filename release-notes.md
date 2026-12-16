# LSPrivilege v1.2-honor-alin.1 — 荣耀 ALIN 9.0.0.230 / KernelSU 候选适配

## 适配目标

- 固件：`ALIN-LGRP1-CHN 9.0.0.230`（MagicOS 9.0.0.230）
- 内核：`5.10.236-android12-9-g4b262e5255ed`（必须与 `uname -r` 精确一致）
- 路线：GhostLock / LSPrivilege（CVE-2026-43499，multicast_waiter）临时提权 → KernelSU 管理器 `ksud late-load`（KMI `android12-5.10`）
- 架构：arm64

## 本版内容

- 新增荣耀 ALIN 内核 profile（内置于 APK，另附单独的 `.conf` 文件）。
  profile 由官方 OTA `boot.img` 静态推导：kallsyms 恢复、init_task/init_cred
  数据锚点、remove_waiter / task_blocks_on_rt_mutex / copy_process /
  seccomp_set_mode_filter / __secure_computing 等关键函数反汇编交叉验证。
- App 流程：检测 Shizuku 状态并请求授权 → 检测设备与内核适配 →
  适配通过后点击执行一键提权 → 实时显示日志。
- 日志页新增导出按钮：可复制日志，也可导出为文本文件保存到任意位置。

## 使用顺序

1. 先安装 KernelSU 管理器（缺 `ksud` 时只能拿到 uid 0，不会加载 KernelSU）。
2. 启动 Shizuku，打开 LSPrivilege，点击顶部状态卡授权。
3. 确认内核显示适配通过后，点击执行。
4. 成功后打开 KernelSU 管理器确认已加载；日志可复制/导出回传。

## 风险与说明（重要）

- **本 profile 尚未真机验证**，属于候选适配。几何错误可能导致提权失败、
  黑屏或重启。请先备份重要数据，冷机（刚重启）状态下测试，
  一次开机只运行一次，失败后先重启再重试。
- 临时 root 与 KernelSU LKM 仅本次开机有效，重启后需重新执行。
- 若失败，请导出日志回传，并注明是第几阶段失败、是否重启。
