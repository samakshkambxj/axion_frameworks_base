/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.systemui.qs.composefragment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.systemui.res.R

@Composable
internal fun StockQsPanelOrderEditor(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val layout = rememberStockQsPanelLayout()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.stock_qs_customize_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.stock_qs_customize_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = { resetStockQsPanelOrder(context.contentResolver) }) {
                Text(stringResource(R.string.stock_qs_customize_reset))
            }
        }
        layout.order.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(item.labelRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { moveStockQsPanelItem(context.contentResolver, item, -1) },
                    enabled = index > 0,
                ) {
                    Icon(
                        Icons.Filled.ArrowUpward,
                        contentDescription = stringResource(R.string.stock_qs_move_earlier),
                    )
                }
                IconButton(
                    onClick = { moveStockQsPanelItem(context.contentResolver, item, 1) },
                    enabled = index < layout.order.lastIndex,
                ) {
                    Icon(
                        Icons.Filled.ArrowDownward,
                        contentDescription = stringResource(R.string.stock_qs_move_later),
                    )
                }
            }
        }
    }
}

private val StockQsPanelItem.labelRes: Int
    get() =
        when (this) {
            StockQsPanelItem.VOLUME -> R.string.stock_qs_volume_slider
            StockQsPanelItem.BRIGHTNESS -> R.string.stock_qs_brightness_slider
            StockQsPanelItem.TILES -> R.string.stock_qs_tiles
            StockQsPanelItem.MEDIA -> R.string.stock_qs_media_player
        }
