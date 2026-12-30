package me.weishu.kernelsu.ui.component.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.weishu.kernelsu.Natives

@Composable
fun AppProfileConfig(
    modifier: Modifier = Modifier,
    fixedName: Boolean,
    enabled: Boolean,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    AppProfileConfigSalt(
        modifier = modifier,
        fixedName = fixedName,
        enabled = enabled,
        profile = profile,
        onProfileChange = onProfileChange,
    )
}

@Composable
fun RootProfileConfig(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    RootProfileConfigSalt(
        modifier = modifier,
        enabled = enabled,
        profile = profile,
        onProfileChange = onProfileChange,
    )
}

@Composable
fun TemplateConfig(
    modifier: Modifier = Modifier,
    profile: Natives.Profile,
    onViewTemplate: (id: String) -> Unit = {},
    onManageTemplate: () -> Unit = {},
    onProfileChange: (Natives.Profile) -> Unit
) {
    TemplateConfigSalt(
        modifier = modifier,
        profile = profile,
        onViewTemplate = onViewTemplate,
        onManageTemplate = onManageTemplate,
        onProfileChange = onProfileChange,
    )
}
