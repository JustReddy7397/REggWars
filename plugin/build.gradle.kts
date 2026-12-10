
dependencies {
    implementation(project(":WhaleEggWars-API"))
    paperweight.paperDevBundle("26.3.build.+")
    implementation(platform("org.mongodb:mongodb-driver-bom:5.15.0"))
    implementation("org.mongodb:mongodb-driver-sync")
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