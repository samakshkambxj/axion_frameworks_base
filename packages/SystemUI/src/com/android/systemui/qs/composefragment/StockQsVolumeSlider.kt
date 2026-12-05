/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.systemui.qs.composefragment

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.systemui.common.ui.compose.Icon
import com.android.systemui.volume.panel.component.volume.slider.ui.viewmodel.AudioStreamSliderViewModel

@Composable
internal fun StockQsVolumeSlider(
    viewModel: AudioStreamSliderViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.slider.collectAsStateWithLifecycle()
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { viewModel.toggleMuted(state) },
            enabled = state.isMutable && state.icon != null,
        ) {
            state.icon?.let { icon ->
                Icon(icon = icon, tint = MaterialTheme.colorScheme.onSurface)
            }
        }
        if (state.label.isNotBlank()) {
            Text(
                text = state.label,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 96.dp),
            )
        }
        Slider(
            value = state.value,
            onValueChange = { viewModel.onValueChanged(state, it) },
            onValueChangeFinished = viewModel::onValueChangeFinished,
            valueRange = state.valueRange,
            enabled = state.isEnabled,
            modifier = Modifier.weight(1f),
        )
    }
}
