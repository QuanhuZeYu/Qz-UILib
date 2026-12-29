# Qz-UILib Minecraft

为 Minecraft 模组提供界面、文字渲染和键鼠输入。多个 Qz 模组可以共用一套 UILib。**安装时选完整 ZIP，不要只下载主模组 JAR。**

## 安装

以下下载对应 [5.0.0-beta9](https://github.com/QuanhuZeYu/Qz-UILib/releases/tag/5.0.0-beta9)。按游戏版本和加载器选一行。

| 游戏环境 | 完整安装包 | 包含的运行组件 |
| --- | --- | --- |
| Forge 1.7.10 | [下载 1.7.10.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta9/qz-uilib-minecraft-5.0.0-beta9-1.7.10.zip) | 主模组、Core、字体适配器，已内置 GL |
| Forge 1.12.2 | [下载 forge112.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta9/qz-uilib-minecraft-5.0.0-beta9-forge112.zip) | 主模组、Core、字体和 GL 适配器 |
| Forge 1.16.5 | [下载 forge116.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta9/qz-uilib-minecraft-5.0.0-beta9-forge116.zip) | 主模组、Core、字体和 GL 适配器 |
| NeoForge 26.3 | [下载 neoforge263.zip](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta9/qz-uilib-minecraft-5.0.0-beta9-neoforge263.zip) | 主模组已内置 Core、字体和 GL |

1. 关掉游戏。升级时先移出旧的 UILib 主模组、Core 和适配器，保留其他模组及配置。
2. 解压所选 ZIP，把里面的 **全部 JAR** 一起放入当前实例的 `mods`。
3. 单独使用 **Forge 1.7.10** 时，另装 [UniMixins 0.3.1](https://github.com/LegacyModdingMC/UniMixins/releases/tag/0.3.1) 的完整包。GTNH 玩家保留整合包自带的 UniMixins。

### 使用 GTNH

GTNH 2.6.0 至 2.9.3 的正式版和[清单所列的预览版](https://github.com/QuanhuZeYu/Qz-GTNH/blob/main/compatibility.json)共用上表的 Forge 1.7.10 完整包和 [Compat 1.0.0-beta6](https://github.com/QuanhuZeYu/Qz-UILib-Compat/releases/download/1.0.0-beta6/qz_uilib_compat-1.0.0-beta6.jar)。升级时一并替换，切换整合包版本时可以沿用。

Angelica 使用 SDL GPU 时可以保留 UILib 字体和 GTNH 私用字符映射。若曾为解决缺字手动关闭 `replaceVanillaFont` 和 `mapPrivateCharacters`，升级后可重新开启并重启游戏。

[查看本次更新](.changelogs/5.0.0-beta9.md) · [Qz 模组整套下载与历史版本搭配](https://github.com/QuanhuZeYu/Qz-GTNH#下载)

### 需要额外下载什么？

- 普通使用无需示例包。需要音视频的模组另装同游戏版本的 `media` 附件。
- 想预览控件？打开[发布工作流](https://github.com/QuanhuZeYu/Qz-UILib/actions/workflows/release.yml)，从同版本、同宿主的 Actions 制品中取出 `manual` 测试包，进游戏后输入 `/qzcore`。体验媒体页还要安装 `media`。
- `sources` 和 Maven ZIP 供开发使用，不放进 `mods`。

## 开发接入

Forge 1.7.10 的 [Maven ZIP](https://github.com/QuanhuZeYu/Qz-UILib/releases/download/5.0.0-beta9/qz-uilib-minecraft-5.0.0-beta9-maven.zip) 提供开发接口 `asia.quanhuzeyu.uilib:minecraft-host:5.0.0-beta9:development-java8`。页面和控件示例见 [Core](https://github.com/QuanhuZeYu/Qz-UILib-Core)，桌面运行见 [Platform](https://github.com/QuanhuZeYu/Qz-UILib-Platform)。

<details>
<summary>从源码构建各游戏版本</summary>

上游版本见 [gradle.properties](gradle.properties)。将 [Core](https://github.com/QuanhuZeYu/Qz-UILib-Core/releases/download/5.0.0-beta7/qz-uilib-core-5.0.0-beta7-maven.zip) 和 [Platform](https://github.com/QuanhuZeYu/Qz-UILib-Platform/releases/download/5.0.0-beta8/qz-uilib-platform-5.0.0-beta8-maven.zip) 的 Maven ZIP 解压到同一目录，用它的文件 URI 替换下方的 `<URI>`。

```text
./gradlew build -PuilibRepository=<URI> -PuilibCoreVersion=5.0.0-beta7 -PuilibPlatformVersion=5.0.0-beta8
```

根工程构建 Forge 1.7.10。其他版本进入 [Forge 1.12.2](platforms/forge112)、[Forge 1.16.5](platforms/forge116) 或 [NeoForge 26.3](platforms/neoforge263)，使用各自的 Gradle Wrapper 和同一组上游依赖。

[宿主规格](specs/host/2026-10-18-uilib-minecraft-hosts-spec.md) · [安装包](gradle/release-assets.gradle) · [开发接口](gradle/compat-interface.gradle.kts)

</details>

## 许可

自有代码采用 [MIT](LICENSE)；第三方通知见 [Core](https://github.com/QuanhuZeYu/Qz-UILib-Core/blob/5.0.0-beta7/THIRD-PARTY-NOTICES.md) 与 [Platform](https://github.com/QuanhuZeYu/Qz-UILib-Platform/blob/5.0.0-beta8/THIRD-PARTY-NOTICES.md)。
