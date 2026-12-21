# Qz-UILib Minecraft

为 Minecraft 模组提供界面、文字渲染和键鼠输入。多个 Qz 模组可以共用一套 UILib。**安装时选完整 ZIP，不要只下载主模组 JAR。**

## 安装

以下下载对应 [5.0.0-beta7](https://github.com/QuanhuZeYu/Qz-UILib/releases/tag/5.0.0-beta7)。按游戏版本和加载器选一行：

| 游戏环境 | 完整安装包 | 包含的运行组件 |
| --- | --- | --- |
| Forge 1.7.10 | [下载 1.7.10.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta7/qz-uilib-minecraft-5.0.0-beta7-1.7.10.zip) | 主模组、Core、字体适配器；已内置 GL |
| Forge 1.12.2 | [下载 forge112.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta7/qz-uilib-minecraft-5.0.0-beta7-forge112.zip) | 主模组、Core、字体和 GL 适配器 |
| Forge 1.16.5 | [下载 forge116.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta7/qz-uilib-minecraft-5.0.0-beta7-forge116.zip) | 主模组、Core、字体和 GL 适配器 |
| NeoForge 26.3 | [下载 neoforge263.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta7/qz-uilib-minecraft-5.0.0-beta7-neoforge263.zip) | 主模组已内置 Core、字体和 GL |

1. 关掉游戏。升级时先移出旧的 UILib 主模组、Core 和适配器，保留其他模组及配置。
2. 解压所选 ZIP，把里面的 **全部 JAR** 一起放入当前实例的 `mods`。
3. **Forge 1.7.10** 还需要 [UniMixins 0.3.1](https://github.com/LegacyModdingMC/UniMixins/releases/tag/0.3.1) 的 `+unimixins-all-1.7.10-0.3.1.jar`，整合包已带时只保留一份。

### 使用 GTNH

当前源码在 GTNH 2.6.0 至 2.9.3 的正式版和 [Qz-GTNH](https://github.com/QuanhuZeYu/Qz-GTNH) 列出的预览版上共用同一套 Forge 1.7.10 宿主和 Compat。安装通用包时保留整合包自带的 UniMixins。

**2.9.0 已发布组合**使用上表的 Forge 1.7.10 完整包和 [Compat 1.0.0-beta4](https://github.com/QuanhuZeYu/Qz-UILib-Compat/releases/download/1.0.0-beta4/qz_uilib_compat-1.0.0-beta4.jar)。其他已发布组合见 [GTNH 版本搭配表](https://github.com/QuanhuZeYu/Qz-GTNH#uilib-怎么搭配)。

**建筑师 0.1.0-beta3** 使用上述组合。升级内容见 [UILib 5.0.0-beta7](.changelogs/5.0.0-beta7.md) 和 [Compat 1.0.0-beta4](https://github.com/QuanhuZeYu/Qz-UILib-Compat/releases/tag/1.0.0-beta4)。

### 需要额外下载什么？

- 普通使用无需示例包。需要音视频的模组另装同游戏版本的 `media` 附件。
- 想预览控件？打开[发布工作流](https://github.com/QuanhuZeYu/Qz-UILib/actions/workflows/release.yml)，从同版本、同宿主的 Actions 制品中取出 `manual` 测试包，进游戏后输入 `/qzcore`。体验媒体页还要安装 `media`。
- `sources` 和 Maven ZIP 供开发使用，不放进 `mods`。

## 开发接入

Forge 1.7.10 的 [Maven ZIP](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta7/qz-uilib-minecraft-5.0.0-beta7-maven.zip) 提供开发接口 `asia.quanhuzeyu.uilib:minecraft-host:5.0.0-beta7:development-java8`。页面和控件示例见 [Core](https://github.com/QuanhuZeYu/Qz-UILib-Core)，桌面运行见 [Platform](https://github.com/QuanhuZeYu/Qz-UILib-Platform)。

<details>
<summary>从源码构建各游戏版本</summary>

开发分支的上游版本见 [gradle.properties](gradle.properties)。已有对应的本地 Maven 仓库时，直接把下方 `<URI>` 换成仓库地址。独立检出时可先运行第一条命令，用它输出的 `QZ_BASELINE_REPOSITORY` 作为 `<URI>`。

```text
node tools/uilib-baseline.mjs --repository build/ci/baseline
./gradlew build -PuilibRepository=<URI>
```

根工程构建 Forge 1.7.10。其他版本进入 [Forge 1.12.2](platforms/forge112)、[Forge 1.16.5](platforms/forge116) 或 [NeoForge 26.3](platforms/neoforge263)，使用各自的 Gradle Wrapper 和同一组上游依赖。

[宿主规格](specs/host/2026-10-18-uilib-minecraft-hosts-spec.md) · [安装包](gradle/release-assets.gradle) · [开发接口](gradle/compat-interface.gradle.kts)

</details>

## 许可

自有代码采用 [MIT](LICENSE)；第三方通知见 [Core](https://github.com/QuanhuZeYu/Qz-UILib-Core/blob/5.0.0-beta7/THIRD-PARTY-NOTICES.md) 与 [Platform](https://github.com/QuanhuZeYu/Qz-UILib-Platform/blob/5.0.0-beta7/THIRD-PARTY-NOTICES.md)。
