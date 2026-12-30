package me.weishu.kernelsu.ui.component.salt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.ItemDivider
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.screen.BasicScreenDefaults
import me.weishu.kernelsu.ui.component.rememberControlledTextFieldState

/**
 * Merges Salt BasicScreen default safe insets with extra bottom space (e.g. main bottom bar height).
 * Pass the resulting PaddingValues into BasicScreen(contentPadding = ...) or a list's contentPadding.
 */
@Composable
fun saltContentPadding(bottomExtra: Dp = 0.dp): PaddingValues {
    val base = BasicScreenDefaults.ContentPadding
    return PaddingValues(
        start = base.calculateLeftPadding(androidx.compose.ui.platform.LocalLayoutDirection.current),
        top = base.calculateTopPadding(),
        end = base.calculateRightPadding(androidx.compose.ui.platform.LocalLayoutDirection.current),
        bottom = base.calculateBottomPadding() + bottomExtra,
    )
}

/**
 * Non-lazy scrollable Salt page body. Use inside BasicScreen's content lambda with the received padding.
 */
@Composable
fun SaltScrollColumn(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp,
    scrollState: ScrollState = rememberScrollState(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding(),
                start = contentPadding.calculateLeftPadding(androidx.compose.ui.platform.LocalLayoutDirection.current) + horizontalPadding,
                end = contentPadding.calculateRightPadding(androidx.compose.ui.platform.LocalLayoutDirection.current) + horizontalPadding,
            ),
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

@Composable
fun SaltSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val field = rememberControlledTextFieldState(value, onValueChange)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .heightIn(min = 44.dp)
            .clip(SaltTheme.shapes.medium)
            .background(SaltTheme.colors.subBackground)
            .border(Dp.Hairline, SaltTheme.colors.stroke, SaltTheme.shapes.medium)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = SaltTheme.colors.subText,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                state = field,
                modifier = Modifier.fillMaxWidth(),
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = TextStyle(
                    color = SaltTheme.colors.text,
                    fontSize = 16.sp,
                ),
                keyboardOptions = KeyboardOptions.Default,
                cursorBrush = SolidColor(SaltTheme.colors.highlight),
                decorator = { innerTextField ->
                    Box {
                        if (field.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = SaltTheme.colors.subText,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
        if (field.text.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                tint = SaltTheme.colors.subText,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onValueChange("") },
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(6.dp))
            trailing()
        }
    }
}

@Composable
fun SaltTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String = "",
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val field = rememberControlledTextFieldState(value, onValueChange)
    val stroke = if (isError) SaltTheme.colors.error else SaltTheme.colors.stroke
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(SaltTheme.shapes.medium)
            .background(SaltTheme.colors.subBackground)
            .border(Dp.Hairline, stroke, SaltTheme.shapes.medium)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        BasicTextField(
            state = field,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            textStyle = TextStyle(
                color = if (enabled) SaltTheme.colors.text else SaltTheme.colors.subText,
                fontSize = 15.sp,
            ),
            keyboardOptions = keyboardOptions,
            cursorBrush = SolidColor(SaltTheme.colors.highlight),
            decorator = { innerTextField ->
                Box {
                    if (field.text.isEmpty() && hint.isNotEmpty()) {
                        Text(text = hint, color = SaltTheme.colors.subText, fontSize = 14.sp)
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Composable
fun SaltSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        colors = SliderDefaults.colors(
            thumbColor = SaltTheme.colors.highlight,
            activeTrackColor = SaltTheme.colors.highlight,
            inactiveTrackColor = SaltTheme.colors.stroke,
            activeTickColor = SaltTheme.colors.onHighlight,
            inactiveTickColor = SaltTheme.colors.subText,
        ),
    )
}

@Composable
fun SaltFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) SaltTheme.colors.highlight else SaltTheme.colors.subBackground
    val fg = if (selected) SaltTheme.colors.onHighlight else SaltTheme.colors.text
    Box(
        modifier = modifier
            .clip(SaltTheme.shapes.small)
            .background(bg)
            .border(Dp.Hairline, if (selected) Color.Transparent else SaltTheme.colors.stroke, SaltTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = fg, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun SaltTag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SaltTheme.colors.highlight,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
fun RowScope.SaltNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    badgeAlert: Boolean = false,
    icon: @Composable () -> Unit,
) {
    val tint = if (selected) SaltTheme.colors.highlight else SaltTheme.colors.subText
    Column(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            icon()
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 10.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(if (badgeAlert) SaltTheme.colors.error else SaltTheme.colors.highlight)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(99).toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                    )
                }
            }
        }
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SaltProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(SaltTheme.colors.stroke),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(SaltTheme.colors.highlight),
        )
    }
}

@Composable
fun SaltLoadingContent(
    modifier: Modifier = Modifier,
    text: String? = null,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = SaltTheme.colors.highlight)
        if (!text.isNullOrEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(text = text, color = SaltTheme.colors.subText, fontSize = 14.sp)
        }
    }
}

@Composable
fun SaltEmptyHint(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = SaltTheme.colors.subText, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun SaltCardDivider() {
    ItemDivider()
}

fun BoxScope.saltBottomAlign(): Modifier = Modifier.align(Alignment.BottomCenter)
