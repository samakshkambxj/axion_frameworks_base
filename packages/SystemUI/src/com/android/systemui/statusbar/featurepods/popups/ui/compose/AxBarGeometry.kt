package com.android.systemui.statusbar.featurepods.popups.ui.compose

internal enum class AxBarAlignment {
    CENTER,
    LEFT,
    RIGHT;

    companion object {
        fun fromSetting(value: Int): AxBarAlignment =
            when (value) {
                1 -> LEFT
                2 -> RIGHT
                else -> CENTER
            }
    }
}

internal fun axBarCutoutMatches(
    alignment: AxBarAlignment,
    centerX: Float,
    windowWidth: Float,
): Boolean {
    if (windowWidth <= 0f) return false
    val fraction = centerX / windowWidth
    return when (alignment) {
        AxBarAlignment.LEFT -> fraction < 0.35f
        AxBarAlignment.RIGHT -> fraction > 0.65f
        AxBarAlignment.CENTER -> fraction in 0.35f..0.65f
    }
}

internal fun axBarChipLeft(
    alignment: AxBarAlignment,
    windowWidth: Float,
    chipWidth: Float,
    cameraCenterX: Float?,
    cameraGap: Float,
    padding: Float,
    offsetX: Float,
    margin: Float,
): Float {
    val left =
        when (alignment) {
            AxBarAlignment.LEFT ->
                cameraCenterX?.let { it - cameraGap / 2f - padding } ?: margin
            AxBarAlignment.RIGHT ->
                (cameraCenterX?.let { it + cameraGap / 2f + padding } ?: (windowWidth - margin)) -
                    chipWidth
            AxBarAlignment.CENTER -> (cameraCenterX ?: (windowWidth / 2f)) - chipWidth / 2f
        }
    return (left + offsetX).coerceIn(
        margin,
        (windowWidth - margin - chipWidth).coerceAtLeast(margin),
    )
}

internal fun axBarPopupLeft(
    centerX: Float,
    contentWidth: Float,
    windowWidth: Float,
    margin: Float,
): Float {
    val remaining = (windowWidth - contentWidth).coerceAtLeast(0f)
    val inset = margin.coerceIn(0f, remaining / 2f)
    return (centerX - contentWidth / 2f).coerceIn(inset, remaining - inset)
}
