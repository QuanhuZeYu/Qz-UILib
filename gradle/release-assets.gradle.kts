import org.gradle.api.tasks.bundling.AbstractArchiveTask

val releaseVersion = version.toString()

fun archiveProvider(name: String) =
    tasks.named(name, AbstractArchiveTask::class.java).flatMap { it.archiveFile }

fun asset(from: Any, name: String, role: String) =
    mapOf("from" to from, "name" to name, "role" to role)

val core8 = configurations.getByName("uilibCore8")
val font8 = configurations.getByName("uilibFont8")
val media8 = configurations.getByName("uilibMedia8")

val hostAsset = asset(archiveProvider("reobfJar"), "qz_uilib-$releaseVersion.jar", "正式 Mod")
val manualTestAsset = asset(archiveProvider("manualTestJar"), "qz_uilib_manualtest-$releaseVersion.jar", "人工测试附加包（可选）")
val installAssets = listOf(
    hostAsset + ("role" to "Forge 1.7.10 正式宿主（GL 与 binding 已合并）"),
    asset(core8, "qz_uilib-core-java8.jar", "Java8 正式核心库"),
    asset(font8, "qz_uilib-font-adapter-java8.jar", "Java8 正式字体适配库")
)

extra["uilibReleaseHost"] = "1.7.10"
extra["uilibReleaseRequirements"] = listOf(
    "Minecraft 1.7.10 + Forge 10.13.4.1614",
    "需要 UniMixins：宿主经 MixinTweaker 接管原版字体与客户端生命周期",
    "正式包不携带 gallery/manual 测试代码；人工验收另附人工测试附加包与媒体适配包"
)
extra["uilibReleaseInstallAssets"] = installAssets
extra["uilibReleaseTopLevelAssets"] = listOf(
    hostAsset,
    asset(archiveProvider("sourcesJar"), "qz_uilib-$releaseVersion-sources.jar", "正式源码包"),
    manualTestAsset,
    asset(media8, "qz_uilib-media-adapter-$releaseVersion-java8.jar", "媒体适配可选包（人工测试媒体页依赖）")
)
extra["uilibReleaseExtraDependencies"] = listOf("reobfJar")
apply(from = "gradle/release-assets.gradle")
tasks.named("releaseAssets") {
    dependsOn("sourcesJar", "manualTestJar")
}

// 实例安装在正式集合上追加人工测试包与使用固定文件名的媒体包。
val runtimeInstallAssets = installAssets + listOf(
    manualTestAsset,
    mapOf("from" to media8, "name" to "qz_uilib-media-adapter-java8.jar")
)
tasks.register<Sync>("installBundle") {
    group = "distribution"
    dependsOn("build", "reobfJar", "manualTestJar")
    into(layout.buildDirectory.dir("install"))
    runtimeInstallAssets.forEach { asset ->
        val target = asset.getValue("name").toString()
        from(asset.getValue("from")) { rename { target } }
    }
}
extra["uilibInstallHost"] = "legacy"
extra["uilibInstallAssets"] = runtimeInstallAssets
extra["uilibInstallDependencies"] = listOf("uilibCore8", "uilibFont8", "uilibMedia8", "uilibGl8",
    "uilibLwjgl2", "uilibLwjgl3_8", "uilibGallery", "uilibCoreVerification").map { configurations.getByName(it) }
apply(from = "gradle/install-manifest.gradle")
