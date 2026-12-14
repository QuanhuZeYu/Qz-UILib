# Qz-UILib Minecraft

为 Minecraft 提供 UILib 页面、文字渲染和输入接入。下表对应 [5.0.0-beta5](https://github.com/QuanhuZeYu/Qz-UILib/releases/tag/5.0.0-beta5)。

## 安装

**GTNH 玩家**请按[整合包版本选择 UILib 和 Compat](https://github.com/QuanhuZeYu/Qz-GTNH#uilib-怎么搭配)。GTNH 2.9.0 正式版配套 UILib `5.0.0-beta5` 和 [Compat 1.0.0-beta3](https://github.com/QuanhuZeYu/Qz-UILib-Compat/releases/tag/1.0.0-beta3)。

其他环境按游戏版本下载一份 ZIP，移除旧版 UILib 组件，解压并将其中全部 JAR 一起放入实例的 `mods`。

| Minecraft / 加载器 | 安装包 | 随包运行组件 |
| --- | --- | --- |
| 1.7.10 / Forge | [1.7.10.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta5/qz-uilib-minecraft-5.0.0-beta5-1.7.10.zip) | 主 Mod、Core、字体适配；GL 已合并 |
| 1.12.2 / Forge | [forge112.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta5/qz-uilib-minecraft-5.0.0-beta5-forge112.zip) | 主 Mod、Core、字体与 GL 适配 |
| 1.16.5 / Forge | [forge116.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta5/qz-uilib-minecraft-5.0.0-beta5-forge116.zip) | 主 Mod、Core、字体与 GL 适配 |
| 26.3 / NeoForge | [neoforge263.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta5/qz-uilib-minecraft-5.0.0-beta5-neoforge263.zip) | 主 Mod，内置 Core、字体与 GL |

- Forge 1.7.10 另需 [UniMixins 0.3.1](https://github.com/LegacyModdingMC/UniMixins/releases/tag/0.3.1) 的 `+unimixins-all-1.7.10-0.3.1.jar`。
- `manual` 为可选测试广场附加包，安装后通过 `/qzcore` 打开；媒体功能另装同宿主的 `media` 包。

## 开发接入

同版本发行页的 Maven ZIP 提供 Forge 1.7.10 宿主开发接口：`asia.quanhuzeyu.uilib:minecraft-host:5.0.0-beta5:development-java8`。

开发分支锁定的上游版本见 [gradle.properties](gradle.properties)。已有对应 Maven 目录时直接传 `-PuilibRepository=<URI>`；独立检出时按锁定提交准备依赖，再将下方 `<URI>` 换成输出的 `QZ_BASELINE_REPOSITORY`：

```text
node tools/uilib-baseline.mjs --repository build/ci/baseline
./gradlew build -PuilibRepository=<URI>
```

根工程构建 Forge 1.7.10。其他宿主分别使用 [Forge 1.12.2](platforms/forge112)、[Forge 1.16.5](platforms/forge116)、[NeoForge 26.3](platforms/neoforge263) 目录内的 Wrapper 和同一组上游依赖。

只复查旧字体配置迁移时，运行 `./gradlew legacyFontConfigurationScenario fontConfigurationFilesScenario -PuilibRepository=<URI>`。根工程的 `deviceCheck` 另行运行窗口、GPU 和媒体场景。

[宿主规格](specs/host/2026-10-18-uilib-minecraft-hosts-spec.md) · [源码装配](gradle/minecraft.gradle.kts) · [安装包](gradle/release-assets.gradle) · [宿主开发接口](gradle/compat-interface.gradle.kts)

## 许可

自有代码采用 [MIT](LICENSE)；第三方通知见 [Core](https://github.com/QuanhuZeYu/Qz-UILib-Core/blob/5.0.0-beta5/THIRD-PARTY-NOTICES.md) 与 [Platform](https://github.com/QuanhuZeYu/Qz-UILib-Platform/blob/5.0.0-beta5/THIRD-PARTY-NOTICES.md)。
