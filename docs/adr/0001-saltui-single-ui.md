# 统一为 SaltUI 单一界面并保留 miuix-nav 薄路由容器

本 fork 将 KernelSU Manager 原本的 Material3 / Miuix 双套界面（含 `UiMode` 与 `*Material.kt` / `*Miuix.kt` 分支）整体替换为唯一的 SaltUI 实现，以收敛维护成本并形成一致视觉；但刻意保留 `miuix-nav` 作为纯路由状态容器（沿用 `Route`、`Navigator`、`resultBus` 与 `IntentDispatcher`），从而不重写页面回传结果、Parcel 路由参数及 `zip`/`ksu://` 外部唤起协议。保留 `androidx.compose.material3` 底层依赖仅用于主题色桥接与封装底层原语，不作为业务页面的可见 UI 组件。
