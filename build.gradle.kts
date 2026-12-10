plugins {
    id("com.github.ElytraServers.elytra-conventions") version("v1.1.2")
    id("com.gtnewhorizons.gtnhconvention")
}

// Maven GAV group 与 Java package 解耦：公开仓使用 asia.quanhuzeyu.uilib，代码包名保持 club.heiqi.uilib。
apply(from = "gradle/git-version.gradle")
group = findProperty("uilibGroup")?.toString()
    ?: if (version.toString().substringBefore('.').toInt() >= 5) "asia.quanhuzeyu.uilib" else "club.heiqi.uilib"

apply(from = "gradle/uilib-dependencies.gradle.kts")
apply(from = "gradle/minecraft.gradle.kts")
apply(from = "gradle/packaging.gradle.kts")
apply(from = "gradle/release-assets.gradle.kts")
apply(from = "gradle/embedded.gradle.kts")
apply(from = "gradle/verification.gradle.kts")
apply(from = "gradle/java8-paths.gradle.kts")
apply(from = "gradle/compat-interface.gradle.kts")
