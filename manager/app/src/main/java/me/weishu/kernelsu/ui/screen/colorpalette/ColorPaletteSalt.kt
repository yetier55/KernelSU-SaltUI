@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.colorpalette

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Style
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.dynamiccolor.ColorSpec
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.ItemSlider
import com.moriafly.salt.ui.ItemSwitcher
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.ScreenCard
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.salt.SaltTag
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.theme.PaletteStyle
import me.weishu.kernelsu.ui.theme.effectiveFor
import me.weishu.kernelsu.ui.theme.keyColorOptions
import kotlin.math.roundToInt

@Composable
fun ColorPaletteScreenSalt(
    state: ColorPaletteUiState,
    actions: ColorPaletteScreenActions,
) {
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val currentKeyColor = uiState.keyColor
    val colorStyle = state.currentPaletteStyle
    val colorSpec = state.currentColorSpec

    BasicScreen(
        onBack = actions.onBack,
        title = stringResource(R.string.settings_theme),
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
        ) {
            item(key = "preview") {
                ThemePreviewSalt(colorStyle = colorStyle, colorMode = currentColorMode)
            }

            item(key = "colorMode") {
                val systemLabel = stringResource(R.string.settings_theme_mode_system)
                val lightLabel = stringResource(R.string.settings_theme_mode_light)
                val darkLabel = stringResource(R.string.settings_theme_mode_dark)
                val amoledLabel = "$darkLabel (AMOLED)"
                val modeOptions = listOf(
                    ColorMode.SYSTEM to systemLabel,
                    ColorMode.LIGHT to lightLabel,
                    ColorMode.DARK to darkLabel,
                    ColorMode.DARK_AMOLED to amoledLabel,
                )
                val currentModeLabel = when {
                    currentColorMode == ColorMode.DARK_AMOLED -> amoledLabel
                    currentColorMode.isSystem -> systemLabel
                    currentColorMode.isDark -> darkLabel
                    else -> lightLabel
                }

                ScreenCard(header = stringResource(R.string.settings_theme)) {
                    ItemDropdown(
                        text = stringResource(R.string.settings_theme),
                        sub = stringResource(R.string.settings_theme_summary),
                        value = currentModeLabel,
                    ) {
                        modeOptions.forEach { (mode, label) ->
                            PopupMenuItem(
                                onClick = {
                                    actions.onSetColorMode(mode)
                                    this@ItemDropdown.state.dismiss()
                                },
                                selected = mode == currentColorMode ||
                                    (mode != ColorMode.DARK_AMOLED && currentColorMode != ColorMode.DARK_AMOLED &&
                                        mode.value == currentColorMode.toNonMonetMode()),
                                text = label,
                            )
                        }
                    }
                    ItemSwitcher(
                        state = uiState.miuixMonet,
                        onChange = actions.onSetMiuixMonet,
                        text = stringResource(R.string.settings_monet),
                    )
                }
            }

            item(key = "seedColors") {
                val colorLabels = listOf(
                    stringResource(R.string.color_red),
                    stringResource(R.string.color_pink),
                    stringResource(R.string.color_purple),
                    stringResource(R.string.color_deep_purple),
                    stringResource(R.string.color_indigo),
                    stringResource(R.string.color_blue),
                    stringResource(R.string.color_cyan),
                    stringResource(R.string.color_teal),
                    stringResource(R.string.color_green),
                    stringResource(R.string.color_yellow),
                    stringResource(R.string.color_amber),
                    stringResource(R.string.color_orange),
                    stringResource(R.string.color_brown),
                    stringResource(R.string.color_blue_grey),
                    stringResource(R.string.color_sakura),
                )
                val allColors = listOf(0) + keyColorOptions
                val allLabels = listOf(stringResource(R.string.settings_key_color_default)) + colorLabels
                val selectedLabel = allLabels.getOrElse(
                    allColors.indexOf(currentKeyColor).coerceAtLeast(0)
                ) { allLabels.first() }

                ScreenCard(header = stringResource(R.string.settings_key_color)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        allColors.chunked(6).forEach { rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowColors.forEach { colorValue ->
                                    val index = allColors.indexOf(colorValue)
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        SeedColorCircle(
                                            colorValue = colorValue,
                                            selected = currentKeyColor == colorValue,
                                            label = allLabels.getOrElse(index) { "" },
                                            onClick = { actions.onSetKeyColor(colorValue) },
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                        Text(
                            text = selectedLabel,
                            color = SaltTheme.colors.subText,
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                }
            }

            item(key = "paletteSpec") {
                ScreenCard {
                    val styles = PaletteStyle.entries
                    ItemDropdown(
                        text = stringResource(R.string.settings_color_style),
                        value = colorStyle.name,
                        iconPainter = rememberVectorPainter(Icons.Rounded.Style),
                    ) {
                        styles.forEach { style ->
                            PopupMenuItem(
                                onClick = {
                                    actions.onSetColorStyle(style.name)
                                    val effective = colorSpec.effectiveFor(style)
                                    if (effective != colorSpec) actions.onSetColorSpec(effective.name)
                                    this@ItemDropdown.state.dismiss()
                                },
                                selected = style == colorStyle,
                                text = style.name,
                            )
                        }
                    }

                    val isCmf = colorStyle == PaletteStyle.Cmf
                    val specs = if (isCmf) listOf(ColorSpec.SpecVersion.SPEC_2026)
                    else ColorSpec.SpecVersion.entries.filter { it != ColorSpec.SpecVersion.SPEC_2026 }
                    val effectiveSpec = colorSpec.effectiveFor(colorStyle)
                    ItemDropdown(
                        text = stringResource(R.string.settings_color_spec),
                        value = effectiveSpec.name,
                        enabled = !isCmf,
                        iconPainter = rememberVectorPainter(Icons.Rounded.DesignServices),
                    ) {
                        specs.forEach { spec ->
                            PopupMenuItem(
                                onClick = {
                                    actions.onSetColorSpec(spec.name)
                                    this@ItemDropdown.state.dismiss()
                                },
                                selected = spec == effectiveSpec,
                                text = spec.name,
                            )
                        }
                    }
                }
            }

            item(key = "interface") {
                ScreenCard(header = stringResource(R.string.settings_theme_group_interface)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        ItemSwitcher(
                            state = uiState.enableBlur,
                            onChange = actions.onSetEnableBlur,
                            text = stringResource(R.string.settings_enable_blur),
                            sub = stringResource(R.string.settings_enable_blur_summary),
                        )
                    }
                    var scaleValue by remember(uiState.pageScale) {
                        mutableFloatStateOf(uiState.pageScale)
                    }
                    ItemSlider(
                        value = scaleValue,
                        onValueChange = { scaleValue = it },
                        text = stringResource(R.string.settings_page_scale),
                        sub = "${(scaleValue * 100).roundToInt()}%",
                        valueRange = 0.8f..1.1f,
                        onValueChangeFinished = { actions.onSetPageScale(scaleValue) },
                    )
                }
            }

            item(key = "navigation") {
                ScreenCard(header = stringResource(R.string.settings_theme_group_navigation)) {
                    val bottomBarStyles = listOf(stringResource(R.string.profile_default), "iOS")
                    val bottomBarStyle = if (uiState.enableFloatingBottomBar) 1 else 0
                    ItemDropdown(
                        text = stringResource(R.string.settings_floating_bottom_bar),
                        value = bottomBarStyles[bottomBarStyle],
                    ) {
                        bottomBarStyles.forEachIndexed { index, label ->
                            PopupMenuItem(
                                onClick = {
                                    actions.onSetEnableFloatingBottomBar(index == 1)
                                    this@ItemDropdown.state.dismiss()
                                },
                                selected = index == bottomBarStyle,
                                text = label,
                            )
                        }
                    }
                    ItemSwitcher(
                        state = uiState.enableNavigationBadge,
                        onChange = actions.onSetEnableNavigationBadge,
                        text = stringResource(R.string.settings_navigation_badge),
                        sub = stringResource(R.string.settings_navigation_badge_summary),
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        ItemSwitcher(
                            state = uiState.enablePredictiveBack,
                            onChange = actions.onSetEnablePredictiveBack,
                            text = stringResource(R.string.settings_enable_predictive_back),
                            sub = stringResource(R.string.settings_enable_predictive_back_summary),
                        )
                    }
                    ItemSwitcher(
                        state = uiState.enableSwipeDismiss,
                        onChange = actions.onSetEnableSwipeDismiss,
                        text = stringResource(R.string.settings_enable_swipe_dismiss),
                        sub = stringResource(R.string.settings_enable_swipe_dismiss_summary),
                    )
                    val gestureLabels = listOf(
                        stringResource(R.string.settings_pager_gesture_native),
                        stringResource(R.string.settings_pager_gesture_cross_axis),
                    )
                    val gestureIndex = uiState.pagerInterceptionMode.coerceIn(0, 1)
                    ItemDropdown(
                        text = stringResource(R.string.settings_pager_gesture_mode),
                        value = gestureLabels[gestureIndex],
                    ) {
                        gestureLabels.forEachIndexed { index, label ->
                            PopupMenuItem(
                                onClick = {
                                    actions.onSetPagerInterceptionMode(index)
                                    this@ItemDropdown.state.dismiss()
                                },
                                selected = index == gestureIndex,
                                text = label,
                            )
                        }
                    }
                }
            }

            item(key = "moduleLines") {
                ScreenCard(header = stringResource(R.string.module)) {
                    var linesValue by remember(uiState.moduleDescriptionMaxLines) {
                        mutableFloatStateOf(uiState.moduleDescriptionMaxLines.toFloat())
                    }
                    ItemSlider(
                        value = linesValue,
                        onValueChange = { linesValue = it },
                        text = stringResource(R.string.settings_module_description_max_lines),
                        sub = "${linesValue.roundToInt()} " + stringResource(R.string.unit_lines),
                        valueRange = 1f..5f,
                        steps = 3,
                        onValueChangeFinished = {
                            actions.onSetModuleDescriptionMaxLines(linesValue.roundToInt())
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewSalt(colorStyle: PaletteStyle, colorMode: ColorMode) {
    var previewChecked by remember { mutableStateOf(true) }
    var tagCount by remember { mutableIntStateOf(1) }

    RoundedColumn {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SaltTheme.colors.text,
                    modifier = Modifier.weight(1f),
                )
                SaltTag(text = colorStyle.name)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = colorMode.name,
                fontSize = 12.sp,
                color = SaltTheme.colors.subText,
            )
            if (tagCount > 1) {
                Spacer(Modifier.height(6.dp))
                SaltTag(text = "#$tagCount", color = SaltTheme.colors.success)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { tagCount++ },
                text = stringResource(R.string.settings_theme),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
        }
        ItemSwitcher(
            state = previewChecked,
            onChange = { previewChecked = it },
            text = stringResource(R.string.settings_navigation_badge),
        )
    }
}

@Composable
private fun SeedColorCircle(
    colorValue: Int,
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier.border(BorderStroke(2.5.dp, SaltTheme.colors.highlight), CircleShape)
                } else {
                    Modifier
                }
            )
            .padding(3.dp)
            .clip(CircleShape)
            .background(
                if (colorValue == 0) {
                    Brush.sweepGradient(
                        listOf(
                            Color(0xFFF44336),
                            Color(0xFFFFEB3B),
                            Color(0xFF4CAF50),
                            Color(0xFF2196F3),
                            Color(0xFF9C27B0),
                            Color(0xFFF44336),
                        )
                    )
                } else {
                    Brush.linearGradient(listOf(Color(colorValue), Color(colorValue)))
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
