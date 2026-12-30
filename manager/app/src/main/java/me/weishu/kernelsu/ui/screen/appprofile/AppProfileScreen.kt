@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.appprofile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.ItemOuterTitle
import com.moriafly.salt.ui.ItemSwitcher
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.popup.PopupActionMenu
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.popup.popupMenuAnchor
import com.moriafly.salt.ui.popup.rememberPopupMenuAnchor
import com.moriafly.salt.ui.screen.BasicScreen
import kotlinx.coroutines.launch
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.profile.AppProfileConfig
import me.weishu.kernelsu.ui.component.profile.RootProfileConfig
import me.weishu.kernelsu.ui.component.profile.TemplateConfig
import me.weishu.kernelsu.ui.component.salt.SaltScrollColumn
import me.weishu.kernelsu.ui.component.salt.SaltTag
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.util.forceStopApp
import me.weishu.kernelsu.ui.util.getSepolicy
import me.weishu.kernelsu.ui.util.launchApp
import me.weishu.kernelsu.ui.util.listAppProfileTemplates
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.util.restartApp
import me.weishu.kernelsu.ui.util.setSepolicy
import me.weishu.kernelsu.ui.viewmodel.SuperUserViewModel
import me.weishu.kernelsu.ui.viewmodel.getTemplateInfoById

@Composable
fun AppProfileScreen(uid: Int) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: SuperUserViewModel = viewModel()
    val appGroupState = remember(uid) {
        derivedStateOf {
            viewModel.uiState.value.groupedApps.find { it.uid == uid } ?: SuperUserViewModel.getGroupedApp(uid)
        }
    }
    val appGroup = appGroupState.value
    val primaryAppInfo = appGroup?.primary
    if (primaryAppInfo == null) {
        LaunchedEffect(Unit) {
            navigator.pop()
        }
        return
    }

    val packageName = primaryAppInfo.profileKey
    val sharedUserId = remember(uid) {
        primaryAppInfo.packageInfo.sharedUserId
            ?: appGroup.apps.firstOrNull { it.packageInfo.sharedUserId != null }?.packageInfo?.sharedUserId
            ?: ""
    }

    val initialProfile = remember(uid, packageName, primaryAppInfo.special) {
        Natives.getAppProfile(packageName, uid).let {
            if (primaryAppInfo.special) it.copy(allowSu = false) else it
        }.also {
            if (it.allowSu && !primaryAppInfo.special) {
                it.rules = getSepolicy(packageName)
            }
        }
    }
    var profile by rememberSaveable(uid, packageName) {
        mutableStateOf(initialProfile)
    }

    val failToUpdateAppProfile = stringResource(R.string.failed_to_update_app_profile).format(primaryAppInfo.label)
    val failToUpdateSepolicy = stringResource(R.string.failed_to_update_sepolicy).format(primaryAppInfo.label)
    val suNotAllowed = stringResource(R.string.su_not_allowed).format(primaryAppInfo.label)

    fun showMessage(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val state = AppProfileUiState(
        uid = uid,
        packageName = packageName,
        profile = profile,
        appGroup = appGroup,
        sharedUserId = sharedUserId,
    )

    val actions = AppProfileActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onLaunchApp = ::launchApp,
        onForceStopApp = ::forceStopApp,
        onRestartApp = ::restartApp,
        onViewTemplate = { templateId ->
            getTemplateInfoById(templateId)?.let { info ->
                navigator.push(Route.TemplateEditor(info, true))
            }
        },
        onManageTemplate = {
            navigator.push(Route.AppProfileTemplate)
        },
        onProfileChange = { updatedProfile ->
            scope.launch {
                val profileToSave = if (primaryAppInfo.special) {
                    updatedProfile.copy(allowSu = false)
                } else {
                    updatedProfile
                }
                if (profileToSave.allowSu) {
                    if (uid < 2000 && uid != 1000) {
                        showMessage(suNotAllowed)
                        return@launch
                    }
                    if (!profileToSave.rootUseDefault
                        && profileToSave.rules.isNotEmpty()
                        && !primaryAppInfo.special
                        && !setSepolicy(profileToSave.name, profileToSave.rules)
                    ) {
                        showMessage(failToUpdateSepolicy)
                        return@launch
                    }
                }
                if (!Natives.setAppProfile(profileToSave)) {
                    showMessage(failToUpdateAppProfile)
                } else {
                    profile = profileToSave
                    viewModel.loadAppList()
                }
            }
        },
    )

    val showActions = !state.isUidGroup && !state.appGroup.primary.isWebViewZygote
    BasicScreen(
        onBack = actions.onBack,
        title = stringResource(R.string.profile),
        toolButtons = {
            if (showActions) {
                val anchor = rememberPopupMenuAnchor()
                var expanded by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .popupMenuAnchor(anchor)
                        .clickable { anchor.open { expanded = true } },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.settings),
                        tint = SaltTheme.colors.text,
                    )
                }
                PopupActionMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    anchor = anchor,
                    items = {
                        item(
                            text = { Text(stringResource(R.string.launch_app)) },
                            onClick = {
                                expanded = false
                                actions.onLaunchApp(state.packageName, state.uid / 100000)
                            },
                        )
                        item(
                            text = { Text(stringResource(R.string.force_stop_app)) },
                            onClick = {
                                expanded = false
                                actions.onForceStopApp(state.packageName, state.uid / 100000)
                            },
                        )
                        item(
                            text = { Text(stringResource(R.string.restart_app)) },
                            onClick = {
                                expanded = false
                                actions.onRestartApp(state.packageName, state.uid / 100000)
                            },
                        )
                    },
                )
            }
        },
        modifier = Modifier.fillMaxSize().background(SaltTheme.colors.background),
    ) { contentPadding ->
        AppProfileSaltBody(
            state = state,
            actions = actions,
            contentPadding = contentPadding,
        )
    }
}

@Composable
private fun AppProfileSaltBody(
    state: AppProfileUiState,
    actions: AppProfileActions,
    contentPadding: androidx.compose.foundation.layout.PaddingValues,
) {
    val profile = state.profile
    val primary = state.appGroup.primary
    val isRootGranted = !primary.special && profile.allowSu
    val userId = state.uid / 100000
    val appId = state.uid % 100000
    val packageLabel = if (state.isUidGroup) "" else primary.displayIdentifier
    val appLabel = if (state.isUidGroup) ownerNameForUid(primary.uid) else primary.label
    val appVersionName = if (state.isUidGroup) "" else (primary.packageInfo.versionName ?: "")
    val appVersionCode = if (state.isUidGroup) 0L else primary.packageInfo.longVersionCode
    val sharedUserId = if (state.isUidGroup) state.sharedUserId else ""
    val groupSummary = stringResource(R.string.group_contains_apps, state.appGroup.apps.size)

    val initialRootMode = when {
        profile.rootUseDefault -> Mode.Default
        profile.rootTemplate != null -> Mode.Template
        else -> Mode.Custom
    }
    var rootMode by rememberSaveable { mutableStateOf(initialRootMode) }
    val nonRootMode = if (profile.nonRootUseDefault) Mode.Default else Mode.Custom
    val mode = if (isRootGranted) rootMode else nonRootMode

    fun applyMode(nextMode: Mode) {
        if (isRootGranted) {
            when (nextMode) {
                Mode.Default, Mode.Custom -> {
                    actions.onProfileChange(
                        profile.copy(
                            rootUseDefault = nextMode == Mode.Default,
                            rootTemplate = null,
                        )
                    )
                    rootMode = nextMode
                }

                Mode.Template -> {
                    val templates = listAppProfileTemplates()
                    if (templates.isNotEmpty()) {
                        val selected = profile.rootTemplate ?: templates[0]
                        val info = getTemplateInfoById(selected)
                        if (info != null && setSepolicy(selected, info.rules.joinToString("\\n"))) {
                            actions.onProfileChange(
                                profile.copy(
                                    rootUseDefault = false,
                                    rootTemplate = selected,
                                    uid = info.uid,
                                    gid = info.gid,
                                    groups = info.groups,
                                    capabilities = info.capabilities,
                                    context = info.context,
                                    namespace = info.namespace,
                                )
                            )
                        } else if (profile.rootTemplate != selected || profile.rootUseDefault) {
                            actions.onProfileChange(
                                profile.copy(
                                    rootUseDefault = false,
                                    rootTemplate = selected,
                                )
                            )
                        }
                        rootMode = Mode.Template
                    }
                }
            }
        } else {
            actions.onProfileChange(profile.copy(nonRootUseDefault = nextMode == Mode.Default))
        }
    }

    SaltScrollColumn(contentPadding = contentPadding) {
        RoundedColumn {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIconImage(
                    packageInfo = primary.packageInfo,
                    label = primary.label,
                    modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = appLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                    when {
                        primary.special -> Text(
                            text = packageLabel,
                            fontSize = 12.sp,
                            color = SaltTheme.colors.subText,
                        )

                        !state.isUidGroup -> {
                            Text(
                                text = "$appVersionName ($appVersionCode)",
                                fontSize = 12.sp,
                                color = SaltTheme.colors.subText,
                            )
                            Text(
                                text = packageLabel,
                                fontSize = 12.sp,
                                color = SaltTheme.colors.subText,
                            )
                        }

                        else -> {
                            if (sharedUserId.isNotEmpty()) {
                                Text(
                                    text = sharedUserId,
                                    fontSize = 12.sp,
                                    color = SaltTheme.colors.subText,
                                )
                            }
                            Text(
                                text = groupSummary,
                                fontSize = 12.sp,
                                color = SaltTheme.colors.subText,
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    if (userId != 0) {
                        SaltTag(text = "USER $userId")
                        Spacer(Modifier.height(4.dp))
                        SaltTag(text = "UID $appId")
                    } else {
                        SaltTag(text = "UID ${state.uid}")
                    }
                }
            }
        }

        if (!primary.special) {
            RoundedColumn {
                ItemSwitcher(
                    state = isRootGranted,
                    onChange = { actions.onProfileChange(profile.copy(allowSu = it)) },
                    text = stringResource(R.string.superuser),
                    iconPainter = rememberVectorPainter(Icons.Filled.Security),
                )
            }
        }

        RoundedColumn {
            ItemDropdown(
                text = stringResource(R.string.profile),
                value = mode.text,
            ) {
                Mode.entries.forEach { option ->
                    if (option != Mode.Template || isRootGranted) {
                        PopupMenuItem(
                            onClick = {
                                applyMode(option)
                                this@ItemDropdown.state.dismiss()
                            },
                            selected = option == mode,
                            text = option.text,
                        )
                    }
                }
            }
        }

        if (isRootGranted) {
            if (mode == Mode.Template) {
                TemplateConfig(
                    profile = profile,
                    onViewTemplate = actions.onViewTemplate,
                    onManageTemplate = actions.onManageTemplate,
                    onProfileChange = actions.onProfileChange,
                )
            }
            if (mode == Mode.Custom) {
                RootProfileConfig(
                    enabled = true,
                    profile = profile,
                    onProfileChange = actions.onProfileChange,
                )
            }
        } else {
            AppProfileConfig(
                fixedName = true,
                profile = profile,
                enabled = mode == Mode.Custom,
                onProfileChange = actions.onProfileChange,
            )
        }

        if (state.isUidGroup) {
            ItemOuterTitle(text = stringResource(R.string.app_profile_affects_following_apps))
            RoundedColumn {
                state.appGroup.apps.forEach { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        AppIconImage(
                            packageInfo = app.packageInfo,
                            label = app.label,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = app.label, fontSize = 15.sp, maxLines = 1)
                            Text(
                                text = app.displayIdentifier,
                                fontSize = 12.sp,
                                color = SaltTheme.colors.subText,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
