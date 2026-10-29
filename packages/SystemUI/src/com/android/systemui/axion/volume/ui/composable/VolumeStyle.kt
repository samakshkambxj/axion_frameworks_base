/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 * Copyright (C) 2026 AxionOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.systemui.axion.volume.ui.composable

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.android.systemui.axion.volume.ui.composable.moto.MotoVolumeDialogContent
import com.android.systemui.axion.volume.ui.viewmodel.AxionVolumeDialogViewModel

enum class VolumeStyle(val value: Int) {
    AXION(0),
    MOTO(2);

    companion object {
        const val SETTINGS_KEY = "compose_volume_style"

        fun from(value: Int): VolumeStyle = entries.firstOrNull { it.value == value } ?: AXION
    }
}

@Composable
fun rememberVolumeStyle(): State<VolumeStyle> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(readStyle(context)) }

    DisposableEffect(context) {
        val observer =
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    state.value = readStyle(context)
                }
            }
        context.contentResolver.registerContentObserver(
            Settings.System.getUriFor(VolumeStyle.SETTINGS_KEY),
            false,
            observer,
        )
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }

    return state
}

private fun readStyle(context: Context): VolumeStyle =
    VolumeStyle.from(
        Settings.System.getInt(
            context.contentResolver,
            VolumeStyle.SETTINGS_KEY,
            VolumeStyle.AXION.value,
        )
    )

@Composable
fun VolumeStyleDispatcher(
    viewModel: AxionVolumeDialogViewModel,
    style: VolumeStyle = rememberVolumeStyle().value,
    onMotoExpandedLayoutChanged: (Boolean) -> Unit = {},
) {
    when (style) {
        VolumeStyle.AXION -> AxionVolumeDialogContent(viewModel)
        VolumeStyle.MOTO -> MotoVolumeDialogContent(viewModel, onMotoExpandedLayoutChanged)
    }
}
