@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemArrowType
import com.moriafly.salt.ui.ItemDivider
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.screen.BasicScreen
import me.weishu.kernelsu.R

@Composable
fun AboutSalt(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    BasicScreen(
        onBack = actions.onBack,
        title = state.title,
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
        ) {
            item(key = "logo") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 40.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White),
                    ) {
                        Image(
                            modifier = Modifier.requiredSize(140.dp),
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                        )
                    }
                    Text(
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                        text = state.appName,
                        color = SaltTheme.colors.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                    )
                    Text(
                        text = state.versionName,
                        color = SaltTheme.colors.subText,
                        fontSize = 14.sp,
                    )
                }
            }
            item(key = "links") {
                RoundedColumn {
                    state.links.forEachIndexed { index, linkInfo ->
                        Item(
                            onClick = { actions.onOpenLink(linkInfo.url) },
                            text = linkInfo.fullText,
                            arrowType = ItemArrowType.Link,
                        )
                        if (index < state.links.lastIndex) {
                            ItemDivider()
                        }
                    }
                }
            }
            item(key = "bottom_space") {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
