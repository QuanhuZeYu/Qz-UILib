package club.heiqi.uilib.ui.host.minecraft;

import org.lwjgl.opengl.Display;
import club.heiqi.uilib.host.client.font.ClientFontServices;
import club.heiqi.uilib.host.client.font.FramebufferSceneRenderer;
import club.heiqi.uilib.host.client.font.MinecraftFontServices;
import club.heiqi.uilib.host.client.settings.MinecraftApplicationConfiguration;
import club.heiqi.uilib.ui.scene.control.ThemeConfiguration;
import club.heiqi.uilib.ui.scene.control.ScrollConfiguration;
import club.heiqi.uilib.ui.scene.host.SceneHost;
import club.heiqi.uilib.ui.scene.semantics.SceneSemanticSnapshot;
import club.heiqi.uilib.ui.scene.paint.PaintPlan;
import club.heiqi.uilib.ui.scene.text.SceneTextMeasurer;
import club.heiqi.uilib.ui.scene.text.TextLayout;
import club.heiqi.uilib.ui.scene.text.TextPolicy;
import club.heiqi.uilib.ui.scene.text.TextStyle;

/** 正式 MC 宿主与生产 client 字体服务共享度量、异步光栅及图集；坐标统一为 framebuffer px。
 * 本页持有 renderer 与 mediaViews，共享字体、图像和媒体服务归外部持有者。 */
public final class MinecraftSceneHost implements SceneHost, SceneTextMeasurer, AutoCloseable {
    private final ClientFontServices fonts = MinecraftFontServices.shared();
    private final club.heiqi.uilib.host.client.image.ClientImageServices images =
            club.heiqi.uilib.host.client.image.MinecraftImageServices.shared();
    private final FramebufferSceneRenderer renderer;
    private final club.heiqi.uilib.ui.scene.video.MediaViewPump mediaViews;
    private volatile SceneSemanticSnapshot semantics = SceneSemanticSnapshot.EMPTY;

    public MinecraftSceneHost() { this(null); }
    /** 借用中性媒体服务；回执表示 framebuffer 提交，最终交换由游戏负责。 */
    public MinecraftSceneHost(club.heiqi.uilib.ui.media.MediaService media) {
        mediaViews = media == null ? null : new club.heiqi.uilib.ui.scene.video.MediaViewPump();
        renderer = new FramebufferSceneRenderer(fonts, images, media, false);
    }
    @Override public club.heiqi.uilib.ui.scene.video.MediaViewPump mediaViews() { return mediaViews; }

    /** 返回 Core 最近发布的不可变语义快照。 */
    public SceneSemanticSnapshot semantics() { return semantics; }

    @Override public void semanticsChanged(SceneSemanticSnapshot snapshot) {
        semantics = java.util.Objects.requireNonNull(snapshot, "语义快照");
    }

    @Override
    public ThemeConfiguration themeConfiguration() {
        return MinecraftApplicationConfiguration.themes();
    }

    @Override public ScrollConfiguration scrollConfiguration() {
        return MinecraftApplicationConfiguration.scroll();
    }

    public club.heiqi.uilib.ui.scene.image.ImageService images() {
        return images.images();
    }

    public club.heiqi.uilib.host.client.gl.GlHostSurfaces hostSurfaces() {
        return renderer.hostSurfaces();
    }

    public void buildPage(club.heiqi.uilib.ui.scene.host.ScenePage page,
            club.heiqi.uilib.ui.scene.host.ScenePageContext context) {
        renderer.buildPage(page, context);
    }

    @Override
    public void prepareResources() {
        images.prepareResources();
        if (mediaViews != null) mediaViews.prepareResources();
    }

    @Override
    public int width() {
        return Display.getWidth();
    }

    @Override
    public int height() {
        return Display.getHeight();
    }

    @Override
    public long metricsRevision() {
        return fonts.fonts().generation();
    }

    @Override
    public TextStyle resolveStyle(TextStyle style) {
        return fonts.resolveStyle(style);
    }

    @Override
    public club.heiqi.uilib.ui.scene.text.math.MathFont mathFont(TextStyle style) {
        return fonts.mathFont(style);
    }

    @Override
    public TextLayout layout(String text, TextStyle style, int availableWidth) {
        return fonts.layout(text, style, availableWidth);
    }

    @Override
    public TextLayout layout(String text, TextStyle style, int availableWidth, TextPolicy policy) {
        return fonts.layout(text, style, availableWidth, policy);
    }

    @Override
    public TextLayout layout(
            club.heiqi.uilib.ui.scene.text.AttributedText text,
            float availableWidth,
            TextPolicy policy) {
        return fonts.layout(text, availableWidth, policy);
    }

    @Override
    public void replay(PaintPlan plan) {
        renderer.replay(plan, width(), height());
    }

    @Override
    public void close() {
        Throwable failure = null;
        try { renderer.close(); } catch (RuntimeException | Error next) { failure = next; }
        try { if (mediaViews != null) mediaViews.close(); } catch (RuntimeException | Error next) {
            if (failure == null) failure = next; else if (next != failure) failure.addSuppressed(next);
        }
        if (failure instanceof Error) throw (Error) failure;
        if (failure instanceof RuntimeException) throw (RuntimeException) failure;
    }
}
