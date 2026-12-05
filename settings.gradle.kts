rootProject.name = "WhaleEggWars"
include(":WhaleEggWars-Plugin", ":WhaleEggWars-API")

project(":WhaleEggWars-Plugin").projectDir = file("./plugin")
project(":WhaleEggWars-API").projectDir = file("./api")
