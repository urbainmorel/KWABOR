package com.kwabor.android.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kwabor.android.design.KwaborColors
import com.kwabor.android.design.KwaborSizing
import com.kwabor.android.design.KwaborSpacing
import com.kwabor.android.media.ListingMediaUrlPolicy
import com.kwabor.android.ui.components.ListingCoverImage
import com.kwabor.shared.i18n.CatalogDetailStrings
import com.kwabor.shared.presentation.detail.CatalogPhotoViewport
import kotlinx.coroutines.launch

@Composable
internal fun CatalogPhotoViewerDialog(
    media: List<VisibleCatalogDetailMedia>,
    initialPage: Int,
    strings: CatalogDetailStrings,
    mediaUrlPolicy: ListingMediaUrlPolicy,
    onClose: (sourceIndex: Int) -> Unit,
) {
    val pager = rememberPagerState(initialPage = initialPage) { media.size }
    val scope = rememberCoroutineScope()
    var viewport by remember(pager.settledPage) { mutableStateOf(CatalogPhotoViewport()) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val dismiss = { onClose((media.getOrNull(pager.currentPage) ?: media.first()).sourceIndex) }
    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(KwaborColors.Ink950).safeDrawingPadding()) {
            PhotoViewerHeader(strings, pager.currentPage, media.size, dismiss)
            HorizontalPager(
                state = pager,
                key = { page -> media[page].sourceIndex },
                userScrollEnabled = !viewport.isZoomed,
                modifier = Modifier.weight(1f).onSizeChanged { resized ->
                    size = resized
                    viewport = viewport.update(viewport.scale, 0f, 0f, resized)
                },
            ) { page ->
                val selected = page == pager.settledPage
                ViewerPhoto(
                    item = media[page],
                    mediaUrlPolicy = mediaUrlPolicy,
                    viewport = if (selected) viewport else CatalogPhotoViewport(),
                    onTransform = { zoom, x, y ->
                        if (selected) viewport = viewport.update(viewport.scale * zoom, x, y, size)
                    },
                    onDoubleTap = {
                        if (selected) {
                            val scale = if (viewport.isZoomed) 1f else 2f
                            viewport = viewport.update(scale, 0f, 0f, size)
                        }
                    },
                )
            }
            PhotoViewerControls(
                strings = strings,
                page = PhotoPage(pager.currentPage, media.lastIndex),
                viewport = viewport,
                onPage = { page -> scope.launch { pager.scrollToPage(page) } },
                onZoom = { change -> viewport = viewport.update(viewport.scale + change, 0f, 0f, size) },
            )
        }
    }
}

@Composable
private fun ViewerPhoto(
    item: VisibleCatalogDetailMedia,
    mediaUrlPolicy: ListingMediaUrlPolicy,
    viewport: CatalogPhotoViewport,
    onTransform: (zoom: Float, panX: Float, panY: Float) -> Unit,
    onDoubleTap: () -> Unit,
) {
    val gesture = rememberTransformableState { zoom, pan, _ -> onTransform(zoom, pan.x, pan.y) }
    val doubleTap by rememberUpdatedState(onDoubleTap)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(Unit) { detectTapGestures(onDoubleTap = { doubleTap() }) }
            .transformable(state = gesture, canPan = { viewport.isZoomed }),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.Photo, contentDescription = null, tint = KwaborColors.Ink500)
        ListingCoverImage(
            imageUrl = item.media.url,
            mediaUrlPolicy = mediaUrlPolicy,
            contentDescription = item.media.alt,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = viewport.scale
                scaleY = viewport.scale
                translationX = viewport.offsetX
                translationY = viewport.offsetY
            },
        )
    }
}

@Composable
private fun PhotoViewerHeader(strings: CatalogDetailStrings, index: Int, count: Int, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = KwaborSpacing.Lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = strings.photoPositionPattern
                .replace("{position}", (index + 1).toString())
                .replace("{total}", count.toString()),
            color = KwaborColors.Surface0,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        PhotoViewerButton(Icons.Filled.Close, strings.closePhotoViewer, onClick = onClose)
    }
}

@Composable
private fun PhotoViewerControls(
    strings: CatalogDetailStrings,
    page: PhotoPage,
    viewport: CatalogPhotoViewport,
    onPage: (Int) -> Unit,
    onZoom: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = KwaborSpacing.Sm),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        if (page.last > 0) {
            PhotoViewerButton(Icons.AutoMirrored.Filled.ArrowBack, strings.previousPhoto, page.current > 0) {
                onPage(page.current - 1)
            }
        }
        PhotoViewerButton(Icons.Filled.ZoomOut, strings.zoomOutPhoto, viewport.isZoomed) { onZoom(-1f) }
        PhotoViewerButton(Icons.Filled.ZoomIn, strings.zoomInPhoto, viewport.canZoomIn) { onZoom(1f) }
        if (page.last > 0) {
            PhotoViewerButton(Icons.AutoMirrored.Filled.ArrowForward, strings.nextPhoto, page.current < page.last) {
                onPage(page.current + 1)
            }
        }
    }
}

@Composable
private fun PhotoViewerButton(icon: ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(KwaborSizing.MinimumAccessibleTouchTarget),
    ) {
        Icon(icon, contentDescription = label, tint = if (enabled) KwaborColors.Surface0 else KwaborColors.Ink500)
    }
}

private data class PhotoPage(val current: Int, val last: Int)

private fun CatalogPhotoViewport.update(scale: Float, panX: Float, panY: Float, size: IntSize): CatalogPhotoViewport =
    update(scale, panX, panY, size.width.toFloat(), size.height.toFloat())
