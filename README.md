# KernelSU SaltUI 管理器

基于官方 KernelSU 改造的管理器分支：使用 **SaltUI 3.1.0** 单一界面实现，配合独立包名、个人发布证书与编译期配对的自编译 LKM，并通过本仓库的 GitHub Releases 提供版本更新检查。

## 上游来源与参考项目

本项目站在以下开源项目的基础上构建，在此明确注明来源与致谢：

1. **上游主仓库：[tiann/kernelSU](https://github.com/tiann/kernelSU)**
   - 基于上游提交 `747fc27` 改造，许可证为 **GPL-3.0**（见仓库根目录 `LICENSE`）。
   - 内核接口、UAPI、验签逻辑与完整功能态门控严格对齐官方原版，不针对 KernelSU-Next、SukiSU 等第三方分支做兼容。
   - 仅修改管理器与相关构建/CI 配置，不提供 GKI 内核镜像编译产物；`ksud` 与内核驱动业务源码逻辑保持上游设计。
2. **UI 组件库：[Moriafly/SaltUI](https://github.com/Moriafly/SaltUI)**
   - 使用 Maven 预编译包 `io.github.moriafly:salt-ui:3.1.0`。
   - 路由保留 `miuix-nav`（`0.9.5-rc07`）作为纯路由状态容器，不引入 Miuix UI 组件。
3. **个人证书配对 LKM 方案参考：[ItosEO/KernelSU](https://github.com/ItosEO/KernelSU)**
   - 参考其个人版「编译 LKM 时传入管理器包名与证书大小/哈希，并将配套 `.ko` 内嵌进 `ksud`」的配对思路，解决自签独立包名管理器无法被官方内核模块识别的问题。
   - 本项目界面为独立的单一 SaltUI 实现，未引入其 COUI 组件或双/三界面模式切换。

## 功能与改造要点

- **单一 SaltUI 界面**：移除 Material / Miuix 双套渲染、`UiMode` 界面切换与遗留旧组件；保留 `miuix-nav` 路由容器（`Route` / `Navigator` / `NavDisplay` / 结果回传与外部 `Intent` 分发）。基础库只保留主题色桥接所需的 Material3 依赖。
- **独立身份与共存**：`applicationId` 与 `namespace` 分离（包名 `me.weishu.kernelsu.salt`，应用名 `KernelSU Salt`，代码 `namespace` 保持 `me.weishu.kernelsu`），可与官方包名管理器同时安装。
- **证书配对 LKM 与版本号对齐**：
  - 编译 `kernelsu.ko` 时传入与发布 APK 相同的 `KSU_PACKAGE_NAME=me.weishu.kernelsu.salt`、证书 DER 字节大小 `KSU_EXPECTED_SIZE`、证书 SHA-256 `KSU_EXPECTED_HASH`，以及显式的 `KSU_VERSION`。
  - `ksud` 交叉编译时传同名 `KSU_PACKAGE_NAME`，并把这套自编译的各 KMI `.ko` 内嵌进二进制。
  - APK 使用固定的本地个人证书做 **v2-only** 签名（内核只解析 v2 签名块且拒绝意外签名块）。管理器 `versionCode` 与内核 `KSU_VERSION` 使用同一个数值（对齐上游 `30000 + 提交数` 的编号规则），版本一致时不会误报「内嵌 LKM 更新」。
- **保留原版受限态门控**：`isFullFeatured()` 逻辑保持原版定义，不伪造 `isManager`。当手机运行的内核模块还不认本包名与证书时，主 Pager 锁定为单页、底栏隐藏，只显示受限首页提示；这是预期行为。一旦刷入本 APK 内嵌的配套 LKM 并重启加载，即成为受信管理器并显示完整功能。
- **Releases 自更新**：首页「发现新版本」请求本仓库的 `releases/latest` 公开接口（无需在 App 内置 token），根据 Release 资产文件名解析 `versionCode`，更新弹窗展示 Release 更新日志（长文本内部可滚动、底部确认按钮可见），点确认后打开资产下载地址由浏览器下载。
- **细节体验**：
  - Monet 开关与 `keyColor == 0` 联动：开启使用壁纸动态 Monet 取色，关闭使用固定 Salt 蓝（`#0470E6`）；选择自定义种子色时自动同步 Monet 开关状态。
  - 模块页参考原版清晰结构：顶栏左侧模块仓库、右侧搜索与排序菜单（刷新项在菜单内），搜索按需展开；右下角安装模块悬浮按钮；独立模块卡片内操作按钮左右分组，长按 Action / WebUI 按钮创建快捷方式。
  - 刷入日志页贴近原版布局（顶栏标题与保存日志、整页等宽日志自动滚底、成功时右下角悬浮按钮），悬浮按钮点击后收缩为圆形并显示转圈加载图标。

## 下载、安装与回退

- **下载地址**：<https://github.com/yetier55/KernelSU-SaltUI/releases/latest>
- **当前发布证书指纹（公开验签信息）**：
  - 主题名：`CN=KernelSU SaltUI`
  - 证书 SHA-256：`ccca37fc39c96116b16d30f9dee5984526712a03e64b89e1561c7dc47780d3e1`
  - 证书 DER 长度：`733` 字节（`0x02dd`）
  - 签名方案：仅 APK Signature Scheme v2

### 首次安装使用

1. 下载并安装 Release 中的 APK。若手机上曾安装过使用其他证书签名的同名包（例如早期调试包），因 Android 签名校验限制需先卸载旧包；本仓库正式 Release 之间共用同一私钥签名，可直接覆盖安装。
2. 若设备当前运行的仍是官方原版 LKM：进入官方管理器给 `KernelSU Salt` 授予普通超级用户权限（用于获取 root shell 去修补启动分区），然后打开 `KernelSU Salt`，点首页状态卡进入「安装」页，选「直接安装（推荐）」刷入内嵌的配套 LKM 并重启。
3. 重启加载配套 LKM 后，内核只识别包名 `me.weishu.kernelsu.salt` 加本证书签名的管理器。此时官方原版管理器会变为非受信状态（显示「未安装」类提示属上游原版在非受信时的显示逻辑），模块目录与已授出的 root 名单仍然保留，在 `KernelSU Salt` 中管理即可。

> 刷写 `boot` / `init_boot` 前请先备份原厂分区镜像，并确认内嵌模块与设备 KMI 匹配。当前构建内嵌 9 组 KMI：`android12-5.10`、`android13-5.10`、`android13-5.15`、`android14-5.15`、`android14-6.1`、`android15-6.6`、`android16-6.12`、`android17-6.18-kg5`、`android17-6.18-kg6`。

### 回退到官方管理器

用官方管理器重新执行原版安装，或用你备份的原厂启动分区通过 fastboot 刷回，即可恢复官方 `me.weishu.kernelsu` 管理器的受信身份；随后可卸载 `me.weishu.kernelsu.salt`。

## 签名私钥与仓库安全说明

- **私钥与口令永不进仓库、不上云**：发布签名私钥文件和口令配置仅保存在构建者本地离线目录，不提交 git，不配置到 GitHub Secrets。GitHub Actions 只负责编译不含任何密钥的内核模块 `.ko`；管理器 APK 在本地完成构建与签名后，才上传至 Release 附件。
- **仓库内的证书哈希与大小是公开验签参数**：它们用于让内核识别指定证书，不能用于反推出私钥或伪造签名。
- **私钥的保管责任**：请勿删除或随意重新生成签名私钥。一旦换用新私钥，必须重新编译匹配证书哈希的 LKM 并卸载手机旧包重装；日常维护请务必对本地私钥做离线备份。

## 构建要点

### 工具链要求（基础版本红线与上游保持一致）

- JDK 21；Android SDK `platforms;android-37.2`、`build-tools;37.0.0`、`ndk;30.0.16248370`、`cmake;3.22.1`
- Kotlin `2.5.0`、AGP `9.5.3`、Compose BOM `2026.12.00`（未擅自升级）
- Rust `stable-x86_64-pc-windows-gnu` 宿主工具链（本机无 MSVC 时避免默认 msvc 目标）加 `aarch64-linux-android` 目标，配合 MSYS2 MinGW `gcc` / `binutils`（含 `as.exe`、`dlltool.exe` 及其运行库）

### 1. 编译自配对 LKM

在 GitHub Actions 手动运行 `.github/workflows/saltui-lkm.yml`（内部调用上游 `build-lkm.yml` / `ddk-lkm.yml` 容器流程），传入：

- `package_name`：`me.weishu.kernelsu.salt`
- `expected_size`：发布证书 DER 长度的十六进制（例如 `0x02dd`）
- `expected_hash`：发布证书 SHA-256（小写 hex）
- `kernel_version`：本次发布要使用的整数版本号（与下一步 APK 的 `versionCode` 保持一致）

下载产物中各 `aarch64-*-lkm` 目录下的 `<kmi>_kernelsu.ko`，放入 `userspace/ksud/bin/aarch64/`（替换旧 `.ko` 后先清构建缓存再编 `ksud`，因为资源压缩嵌入有缓存要求）。

### 2. 交叉编译 ksud（务必处理换行符）

Windows 本机若 Git 开启了 `core.autocrlf=true`，`installer.sh` 与 Rust 源码中的内嵌 shell 字符串可能被签出为 CRLF，编进 `ksud` 后会导致模块安装脚本报 `illegal mode` 或语法错误。**每次编译前请将 `userspace/` 下的 `.rs`、`.sh` 等文本统一规范为 LF 换行**，然后在以下环境变量下执行 release 交叉编译（另外准备官方 `ksuinit-aarch64` 放入 `userspace/ksud/bin/aarch64/ksuinit`）：

- `KSU_PACKAGE_NAME=me.weishu.kernelsu.salt`
- `RUSTUP_TOOLCHAIN=stable-x86_64-pc-windows-gnu`
- `ANDROID_NDK_HOME`、`LIBCLANG_PATH` 指向 NDK LLVM 路径
- `PATH` 前置 MSYS2 `mingw64/bin`
- 先用 `python scripts/setup_cargo_config.py --ndk-root <NDK路径> --api-level 26 --force` 生成 Cargo 配置
- 执行 `cargo build --target aarch64-linux-android --release --manifest-path userspace/ksud/Cargo.toml`，把产物复制为 `manager/app/src/main/jniLibs/arm64-v8a/libksud.so`

### 3. 构建并本地签名 APK

在 `manager/` 下执行 `assembleRelease`（开启 R8 与资源压缩），传入：

- `-PKSU_PACKAGE_NAME=me.weishu.kernelsu.salt`
- `-PKSU_NAME=KernelSU Salt`
- `-PKSU_VERSION_CODE=<与第 1 步 kernel_version 相同的整数>`
- 通过 Gradle 属性或 `ORG_GRADLE_PROJECT_*` 环境变量提供 `KEYSTORE_FILE`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`（仅本地环境变量传入，不写进构建脚本仓库）。

注意：国内直连 Maven Central 可能出现 Java TLS 握手被重置，需在 `JAVA_TOOL_OPTIONS` 中配置本地代理并使用 `--no-daemon` 构建，避免复用旧 daemon 丢失代理参数。

## 许可证

本仓库源码沿用上游许可证 **GNU General Public License v3.0 (GPL-3.0)**，详见根目录 `LICENSE`。上游 KernelSU 与 SaltUI 等组件的版权归各自原作者所有。
