plugins {
    alias(libs.plugins.paperNms)
}

group = "com.github.siroshun09.biomefinder"
// The version of the jar and of plugin.yml carries the Minecraft version it is built for.
version = "1.11-mc${libs.versions.paper.get().replaceAfter(".build", "").removeSuffix(".build")}"

repositories {
    mavenCentral()
}

paperPlugin {
    paper(libs.paper.api)
    jarName = "BiomeFinder-${project.version}"
}

tasks.runServer {
    systemProperty("com.mojang.eula.agree", "true")
    systemProperty("paper.disablePluginRemapping", "true")
}
