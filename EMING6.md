# 惡名6

- 基于 KernelSU 上游本地克隆（aa2bf79）改的管理器，显示名「惡名6」，包名 `com.eming6.c5uya83k`
- 黑红 AMOLED：卡密验证页（仅 UI/本地演示，可跳过）、主页工作中+四宫格（终端/文件管理/模块/日志）+系统信息、终端页（绿色输出、软重启/重启/SELinux、输入框，内含超级用户切换）、底栏 首页/终端/模块/我的
- 文件管理：root `ls -la` 浏览；日志映射原 Sulog；超级用户/模块核心保留
- 全 KMI 9 个矩阵不变；无仓库 secrets，CI 改为每轮临时 key 签名，manager 与同轮 LKM 配对，每轮签名不同不能覆盖升级
- 二进制文件以 .b64 文本存放，CI 用 scripts/restore-binaries.sh 还原并重建 uapi 软链（快照推送文本限制）
- 本地已验证：866 文件 13.6MB、YAML 合法、restore 脚本还原 busybox md5 一致；真机未验证，CI 未跑
