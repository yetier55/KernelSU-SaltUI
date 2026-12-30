package me.weishu.kernelsu.ui.component.profile.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.ItemCheck
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.dialog.BasicDialog
import me.weishu.kernelsu.R

@Composable
fun <T> SingleSelectDialog(
    title: String,
    items: List<T>,
    selectedItem: T,
    itemTitle: (T) -> String,
    onConfirm: (T) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(selectedItem) }

    BasicDialog(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = title,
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
                RoundedColumn(paddingValues = PaddingValues(vertical = 4.dp)) {
                    items.forEach { item ->
                        ItemCheck(
                            state = selected == item,
                            onChange = { selected = item },
                            text = itemTitle(item),
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onDismiss,
                    text = stringResource(android.R.string.cancel),
                    modifier = Modifier.weight(1f),
                    appearance = ButtonAppearance.Plain,
                )
                Button(
                    onClick = {
                        onConfirm(selected)
                        onDismiss()
                    },
                    text = stringResource(R.string.confirm),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
