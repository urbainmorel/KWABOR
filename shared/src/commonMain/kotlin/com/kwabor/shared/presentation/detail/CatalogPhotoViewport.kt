package com.kwabor.shared.presentation.detail

data class CatalogPhotoViewport(
    val scale: Float = MIN_SCALE,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
) {
    val isZoomed: Boolean get() = scale > MIN_SCALE
    val canZoomIn: Boolean get() = scale < MAX_SCALE

    fun update(requestedScale: Float, panX: Float, panY: Float, width: Float, height: Float): CatalogPhotoViewport {
        val nextScale = requestedScale.coerceIn(MIN_SCALE, MAX_SCALE)
        if (nextScale == MIN_SCALE) return CatalogPhotoViewport()
        val extraFraction = (nextScale - MIN_SCALE) / 2f
        val horizontalLimit = width.coerceAtLeast(0f) * extraFraction
        val verticalLimit = height.coerceAtLeast(0f) * extraFraction
        return CatalogPhotoViewport(
            scale = nextScale,
            offsetX = (offsetX + panX).coerceIn(-horizontalLimit, horizontalLimit),
            offsetY = (offsetY + panY).coerceIn(-verticalLimit, verticalLimit),
        )
    }
}

private const val MIN_SCALE = 1f
private const val MAX_SCALE = 3f
