package club.heiqi.uilib.host.client.font;

import club.heiqi.uilib.host.client.extension.MinecraftHostExtension;
import club.heiqi.uilib.host.client.extension.MinecraftHostExtensions;
import club.heiqi.uilib.host.client.gl.GlApi;

/** 在 MC 最外层按当前窗口宿主选择共享 GlApi binding。 */
final class MinecraftGlHost {
    private MinecraftGlHost() {}

    static GlApi create() {
        ClassLoader loader = MinecraftGlHost.class.getClassLoader();
        boolean lwjgl3 = loader.getResource("org/lwjgl/opengl/GL.class") != null;
        if (lwjgl3) {
            for (MinecraftHostExtension extension : MinecraftHostExtensions.services()) {
                GlApi binding = extension.lwjgl3Binding(loader);
                if (binding != null) {
                    return binding;
                }
            }
        }
        String implementation =
                "club.heiqi.uilib.host.client.gl." + (lwjgl3 ? "Lwjgl3GlApi" : "Lwjgl2GlApi");
        // LWJGL3 binding 由 Compat 连同宿主转换标记装配，缺失时指出配套组件。
        if (lwjgl3 && loader.getResource(implementation.replace('.', '/') + ".class") == null) {
            throw new IllegalStateException(
                    "当前 LWJGL3 窗口宿主缺少 UILib GPU 适配: "
                            + implementation
                            + "；请安装与当前 UILib 版本配套的正式 Qz-UILib-Compat。");
        }
        try {
            return (GlApi)
                    Class.forName(implementation, true, loader).getConstructor().newInstance();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("无法加载MC窗口宿主的GPU适配: " + implementation, failure);
        }
    }
}
