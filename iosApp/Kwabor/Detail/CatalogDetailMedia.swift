import Shared
import SwiftUI

struct VisibleCatalogDetailMedia: Identifiable {
    let sourceIndex: Int
    let media: CatalogDetailMediaUiModel

    var id: Int { sourceIndex }
}

func visibleCatalogDetailMedia(
    _ media: [CatalogDetailMediaUiModel]
) -> [VisibleCatalogDetailMedia] {
    media.enumerated().compactMap { index, item in
        guard ExploreRemoteImageURLPolicy.acceptedURL(item.url) != nil else { return nil }
        return VisibleCatalogDetailMedia(sourceIndex: index, media: item)
    }
}

struct CatalogDetailHero: View {
    let model: CatalogDetailUiModel
    let selectedMedia: CatalogDetailMediaUiModel?
    let strings: CatalogDetailStrings
    let height: CGFloat
    let onDismiss: () -> Void
    let onOpenPhotoViewer: () -> Void

    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    private var accessibleHeight: CGFloat {
        guard dynamicTypeSize.isAccessibilitySize else { return height }
        return max(height, KwaborDesignTokens.Sizing.detailAccessibilityHeroMinimumHeight)
    }

    var body: some View {
        ZStack(alignment: .bottomLeading) {
            KwaborDesignTokens.ColorToken.ink700
            if let selectedMedia {
                ExploreRemoteImage(
                    rawURL: selectedMedia.url,
                    accessibilityLabel: selectedMedia.alt
                )
                .accessibilitySortPriority(3)
            }
            LinearGradient(
                colors: [
                    .clear,
                    KwaborDesignTokens.ColorToken.ink950.opacity(KwaborDesignTokens.Alpha.scrimHigh),
                ],
                startPoint: .top,
                endPoint: .bottom
            )
            CatalogDetailHeroTitle(model: model, verifiedLabel: strings.verified)
                .padding(KwaborDesignTokens.Spacing.xxl)
                .accessibilitySortPriority(4)
            VStack {
                HStack {
                    CatalogDetailCloseButton(label: strings.close, action: onDismiss)
                    if selectedMedia != nil {
                        CatalogPhotoViewerButton(
                            icon: "arrow.up.left.and.arrow.down.right",
                            label: strings.openPhotoViewer,
                            action: onOpenPhotoViewer
                        )
                    }
                    Spacer()
                }
                Spacer()
            }
            .padding(KwaborDesignTokens.Spacing.lg)
            .accessibilitySortPriority(5)
        }
        .frame(height: accessibleHeight)
        .clipped()
        .accessibilityElement(children: .contain)
    }
}

private struct CatalogDetailHeroTitle: View {
    let model: CatalogDetailUiModel
    let verifiedLabel: String

    var body: some View {
        VStack(alignment: .leading, spacing: KwaborDesignTokens.Spacing.sm) {
            Text(model.contextLabel)
                .font(.subheadline.weight(.semibold))
                .foregroundStyle(KwaborDesignTokens.ColorToken.ink100)
                .lineLimit(2)
            ViewThatFits(in: .horizontal) {
                HStack(alignment: .center, spacing: KwaborDesignTokens.Spacing.sm) {
                    title
                    if model.verified {
                        CatalogDetailVerifiedBadge(label: verifiedLabel)
                    }
                }
                VStack(alignment: .leading, spacing: KwaborDesignTokens.Spacing.sm) {
                    title
                    if model.verified {
                        CatalogDetailVerifiedBadge(label: verifiedLabel)
                    }
                }
            }
        }
    }

    private var title: some View {
        Text(model.title)
            .font(.title2.bold())
            .foregroundStyle(KwaborDesignTokens.ColorToken.surface0)
            .lineLimit(2)
            .fixedSize(horizontal: false, vertical: true)
            .accessibilityAddTraits(.isHeader)
    }
}

private struct CatalogDetailVerifiedBadge: View {
    let label: String

    var body: some View {
        Label(label, systemImage: "checkmark.circle.fill")
            .font(.caption.weight(.semibold))
            .foregroundStyle(KwaborDesignTokens.ColorToken.ink950)
            .padding(.horizontal, KwaborDesignTokens.Spacing.md)
            .frame(minHeight: KwaborDesignTokens.Sizing.touchTarget)
            .background(KwaborDesignTokens.ColorToken.surface0)
            .clipShape(Capsule())
    }
}

struct CatalogDetailGallery: View {
    let media: [VisibleCatalogDetailMedia]
    let selectedSourceIndex: Int
    let selectImageLabel: String
    let onSelect: (Int) -> Void

    var body: some View {
        if media.count > 1 {
            ScrollView(.horizontal) {
                LazyHStack(spacing: KwaborDesignTokens.Spacing.sm) {
                    ForEach(media) { item in
                        let selected = item.sourceIndex == selectedSourceIndex
                        Button {
                            onSelect(item.sourceIndex)
                        } label: {
                            ExploreRemoteImage(rawURL: item.media.url)
                                .frame(
                                    width: KwaborDesignTokens.Sizing.detailGalleryThumbnail,
                                    height: KwaborDesignTokens.Sizing.detailGalleryThumbnail
                                )
                                .clipShape(
                                    RoundedRectangle(cornerRadius: KwaborDesignTokens.Radius.control)
                                )
                                .overlay {
                                    RoundedRectangle(cornerRadius: KwaborDesignTokens.Radius.control)
                                        .stroke(
                                            selected
                                                ? KwaborDesignTokens.ColorToken.ink950
                                                : Color.clear,
                                            lineWidth: KwaborDesignTokens.Sizing.hairline
                                        )
                                }
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("\(selectImageLabel) : \(item.media.alt)")
                        .accessibilityAddTraits(selected ? .isSelected : [])
                    }
                }
                .padding(.horizontal, KwaborDesignTokens.Spacing.xxl)
            }
            .scrollIndicators(.hidden)
        }
    }
}

struct CatalogDetailCloseButton: View {
    let label: String
    let action: () -> Void

    @AccessibilityFocusState private var isFocused: Bool

    var body: some View {
        Button(action: action) {
            Image(systemName: "chevron.backward")
                .font(.headline.weight(.bold))
                .foregroundStyle(KwaborDesignTokens.ColorToken.surface0)
                .frame(
                    width: KwaborDesignTokens.Sizing.minimumAccessibleTouchTarget,
                    height: KwaborDesignTokens.Sizing.minimumAccessibleTouchTarget
                )
                .background(
                    KwaborDesignTokens.ColorToken.ink950.opacity(
                        KwaborDesignTokens.Alpha.scrimHigh
                    )
                )
                .clipShape(Circle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
        .accessibilityFocused($isFocused)
        .task {
            await Task.yield()
            isFocused = true
        }
    }
}

struct CatalogPhotoViewer: View {
    let media: [VisibleCatalogDetailMedia]
    let strings: CatalogDetailStrings
    let onClose: (Int) -> Void

    @Environment(\.layoutDirection) private var layoutDirection
    @AccessibilityFocusState private var closeFocused: Bool
    @GestureState private var gesture = CatalogPhotoGesture()
    @State private var index: Int
    @State private var imageSize = CGSize.zero
    @State private var viewport = CatalogPhotoViewport(scale: 1, offsetX: 0, offsetY: 0)

    init(
        media: [VisibleCatalogDetailMedia],
        selectedIndex: Int,
        strings: CatalogDetailStrings,
        onClose: @escaping (Int) -> Void
    ) {
        self.media = media
        self.strings = strings
        self.onClose = onClose
        _index = State(initialValue: selectedIndex)
    }

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: KwaborDesignTokens.Spacing.sm) {
                Text(positionLabel)
                    .font(.headline)
                    .accessibilityAddTraits(.isHeader)
                Spacer()
                CatalogPhotoViewerButton(icon: "xmark", label: strings.closePhotoViewer, action: close)
                    .accessibilityFocused($closeFocused)
            }
            .padding(.horizontal, KwaborDesignTokens.Spacing.lg)

            GeometryReader { proxy in
                if media.indices.contains(index) {
                    let photo = media[index].media
                    let visible = transform(gesture, within: proxy.size)
                    ExploreRemoteImage(rawURL: photo.url, accessibilityLabel: photo.alt, contentMode: .fit)
                        .id(media[index].sourceIndex)
                        .frame(width: proxy.size.width, height: proxy.size.height)
                        .scaleEffect(CGFloat(visible.scale))
                        .offset(x: CGFloat(visible.offsetX), y: CGFloat(visible.offsetY))
                        .frame(width: proxy.size.width, height: proxy.size.height)
                        .clipped()
                        .contentShape(Rectangle())
                        .gesture(photoGesture(within: proxy.size))
                        .simultaneousGesture(TapGesture(count: 2).onEnded { _ in
                            zoom(to: viewport.isZoomed ? 1 : 2)
                        })
                        .onChange(of: proxy.size, initial: true) { _, size in
                            imageSize = size
                            viewport = transform(CatalogPhotoGesture(), within: size)
                        }
                }
            }

            controls
        }
        .foregroundStyle(KwaborDesignTokens.ColorToken.surface0)
        .background(KwaborDesignTokens.ColorToken.ink950.ignoresSafeArea())
        .preferredColorScheme(.dark)
        .accessibilityAction(.escape) { close() }
        .task {
            await Task.yield()
            closeFocused = true
        }
    }

    private var positionLabel: String {
        strings.photoPositionPattern
            .replacingOccurrences(of: "{position}", with: String(index + 1))
            .replacingOccurrences(of: "{total}", with: String(media.count))
    }

    private var controls: some View {
        HStack {
            if media.count > 1 {
                CatalogPhotoViewerButton(icon: "chevron.backward", label: strings.previousPhoto, enabled: index > 0) {
                    select(index - 1)
                }
            }
            CatalogPhotoViewerButton(icon: "minus.magnifyingglass", label: strings.zoomOutPhoto, enabled: viewport.isZoomed) {
                zoom(by: -1)
            }
            CatalogPhotoViewerButton(icon: "plus.magnifyingglass", label: strings.zoomInPhoto, enabled: viewport.canZoomIn) {
                zoom(by: 1)
            }
            if media.count > 1 {
                CatalogPhotoViewerButton(
                    icon: "chevron.forward",
                    label: strings.nextPhoto,
                    enabled: index < media.count - 1
                ) {
                    select(index + 1)
                }
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, KwaborDesignTokens.Spacing.sm)
    }

    private func photoGesture(within size: CGSize) -> some Gesture {
        MagnifyGesture()
            .simultaneously(with: DragGesture())
            .updating($gesture) { value, current, _ in
                current = CatalogPhotoGesture(
                    scale: value.first?.magnification ?? 1,
                    pan: value.second?.translation ?? .zero
                )
            }
            .onEnded { value in
                let pan = value.second?.translation ?? .zero
                if let magnification = value.first?.magnification {
                    viewport = transform(CatalogPhotoGesture(scale: magnification, pan: pan), within: size)
                } else if viewport.isZoomed {
                    viewport = transform(CatalogPhotoGesture(pan: pan), within: size)
                } else {
                    swipe(with: pan)
                }
            }
    }

    private func transform(_ change: CatalogPhotoGesture, within size: CGSize) -> CatalogPhotoViewport {
        let requestedScale = viewport.scale * Float(change.scale)
        let canPan = viewport.isZoomed || change.scale > 1
        return viewport.update(
            requestedScale: requestedScale,
            panX: canPan ? Float(change.pan.width) : 0,
            panY: canPan ? Float(change.pan.height) : 0,
            width: Float(size.width),
            height: Float(size.height)
        )
    }

    private func swipe(with translation: CGSize) {
        let horizontal = translation.width
        guard abs(horizontal) >= gallerySwipeThreshold, abs(horizontal) > abs(translation.height) else { return }
        let advances = layoutDirection == .leftToRight ? horizontal < 0 : horizontal > 0
        select(index + (advances ? 1 : -1))
    }

    private func zoom(by amount: Float) {
        zoom(to: viewport.scale + amount)
    }

    private func zoom(to scale: Float) {
        viewport = viewport.update(
            requestedScale: scale,
            panX: 0,
            panY: 0,
            width: Float(imageSize.width),
            height: Float(imageSize.height)
        )
    }

    private func select(_ requestedIndex: Int) {
        guard media.indices.contains(requestedIndex) else { return }
        index = requestedIndex
        viewport = CatalogPhotoViewport(scale: 1, offsetX: 0, offsetY: 0)
    }

    private func close() {
        guard media.indices.contains(index) else { return }
        onClose(media[index].sourceIndex)
    }
}

private struct CatalogPhotoGesture {
    var scale: CGFloat = 1
    var pan: CGSize = .zero
}

private struct CatalogPhotoViewerButton: View {
    let icon: String
    let label: String
    var enabled = true
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: icon)
                .font(.headline.weight(.semibold))
                .foregroundStyle(enabled ? KwaborDesignTokens.ColorToken.surface0 : KwaborDesignTokens.ColorToken.ink500)
                .frame(
                    width: KwaborDesignTokens.Sizing.minimumAccessibleTouchTarget,
                    height: KwaborDesignTokens.Sizing.minimumAccessibleTouchTarget
                )
                .background(KwaborDesignTokens.ColorToken.ink950.opacity(KwaborDesignTokens.Alpha.scrimHigh))
                .clipShape(Circle())
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .accessibilityLabel(label)
    }
}

private let gallerySwipeThreshold: CGFloat = 40
