package me.weishu.kernelsu.ui.component.profile.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.moriafly.salt.ui.ItemCheck
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.dialog.BasicDialog
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.salt.SaltSearchField

@Composable
fun <T> MultiSelectDialog(
    title: String,
    subtitle: String? = null,
    items: List<T>,
    selectedItems: Set<T>,
    itemTitle: (T) -> String,
    itemSubtitle: (T) -> String?,
    maxSelection: Int = Int.MAX_VALUE,
    onSelectionChange: (Set<T>) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredItems = remember(items, searchQuery) {
        if (searchQuery.isBlank()) {
            items
        } else {
            items.filter { item ->
                itemTitle(item).contains(searchQuery, ignoreCase = true) ||
                        itemSubtitle(item)?.contains(searchQuery, ignoreCase = true) == true
            }
        }
    }

    BasicDialog(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    color = com.moriafly.salt.ui.SaltTheme.colors.subText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            SaltSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(android.R.string.search_go),
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                RoundedColumn(paddingValues = PaddingValues(vertical = 4.dp)) {
                    filteredItems.forEach { item ->
                        val checked = selectedItems.contains(item)
                        ItemCheck(
                            state = checked,
                            enabled = checked || selectedItems.size < maxSelection,
                            onChange = { isChecked ->
                                val newSelection = selectedItems.toMutableSet()
                                if (isChecked && newSelection.size < maxSelection) {
                                    newSelection.add(item)
                                } else if (!isChecked) {
                                    newSelection.remove(item)
                                }
                                onSelectionChange(newSelection)
                            },
                            text = itemTitle(item),
                            sub = itemSubtitle(item),
                        )
                    }
                }
            }
            Button(
                onClick = onDismiss,
                text = stringResource(R.string.confirm),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )
        }
    }
}
