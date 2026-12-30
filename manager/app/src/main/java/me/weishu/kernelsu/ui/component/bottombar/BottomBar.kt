package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.bar.FloatingBottomBar
import com.moriafly.salt.ui.bar.FloatingBottomBarItem
import com.moriafly.salt.ui.material.GlassSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.component.salt.SaltNavItem

class MainPagerState(
    val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
    private val animatePageChanges: () -> Boolean,
) {
    var selectedPage by mutableIntStateOf(pagerState.currentPage)
        private set

    var isNavigating by mutableStateOf(false)
        private set

    private var navJob: Job? = null

    fun animateToPage(targetIndex: Int) {
        if (targetIndex == selectedPage) return

        navJob?.cancel()
        selectedPage = targetIndex
        isNavigating = true

        navJob = coroutineScope.launch {
            val myJob = coroutineContext.job
            try {
                if (animatePageChanges()) {
                    pagerState.animateScrollToPage(targetIndex)
                } else {
                    pagerState.scrollToPage(targetIndex)
                }
            } finally {
                if (navJob == myJob) {
                    isNavigating = false
                    if (pagerState.currentPage != targetIndex) {
                        selectedPage = pagerState.currentPage
                    }
                }
            }
        }
    }

    fun syncPage() {
        if (!isNavigating && selectedPage != pagerState.currentPage) {
            selectedPage = pagerState.currentPage
        }
    }
}

@Composable
fun rememberMainPagerState(
    pagerState: PagerState,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    animatePageChanges: () -> Boolean = { true },
): MainPagerState {
    val latest = androidx.compose.runtime.rememberUpdatedState(animatePageChanges)
    return remember(pagerState, coroutineScope) {
        MainPagerState(pagerState, coroutineScope) { latest.value() }
    }
}

@Immutable
data class NavigationBadgeState(
    val superuserCount: Int = 0,
    val moduleEnabledCount: Int = 0,
    val moduleUpdatableCount: Int = 0,
)

internal enum class BadgeTone { Alert, Accent }

@Immutable
internal data class NavBadge(val count: Int, val tone: BadgeTone)

internal fun badgeFor(index: Int, state: NavigationBadgeState): NavBadge? = when (index) {
    1 -> state.superuserCount.takeIf { it > 0 }?.let { NavBadge(it, BadgeTone.Accent) }
    2 -> when {
        state.moduleUpdatableCount > 0 -> NavBadge(state.moduleUpdatableCount, BadgeTone.Alert)
        state.moduleEnabledCount > 0 -> NavBadge(state.moduleEnabledCount, BadgeTone.Accent)
        else -> null
    }
    else -> null
}

@Composable
fun SaltMainBottomBar(
    navigationBadge: NavigationBadgeState,
    enableFloatingBottomBar: Boolean,
    glassSource: GlassSource?,
    modifier: Modifier = Modifier,
) {
    if (!Natives.isFullFeatured()) return
    val mainPagerState = LocalMainPagerState.current

    val items = listOf(
        Triple(R.string.home, Icons.Filled.Home, Icons.Outlined.Home),
        Triple(R.string.superuser, Icons.Filled.Shield, Icons.Outlined.Shield),
        Triple(R.string.module, Icons.Filled.Extension, Icons.Outlined.Extension),
        Triple(R.string.settings, Icons.Filled.Settings, Icons.Outlined.Settings),
    )

    if (enableFloatingBottomBar && glassSource != null) {
        FloatingBottomBar(
            glassSource = glassSource,
            modifier = modifier,
        ) {
            items.forEachIndexed { index, (label, selectedIcon, unselectedIcon) ->
                val selected = mainPagerState.selectedPage == index
                val badge = badgeFor(index, navigationBadge)
                FloatingBottomBarItem(
                    selected = selected,
                    onClick = { if (!selected) mainPagerState.animateToPage(index) },
                    icon = {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = stringResource(label),
                            )
                            if (badge != null) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 6.dp, y = (-2).dp)
                                        .size(8.dp)
                                        .background(
                                            if (badge.tone == BadgeTone.Alert) SaltTheme.colors.error else SaltTheme.colors.highlight,
                                            CircleShape,
                                        ),
                                )
                            }
                        }
                    },
                ) {
                    Text(stringResource(label))
                }
            }
        }
    } else {
        com.moriafly.salt.ui.BottomBar(modifier = modifier) {
            items.forEachIndexed { index, (label, selectedIcon, unselectedIcon) ->
                val selected = mainPagerState.selectedPage == index
                val badge = badgeFor(index, navigationBadge)
                SaltNavItem(
                    selected = selected,
                    onClick = { if (!selected) mainPagerState.animateToPage(index) },
                    label = stringResource(label),
                    badgeCount = badge?.count ?: 0,
                    badgeAlert = badge?.tone == BadgeTone.Alert,
                    icon = {
                        Icon(
                            imageVector = if (selected) selectedIcon else unselectedIcon,
                            contentDescription = stringResource(label),
                            tint = if (selected) SaltTheme.colors.highlight else SaltTheme.colors.subText,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                )
            }
        }
    }
}
