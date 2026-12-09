package com.kwabor.shared.presentation.detail

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CatalogPhotoViewportTest {
    @Test
    fun zoomAndPanStopAtTheViewerBounds() {
        val viewport = CatalogPhotoViewport().update(8f, 900f, -900f, 320f, 480f)

        assertEquals(CatalogPhotoViewport(scale = 3f, offsetX = 320f, offsetY = -480f), viewport)
        assertTrue(viewport.isZoomed)
        assertFalse(viewport.canZoomIn)
    }

    @Test
    fun shrinkingTheViewportClampsTheOffsetAndZoomingOutRecentersThePhoto() {
        val zoomed = CatalogPhotoViewport(scale = 2f, offsetX = 150f, offsetY = -200f)
        val resized = zoomed.update(2f, 0f, 0f, 160f, 240f)

        assertEquals(CatalogPhotoViewport(scale = 2f, offsetX = 80f, offsetY = -120f), resized)
        assertEquals(CatalogPhotoViewport(), resized.update(0.2f, 50f, -50f, 160f, 240f))
    }
}
