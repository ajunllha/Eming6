# 王牌战争

- 基于 KernelSU 上游本地克隆（aa2bf79）改的管理器，显示名「王牌战争」，包名 `com.wangpai.bhuhw47d`
- 黑红 AMOLED：卡密验证页（仅 UI/本地演示，可跳过）、主页工作中+四宫格（终端/文件管理/模块/日志）+系统信息、终端页（绿色输出、软重启/重启/SELinux、输入框，内含超级用户切换）、底栏 首页/终端/模块/我的
- 文件管理：root `ls -la` 浏览；日志映射原 Sulog；超级用户/模块核心保留
- 全 KMI 9 个矩阵不变；正式签名：用仓库 secrets KEYSTORE/KEYSTORE_PASSWORD/KEY_ALIAS/KEY_PASSWORD（机主自己的 key，需在 Eming6 仓库填同样 4 个），内核信任槽由该 key 派生，只认 com.wangpai.bhuhw47d+机主签名；无 secrets 构建直接报错
- 二进制文件以 .b64 文本存放，CI 用 scripts/restore-binaries.sh 还原并重建 uapi 软链（快照推送文本限制）
- 本地已验证：866 文件 13.6MB、YAML 合法、restore 脚本还原 busybox md5 一致；真机未验证，CI 未跑
- 内核只认自己面具：throne 只 crown 包名精确等于 `com.wangpai.bhuhw47d` 且签名匹配机主正式 key（EXPECTED_SIZE/HASH 信任槽，由 secrets keystore 派生）的面具；其他包名同签名、其他 KSU 面具不给 root。包名在 Kbuild/ksud/manager 三处硬固定，CI 输入改不了；debug 参数不能 crown；开机全量重扫。
