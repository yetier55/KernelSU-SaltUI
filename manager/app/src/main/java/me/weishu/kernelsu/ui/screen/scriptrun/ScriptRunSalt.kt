@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.scriptrun

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemArrowType
import com.moriafly.salt.ui.ItemContainer
import com.moriafly.salt.ui.ItemDivider
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.ItemSwitcher
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.screen.BasicScreen
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.script.PreparedScript
import me.weishu.kernelsu.data.script.ScriptParam
import me.weishu.kernelsu.ui.component.salt.SaltLoadingContent
import me.weishu.kernelsu.ui.component.salt.SaltScrollColumn
import me.weishu.kernelsu.ui.component.salt.SaltTextField
import me.weishu.kernelsu.ui.util.ShellHighlightColors
import me.weishu.kernelsu.ui.util.rememberShellHighlight

@Composable
internal fun ScriptRunSalt(
    state: ScriptRunUiState,
    actions: ScriptRunActions,
) {
    BasicScreen(
        onBack = actions.onBack,
        title = stringResource(R.string.script_run_title),
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
    ) { contentPadding ->
        val prepared = state.prepared
        when {
            state.phase == ScriptRunPhase.FAILED -> {
                SaltScrollColumn(
                    contentPadding = contentPadding,
                    modifier = Modifier.imePadding(),
                ) {
                    ScriptErrorCard(state)
                    if (state.offerInstall) {
                        InstallAnywaySalt(actions)
                    }
                }
            }

            prepared == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                ) {
                    SaltLoadingContent(text = stringResource(R.string.script_preparing))
                }
            }

            else -> {
                SaltScrollColumn(
                    contentPadding = contentPadding,
                    modifier = Modifier.imePadding(),
                ) {
                    ScriptInfoSalt(state, prepared, actions)
                    ParamsFormSalt(state, prepared, actions)
                    SourceSectionSalt(prepared)
                    Button(
                        onClick = actions.onRun,
                        text = stringResource(R.string.script_run),
                        enabled = state.canRun,
                        appearance = ButtonAppearance.Filled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SaltTheme.dimens.padding, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScriptErrorCard(state: ScriptRunUiState) {
    RoundedColumn {
        ItemContainer(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = stringResource(R.string.script_error_title),
                    color = SaltTheme.colors.error,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = state.error.orEmpty(),
                    color = SaltTheme.colors.text,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun ScriptInfoSalt(
    state: ScriptRunUiState,
    prepared: PreparedScript,
    actions: ScriptRunActions,
) {
    val context = LocalContext.current
    val manifest = prepared.manifest
    RoundedColumn {
        ItemContainer(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = manifest.name,
                    color = SaltTheme.colors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = scriptSubtitle(manifest.id, manifest.version, manifest.versionCode),
                    color = SaltTheme.colors.subText,
                    fontSize = 13.sp,
                )
                if (manifest.author.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${stringResource(R.string.module_author)}: ${manifest.author}",
                        color = SaltTheme.colors.subText,
                        fontSize = 13.sp,
                    )
                }
                if (manifest.description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = manifest.description,
                        color = SaltTheme.colors.text,
                        fontSize = 14.sp,
                    )
                }
            }
        }
        ItemDivider()
        Item(
            onClick = {},
            text = stringResource(R.string.script_notice),
            sub = lastRunText(context, state.lastRun),
            arrowType = ItemArrowType.None,
        )
    }
    if (state.offerInstall) {
        InstallAnywaySalt(actions)
    }
}

@Composable
private fun InstallAnywaySalt(actions: ScriptRunActions) {
    RoundedColumn {
        ItemContainer(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = stringResource(R.string.script_local_notice),
                    color = SaltTheme.colors.text,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = actions.onInstallAsModule,
                    text = stringResource(R.string.script_install_anyway),
                    appearance = ButtonAppearance.Subtle,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ParamsFormSalt(
    state: ScriptRunUiState,
    prepared: PreparedScript,
    actions: ScriptRunActions,
) {
    val params = prepared.params.params
    if (params.isEmpty()) return
    Text(
        text = stringResource(R.string.script_params),
        color = SaltTheme.colors.subText,
        fontSize = 13.sp,
        modifier = Modifier.padding(
            start = SaltTheme.dimens.padding,
            top = 6.dp,
            bottom = 2.dp,
        ),
    )
    RoundedColumn {
        params.forEachIndexed { index, param ->
            if (index > 0) {
                ItemDivider()
            }
            val value = state.values[param.key] ?: param.defaultValue
            val error = state.errors[param.key]
            when (param) {
                is ScriptParam.Bool -> ItemSwitcher(
                    state = value == "true",
                    onChange = { actions.onValueChange(param.key, it.toString()) },
                    text = param.label,
                    sub = param.description,
                )

                is ScriptParam.Choice -> {
                    val selectedLabel = param.options.firstOrNull { it.value == value }
                        ?.let { it.label ?: it.value }
                        ?: param.options.firstOrNull()?.let { it.label ?: it.value }
                        ?: value
                    ItemDropdown(
                        text = param.label,
                        value = selectedLabel,
                        enabled = param.options.isNotEmpty(),
                        sub = param.description,
                    ) {
                        val dropdownState = this@ItemDropdown.state
                        param.options.forEach { option ->
                            PopupMenuItem(
                                onClick = {
                                    dropdownState.dismiss()
                                    actions.onValueChange(param.key, option.value)
                                },
                                selected = option.value == value,
                                text = option.label ?: option.value,
                            )
                        }
                    }
                }

                is ScriptParam.Text, is ScriptParam.Integer -> {
                    val errorText = error?.let { paramErrorText(param, it) }
                    ItemContainer(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                text = param.label,
                                color = SaltTheme.colors.text,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            SaltTextField(
                                value = value,
                                onValueChange = { actions.onValueChange(param.key, it) },
                                hint = "",
                                isError = error != null,
                                keyboardOptions = if (param is ScriptParam.Integer) {
                                    KeyboardOptions(keyboardType = integerKeyboardType(param))
                                } else {
                                    KeyboardOptions.Default
                                },
                            )
                            val supporting = errorText ?: param.description
                            if (!supporting.isNullOrEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = supporting,
                                    color = if (errorText != null) SaltTheme.colors.error else SaltTheme.colors.subText,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceSectionSalt(prepared: PreparedScript) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val sourceBackground = SaltTheme.colors.subBackground
    val highlightColors = remember(sourceBackground) { ShellHighlightColors.forBackground(sourceBackground) }
    RoundedColumn {
        Item(
            onClick = { expanded = !expanded },
            text = stringResource(R.string.script_source),
            sub = if (prepared.actionSourceTruncated) stringResource(R.string.script_source_truncated) else null,
            arrowType = ItemArrowType.Arrow,
        )
        if (expanded) {
            val source = rememberShellHighlight(prepared.actionSource, highlightColors)
            SelectionContainer {
                Text(
                    text = source,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    softWrap = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}
