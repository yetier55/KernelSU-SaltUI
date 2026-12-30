# KernelSU SaltUI 管理器

本上下文定义在官方 KernelSU 基础上构建、仅采用 SaltUI 视觉语言的 Android 管理器所涉及的核心领域概念。

## Language

**管理器 (Manager)**:
获得**官方内核**信任并用于管理 root 授权、模块和内核配置的 Android 应用。
_Avoid_: 通用 root 工具、第三方内核分支控制台

**官方内核 (Official Kernel)**:
上游 `tiann/kernelSU` 的原版内核及其标准接口与功能集，是本管理器唯一对齐的内核目标。
_Avoid_: KernelSU-Next、SukiSU-Ultra 等第三方分支内核

**完整功能态 (Full-featured)**:
管理器被**官方内核**识别为受信管理器、接口版本匹配且 root 通道可用时的运行状态。
_Avoid_: 已安装即受信

**受限态 (Non-manager mode)**:
管理器未被**官方内核**识别为受信管理器、因而不满足完整功能态条件的运行状态；沿用原版门控，仅展示非完整功能态允许的首页内容。
_Avoid_: 闪退态、root 授权态

**内嵌 LKM 资源 (Bundled LKM assets)**:
随**管理器**的 `ksud` 一同分发、用于在手机上修补 boot 分区的 `ksuinit` 与各 KMI 内核模块集合；属于打包的官方预编译资产，区别于在电脑上编译生成的 GKI 内核或 `boot.img` 镜像。
_Avoid_: 本地编译内核镜像
