/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.systemui.qs.composefragment

import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import lineageos.providers.LineageSettings

internal enum class StockQsPanelItem(val key: String) {
    VOLUME("volume"),
    BRIGHTNESS("brightness"),
    TILES("tiles"),
    MEDIA("media");

    companion object {
        val defaultOrder = listOf(BRIGHTNESS, VOLUME, TILES, MEDIA)

        fun fromKey(value: String): StockQsPanelItem? = entries.firstOrNull { it.key == value }
    }
}

internal data class StockQsPanelLayout(
    val order: List<StockQsPanelItem>,
    val showVolume: Int,
)

@Composable
internal fun rememberStockQsPanelLayout(): StockQsPanelLayout {
    val context = LocalContext.current
    val resolver = remember { context.contentResolver }

    fun readOrder(): List<StockQsPanelItem> {
        val configured = Settings.Secure.getString(resolver, STOCK_QS_PANEL_ORDER)
        val defaultOrder = stockQsDefaultOrder(resolver)
        val parsed =
            configured.orEmpty().split(',').mapNotNull(StockQsPanelItem::fromKey).distinct()
        return (parsed + defaultOrder).distinct()
    }

    fun readLayout() =
        StockQsPanelLayout(
            order = readOrder(),
            showVolume = Settings.Secure.getInt(resolver, STOCK_QS_VOLUME_SLIDER, 1),
        )

    var layout by remember { mutableStateOf(readLayout()) }
    DisposableEffect(resolver) {
        val observer =
            object : ContentObserver(null) {
                override fun onChange(selfChange: Boolean) {
                    context.mainExecutor.execute { layout = readLayout() }
                }
            }
        resolver.registerContentObserver(
            Settings.Secure.getUriFor(STOCK_QS_PANEL_ORDER), false, observer
        )
        resolver.registerContentObserver(
            Settings.Secure.getUriFor(STOCK_QS_VOLUME_SLIDER), false, observer
        )
        resolver.registerContentObserver(
            LineageSettings.Secure.getUriFor(
                LineageSettings.Secure.QS_BRIGHTNESS_SLIDER_POSITION
            ),
            false,
            observer,
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return layout
}

internal fun moveStockQsPanelItem(resolver: ContentResolver, item: StockQsPanelItem, offset: Int) {
    val configured = Settings.Secure.getString(resolver, STOCK_QS_PANEL_ORDER)
    val order =
        (configured.orEmpty().split(',').mapNotNull(StockQsPanelItem::fromKey).distinct() +
                stockQsDefaultOrder(resolver))
            .distinct()
            .toMutableList()
    val index = order.indexOf(item)
    val target = (index + offset).coerceIn(0, order.lastIndex)
    if (index < 0 || target == index) return
    order.removeAt(index)
    order.add(target, item)
    Settings.Secure.putString(
        resolver,
        STOCK_QS_PANEL_ORDER,
        order.joinToString(",") { it.key },
    )
}

internal fun resetStockQsPanelOrder(resolver: ContentResolver) {
    Settings.Secure.putString(
        resolver,
        STOCK_QS_PANEL_ORDER,
        stockQsDefaultOrder(resolver).joinToString(",") { it.key },
    )
}

private fun stockQsDefaultOrder(resolver: ContentResolver): List<StockQsPanelItem> {
    val sliderAtTop =
        runCatching {
                LineageSettings.Secure.getIntForUser(
                    resolver,
                    LineageSettings.Secure.QS_BRIGHTNESS_SLIDER_POSITION,
                    0,
                    android.os.UserHandle.USER_CURRENT,
                )
            }
            .getOrElse { 0 } == 0
    return if (sliderAtTop) {
        StockQsPanelItem.defaultOrder
    } else {
        listOf(
            StockQsPanelItem.VOLUME,
            StockQsPanelItem.TILES,
            StockQsPanelItem.MEDIA,
            StockQsPanelItem.BRIGHTNESS,
        )
    }
}

internal const val STOCK_QS_PANEL_ORDER = "ax_stock_qs_panel_order"
internal const val STOCK_QS_VOLUME_SLIDER = "ax_stock_qs_volume_slider_enabled"
