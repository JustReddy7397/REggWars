
dependencies {
    implementation(project(":WhaleEggWars-API"))
    paperweight.paperDevBundle("26.3.build.+")
}

shadow {
    base.archivesName.set("WhaleEggWars")
}

tasks.processResources {
    val props = mapOf(
        "version" to rootProject.version,
        "main" to "${rootProject.group}.plugin.WhaleEggWars",
        "compiler" to (rootProject.findProperty("username") ?: "Unknown"),
    )

    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}