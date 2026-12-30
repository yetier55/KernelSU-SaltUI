@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.component.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.ItemSwitcher
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.dialog.BasicDialog
import com.moriafly.salt.ui.dialog.InputDialog
import com.moriafly.salt.ui.popup.PopupMenuItem
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.profile.Capabilities
import me.weishu.kernelsu.profile.Groups
import me.weishu.kernelsu.toRawFlags
import me.weishu.kernelsu.toRootProfileFlags
import me.weishu.kernelsu.ui.component.profile.dialogs.MultiSelectDialog
import me.weishu.kernelsu.ui.component.profile.dialogs.SingleSelectDialog
import me.weishu.kernelsu.ui.component.salt.SaltTextField
import me.weishu.kernelsu.ui.util.listAppProfileTemplates
import me.weishu.kernelsu.ui.util.setSepolicy
import me.weishu.kernelsu.ui.viewmodel.getTemplateInfoById

@Composable
internal fun AppProfileConfigSalt(
    modifier: Modifier = Modifier,
    fixedName: Boolean,
    enabled: Boolean,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    Column(modifier = modifier) {
        if (!fixedName) {
            var showNameDialog by remember { mutableStateOf(false) }
            var nameDraft by remember { mutableStateOf(profile.name) }
            RoundedColumn {
                Item(
                    onClick = {
                        if (enabled) {
                            nameDraft = profile.name
                            showNameDialog = true
                        }
                    },
                    text = stringResource(R.string.profile_name),
                    sub = profile.name,
                    enabled = enabled,
                )
            }
            if (showNameDialog) {
                InputDialog(
                    onDismissRequest = { showNameDialog = false },
                    onConfirm = {
                        onProfileChange(profile.copy(name = nameDraft))
                        showNameDialog = false
                    },
                    onChange = { nameDraft = it },
                    title = stringResource(R.string.profile_name),
                    text = nameDraft,
                    hint = stringResource(R.string.profile_name),
                )
            }
        }

        RoundedColumn {
            ItemSwitcher(
                state = if (enabled) profile.umountModules else Natives.isDefaultUmountModules(),
                onChange = {
                    onProfileChange(
                        profile.copy(
                            umountModules = it,
                            nonRootUseDefault = false,
                        )
                    )
                },
                text = stringResource(R.string.profile_umount_modules),
                sub = stringResource(R.string.profile_umount_modules_summary),
                enabled = enabled,
            )
        }
    }
}

@Composable
internal fun RootProfileConfigSalt(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    Column(modifier = modifier) {
        IdPanel(
            enabled = enabled,
            uid = profile.uid,
            gid = profile.gid,
            onUidChange = { onProfileChange(profile.copy(uid = it, rootUseDefault = false)) },
            onGidChange = { onProfileChange(profile.copy(gid = it, rootUseDefault = false)) },
        )

        val selectedGroups = profile.groups.mapNotNull { gid ->
            Groups.entries.find { it.gid == gid }
        }
        GroupsPanel(
            enabled = enabled,
            selected = selectedGroups,
            onSelectionChange = { selection ->
                onProfileChange(
                    profile.copy(
                        groups = selection.map { it.gid },
                        rootUseDefault = false,
                    )
                )
            },
        )

        val selectedCaps = profile.capabilities.mapNotNull { cap ->
            Capabilities.entries.find { it.cap == cap }
        }
        CapsPanel(
            enabled = enabled,
            selected = selectedCaps,
            onSelectionChange = { selection ->
                onProfileChange(
                    profile.copy(
                        capabilities = selection.map { it.cap },
                        rootUseDefault = false,
                    )
                )
            },
        )

        MountNamespacePanel(
            enabled = enabled,
            namespace = profile.namespace,
            onNamespaceChange = {
                onProfileChange(profile.copy(namespace = it, rootUseDefault = false))
            },
        )

        RootFlagsPanel(
            enabled = enabled,
            selected = profile.flags.toRootProfileFlags(),
            onSelectionChange = { flags ->
                onProfileChange(profile.copy(flags = flags.toRawFlags()))
            },
        )

        SELinuxPanel(
            enabled = enabled,
            context = profile.context,
            rules = profile.rules,
            onSELinuxChange = { domain, rules ->
                onProfileChange(
                    profile.copy(
                        context = domain,
                        rules = rules,
                        rootUseDefault = false,
                    )
                )
            },
        )
    }
}

@Composable
private fun IdPanel(
    enabled: Boolean,
    uid: Int,
    gid: Int,
    onUidChange: (Int) -> Unit,
    onGidChange: (Int) -> Unit,
) {
    var editTarget by remember { mutableStateOf<Int?>(null) }
    var draft by remember { mutableStateOf("") }
    val parsed = draft.toIntOrNull()
    val valid = parsed != null && parsed >= 0

    RoundedColumn {
        Item(
            onClick = {
                draft = uid.toString()
                editTarget = 0
            },
            text = "UID",
            sub = uid.toString(),
            enabled = enabled,
        )
        Item(
            onClick = {
                draft = gid.toString()
                editTarget = 1
            },
            text = "GID",
            sub = gid.toString(),
            enabled = enabled,
        )
    }

    editTarget?.let { target ->
        BasicDialog(onDismissRequest = { editTarget = null }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (target == 0) "UID" else "GID",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                SaltTextField(
                    value = draft,
                    onValueChange = { value ->
                        draft = value
                    },
                    hint = if (target == 0) "UID" else "GID",
                    isError = !valid,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                )
                if (!valid) {
                    Text(
                        text = "Enter a non-negative integer (0..Int.MAX_VALUE)",
                        color = SaltTheme.colors.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { editTarget = null },
                        text = stringResource(android.R.string.cancel),
                        modifier = Modifier.weight(1f),
                        appearance = ButtonAppearance.Plain,
                    )
                    Button(
                        onClick = {
                            val value = draft.toIntOrNull()
                            if (value != null && value >= 0) {
                                if (target == 0) onUidChange(value) else onGidChange(value)
                                editTarget = null
                            }
                        },
                        text = stringResource(R.string.confirm),
                        modifier = Modifier.weight(1f),
                        enabled = valid,
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupsPanel(
    enabled: Boolean,
    selected: List<Groups>,
    onSelectionChange: (Set<Groups>) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val groups = remember {
        Groups.entries.sortedWith(
            compareBy<Groups> {
                when (it) {
                    Groups.ROOT -> 0
                    Groups.SYSTEM -> 1
                    Groups.SHELL -> 2
                    else -> Int.MAX_VALUE
                }
            }.then(compareBy { it.name })
        )
    }

    if (showDialog) {
        MultiSelectDialog(
            title = stringResource(R.string.profile_groups),
            subtitle = "${selected.size} / 32",
            items = groups,
            selectedItems = selected.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { it.desc },
            maxSelection = 32,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog = false },
        )
    }

    RoundedColumn {
        Item(
            onClick = { showDialog = true },
            text = stringResource(R.string.profile_groups),
            sub = if (selected.isEmpty()) "None" else selected.joinToString(", ") { it.display },
            enabled = enabled,
        )
    }
}

@Composable
private fun CapsPanel(
    enabled: Boolean,
    selected: Collection<Capabilities>,
    onSelectionChange: (Set<Capabilities>) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val capabilities = remember { Capabilities.entries.sortedBy { it.display } }

    if (showDialog) {
        MultiSelectDialog(
            title = stringResource(R.string.profile_capabilities),
            subtitle = "${selected.size} / ${Capabilities.entries.size}",
            items = capabilities,
            selectedItems = selected.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { it.desc },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog = false },
        )
    }

    RoundedColumn {
        Item(
            onClick = { showDialog = true },
            text = stringResource(R.string.profile_capabilities),
            sub = if (selected.isEmpty()) "None" else selected.joinToString(", ") { it.display },
            enabled = enabled,
        )
    }
}

@Composable
private fun MountNamespacePanel(
    enabled: Boolean,
    namespace: Int,
    onNamespaceChange: (Int) -> Unit,
) {
    val inheritedLabel = stringResource(R.string.profile_namespace_inherited)
    val globalLabel = stringResource(R.string.profile_namespace_global)
    val individualLabel = stringResource(R.string.profile_namespace_individual)
    val options = listOf(0 to inheritedLabel, 1 to globalLabel, 2 to individualLabel)
    val selectedLabel = options.firstOrNull { it.first == namespace }?.second ?: options[0].second

    RoundedColumn {
        ItemDropdown(
            text = stringResource(R.string.profile_namespace),
            value = selectedLabel,
            enabled = enabled,
        ) {
            options.forEach { (value, label) ->
                PopupMenuItem(
                    onClick = {
                        onNamespaceChange(value)
                        state.dismiss()
                    },
                    selected = value == namespace,
                    text = label,
                )
            }
        }
    }
}

@Composable
private fun RootFlagsPanel(
    enabled: Boolean,
    selected: List<Natives.Profile.RootProfileFlag>,
    onSelectionChange: (List<Natives.Profile.RootProfileFlag>) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val flags = remember { Natives.Profile.RootProfileFlag.entries.sortedBy { it.display } }
    val flagDescriptions = HashMap<Natives.Profile.RootProfileFlag, String>()
    for (flag in flags) {
        flagDescriptions[flag] = stringResource(flag.desc)
    }

    if (showDialog) {
        MultiSelectDialog(
            title = stringResource(R.string.profile_flags),
            subtitle = "${selected.size} / ${flags.size}",
            items = flags,
            selectedItems = selected.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { flagDescriptions[it] },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = { onSelectionChange(it.toList()) },
            onDismiss = { showDialog = false },
        )
    }

    RoundedColumn {
        Item(
            onClick = { showDialog = true },
            text = stringResource(R.string.profile_flags),
            sub = if (selected.isEmpty()) "None" else selected.joinToString(", ") { it.display },
            enabled = enabled,
        )
    }
}

@Composable
private fun SELinuxPanel(
    enabled: Boolean,
    context: String,
    rules: String,
    onSELinuxChange: (domain: String, rules: String) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    RoundedColumn {
        Item(
            onClick = { showDialog = true },
            text = stringResource(R.string.profile_selinux_context),
            sub = context.ifEmpty { "-" },
            enabled = enabled,
        )
    }

    if (showDialog) {
        var currentDomain by remember { mutableStateOf(context) }
        var currentRules by remember { mutableStateOf(rules) }
        val isDomainValid = remember(currentDomain) { SELinuxDomainRegex.matches(currentDomain) }
        val rulesValidity = rememberSepolicyValidity(currentRules)

        BasicDialog(onDismissRequest = { showDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
            ) {
                Text(
                    text = stringResource(R.string.profile_selinux_context),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    SaltTextField(
                        value = currentDomain,
                        onValueChange = { currentDomain = it },
                        hint = stringResource(R.string.profile_selinux_domain),
                        isError = !isDomainValid,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    if (!isDomainValid) {
                        Text(
                            text = "Invalid SELinux domain",
                            color = SaltTheme.colors.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SaltTextField(
                        value = currentRules,
                        onValueChange = { currentRules = it },
                        hint = stringResource(R.string.profile_selinux_rules),
                        isError = rulesValidity == false,
                        modifier = Modifier.heightIn(min = 96.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    )
                    if (rulesValidity == false) {
                        Text(
                            text = "Invalid SELinux rules",
                            color = SaltTheme.colors.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { showDialog = false },
                        text = stringResource(android.R.string.cancel),
                        modifier = Modifier.weight(1f),
                        appearance = ButtonAppearance.Plain,
                    )
                    Button(
                        onClick = {
                            onSELinuxChange(currentDomain, currentRules)
                            showDialog = false
                        },
                        text = stringResource(R.string.confirm),
                        modifier = Modifier.weight(1f),
                        enabled = isDomainValid && rulesValidity == true,
                    )
                }
            }
        }
    }
}

private data class TemplateOption(val id: String, val name: String)

@Composable
internal fun TemplateConfigSalt(
    modifier: Modifier = Modifier,
    profile: Natives.Profile,
    onViewTemplate: (id: String) -> Unit = {},
    onManageTemplate: () -> Unit = {},
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val profileTemplates = listAppProfileTemplates()
    val noTemplates = profileTemplates.isEmpty()
    val template = profile.rootTemplate.orEmpty()

    if (noTemplates) {
        RoundedColumn(modifier = modifier) {
            Item(
                onClick = onManageTemplate,
                text = stringResource(R.string.app_profile_template_create),
                sub = stringResource(R.string.profile_template),
            )
        }
        return
    }

    var showDialog by remember { mutableStateOf(false) }
    val templateOptions = remember(profileTemplates) {
        profileTemplates.map { TemplateOption(it, it) }
    }
    val selectedOption = templateOptions.firstOrNull { it.id == template } ?: templateOptions[0]

    if (showDialog) {
        SingleSelectDialog(
            title = stringResource(R.string.profile_template),
            items = templateOptions,
            selectedItem = selectedOption,
            itemTitle = { it.name },
            onConfirm = { selected ->
                val tid = selected.id
                val templateInfo = getTemplateInfoById(tid)
                if (templateInfo != null && setSepolicy(tid, templateInfo.rules.joinToString("\\n"))) {
                    onProfileChange(
                        profile.copy(
                            rootTemplate = tid,
                            rootUseDefault = false,
                            uid = templateInfo.uid,
                            gid = templateInfo.gid,
                            groups = templateInfo.groups,
                            capabilities = templateInfo.capabilities,
                            context = templateInfo.context,
                            namespace = templateInfo.namespace,
                        )
                    )
                }
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }

    RoundedColumn(modifier = modifier) {
        Item(
            onClick = { showDialog = true },
            text = stringResource(R.string.profile_template),
            sub = template.ifEmpty { selectedOption.name },
        )
        if (template.isNotEmpty()) {
            Item(
                onClick = { onViewTemplate(template) },
                text = stringResource(R.string.app_profile_template_view),
                sub = template,
            )
        }
        Item(
            onClick = onManageTemplate,
            text = stringResource(R.string.settings_profile_template),
        )
    }
}
