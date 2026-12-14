package club.heiqi.uilib.ui.scene.integration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import club.heiqi.uilib.testing.TestApplication;
import club.heiqi.uilib.host.client.font.FontConfigurationFiles;
import club.heiqi.uilib.host.client.font.VanillaFontOptions;
import club.heiqi.uilib.ui.config.ConfigDocument;
import club.heiqi.uilib.ui.config.ConfigKey;
import club.heiqi.uilib.ui.config.ConfigSchema;
import club.heiqi.uilib.ui.config.ConfigSession;
import club.heiqi.uilib.ui.reactive.ReactiveDomain;
import club.heiqi.uilib.ui.scene.text.font.FontCandidateConfiguration;
import club.heiqi.uilib.ui.scene.text.font.FontSource;
import club.heiqi.uilib.ui.scene.text.font.FontTextService;

/** 在独立 CPU 类路径中执行正式 MC 来源选择，读写真实迁移文件。 */
public final class FontConfigurationFilesScenario extends TestApplication {
    public static void main(String[] args) throws Exception { new FontConfigurationFilesScenario().run(); }
    private List<FontSource> builtins;
    private final ConfigKey<Boolean> enabled = VanillaFontOptions.REPLACE_VANILLA;
    private ConfigKey<List<String>> candidates;

    @Override protected void runTests() throws Exception {
        builtins = FontTextService.defaultSources(getClass().getClassLoader(), 1);
        candidates = FontCandidateConfiguration.key(builtins);
        scenario("旧Properties优先迁移且保留显式空候选", () -> {
            Path old = fixture();
            Path properties = old.resolveSibling("font.properties");
            byte[] bytes = "mc.replaceVanillaFont=false\nfont.candidates.count=0\n".getBytes(StandardCharsets.UTF_8);
            Files.write(properties, bytes);
            Files.write(old, "故意损坏的低优先级旧Forge文件".getBytes(StandardCharsets.UTF_8));
            load(old, false, Collections.emptyList());
            require(Arrays.equals(bytes, Files.readAllBytes(properties)), "迁移不改Properties字节");
            Path yaml = old.resolveSibling("font.yaml");
            require(Files.exists(yaml), "保存新YAML来源");
            // 核验已存在的 YAML 保持来源权威，旧文件损坏与当前读取独立。
            Files.write(properties, "损坏Properties".getBytes(StandardCharsets.UTF_8));
            load(old, false, Collections.emptyList());
        });
        scenario("旧 Forge 路径按序迁入 YAML，后续加载不再受旧文件影响", () -> {
            Path old = fixture();
            String first = "C:/字体/中文 #=<>.otf";
            String second = "D:/fonts/second font.ttf";
            String text = "\uFEFF# Configuration file\r\n\r\nfont{\r\n"
                    + "    B:replaceVanillaFont=false\r\n    S:systemFontFiles <\r\n"
                    + "        " + first + "  \r\n\t  " + second + "\t\r\n    >\r\n}\r\n";
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            Files.write(old, bytes);
            List<String> expected = new ArrayList<>(Arrays.asList("file:" + first, "file:" + second));
            expected.addAll(FontCandidateConfiguration.defaults(builtins));
            load(old, false, expected);
            require(Arrays.equals(bytes, Files.readAllBytes(old)), "迁移不改Forge文件");

            Files.write(old, "font {\nB:replaceVanillaFont=true\n}\n".getBytes(StandardCharsets.UTF_8));
            load(old, false, expected);
        });
        scenario("新YAML错误不得向旧来源降级", () -> {
            Path old = fixture();
            Files.write(old.resolveSibling("font.yaml"), "font: [".getBytes(StandardCharsets.UTF_8));
            Files.write(old.resolveSibling("font.properties"), "font.candidates.count=0".getBytes(StandardCharsets.UTF_8));
            boolean failed = false;
            try { load(old, true, Collections.emptyList()); }
            catch (IllegalArgumentException | UncheckedIOException expected) { failed = true; }
            require(failed, "YAML权威来源错误必须上抛，不切换来源");
        });
        scenario("非法Properties不改旧文件也不向Forge降级", () -> {
            Path old = fixture();
            Path properties = old.resolveSibling("font.properties");
            byte[] bytes = "font.candidates.count=1".getBytes(StandardCharsets.UTF_8);
            Files.write(properties, bytes);
            Files.write(old, String.join(System.lineSeparator(), "font {", "}", "").getBytes(StandardCharsets.UTF_8));
            boolean failed = false;
            try { load(old, true, FontCandidateConfiguration.defaults(builtins)); }
            catch (IllegalArgumentException | UncheckedIOException expected) { failed = true; }
            require(failed && !Files.exists(FontConfigurationFiles.yamlPath(old)), "非法迁移不启用目标或选择低优先级来源");
            require(Arrays.equals(bytes, Files.readAllBytes(properties)), "失败不改Properties原文件");
        });
        scenario("缺来源生成默认YAML且完整候选可往返", () -> {
            Path old = fixture();
            load(old, true, FontCandidateConfiguration.defaults(builtins));
            require(!Files.exists(old) && !Files.exists(old.resolveSibling("font.properties")), "默认生成不制造旧来源");
            load(old, true, FontCandidateConfiguration.defaults(builtins));
        });
        scenario("worker读取文档后由原域显式发布", () -> {
            Path old = fixture();
            Files.write(FontConfigurationFiles.yamlPath(old), String.join(System.lineSeparator(),
                    "mc:", "  replaceVanillaFont: false", "font:", "  candidates: []", "").getBytes(StandardCharsets.UTF_8));
            ConfigSchema schema = ConfigSchema.of(enabled, candidates);
            ReactiveDomain domain = ReactiveDomain.direct();
            AtomicReference<ConfigSession> live = new AtomicReference<>();
            domain.execute(() -> live.set(new ConfigSession(domain, schema)));
            AtomicReference<Thread> worker = new AtomicReference<>();
            ConfigDocument document = CompletableFuture.supplyAsync(() -> {
                worker.set(Thread.currentThread());
                try { return FontConfigurationFiles.prepare(schema, old, enabled, candidates, builtins); }
                catch (IOException failure) { throw new UncheckedIOException(failure); }
            }).get(10, TimeUnit.SECONDS);
            require(worker.get() != Thread.currentThread(), "迁移文档确实在worker完成");
            domain.execute(() -> {
                require(live.get().get(enabled) && live.get().get(candidates).equals(FontCandidateConfiguration.defaults(builtins)),
                        "worker读取不提前修改应用会话");
                live.get().publish(document);
                require(!live.get().get(enabled) && live.get().get(candidates).isEmpty(), "同声明文档由原域完整发布");
            });
        });
    }

    private Path fixture() throws IOException {
        Path directory = Files.createTempDirectory("uilib-mc-yaml-");
        onClose(() -> {
            for (String name : Arrays.asList("font.yaml", "font.properties", "font.cfg")) Files.deleteIfExists(directory.resolve(name));
            Files.deleteIfExists(directory);
        });
        return directory.resolve("font.cfg");
    }

    private void load(Path old, boolean expectedEnabled, List<String> expectedCandidates) {
        ConfigSchema schema = ConfigSchema.of(enabled, candidates);
        ConfigDocument document;
        try { document = FontConfigurationFiles.prepare(schema, old, enabled, candidates, builtins); }
        catch (IOException error) { throw new UncheckedIOException(error); }
        require(FontConfigurationFiles.yamlPath(old).equals(old.resolveSibling("font.yaml")), "正式来源使用.yaml");
        ReactiveDomain domain = ReactiveDomain.direct();
        domain.execute(() -> {
            ConfigSession config = new ConfigSession(domain, schema);
            config.publish(document);
            require(config.get(enabled) == expectedEnabled && config.get(candidates).equals(expectedCandidates),
                    "单来源有效值和候选顺序不变");
        });
    }
}
