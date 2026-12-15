// The same file is used by lib/, multi-keybinds/ and keybind-profiles/ (keep them identical).
plugins {
    // Applies the right Loom for each Minecraft version
    id("dev.kikugie.loom-back-compat")
}

val branch: String = project.parent!!.name
val mc: String = sc.current.version
val modVersion = rootProject.property("mod_version").toString()
val unobfuscated = sc.current.parsed >= "26.1"

version = "$modVersion+$mc"
// Distinct per branch: Gradle would otherwise treat lib:26.3 and multi-keybinds:26.3 as one module
group = "dev.keybindmods.$branch"
base.archivesName = branch

/** The Java version the game itself needs, so the jar loads on the same Java as the game. */
val javaVersion: Int = when {
    sc.current.parsed >= "26.1" -> 25
    sc.current.parsed >= "1.20.5" -> 21
    sc.current.parsed >= "1.18" -> 17
    sc.current.parsed >= "1.17" -> 16
    else -> 8
}

// Mod Menu's two interfaces (see modmenu-stubs/README.md): compiled with the mod but left out of the
// jar, so the settings button needs no Mod Menu jar per Minecraft version and Mod Menu stays optional
val modmenuStubs = branch != "lib"
if (modmenuStubs) {
    sourceSets.main { java.srcDir(rootProject.file("modmenu-stubs")) }
}

dependencies {
    minecraft("com.mojang:minecraft:$mc")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")

    if (branch != "lib") {
        val lib = ":lib:$mc"
        if (unobfuscated) {
            implementation(project(lib))
        } else {
            implementation(project(path = lib, configuration = "namedElements"))
        }
        include(project(lib))
    }

    if (branch == "keybind-profiles") {
        // runClient on keybind-profiles runs both mods together (used by the smoke test)
        val multi = ":multi-keybinds:$mc"
        if (unobfuscated) {
            localRuntime(project(multi))
        } else {
            localRuntime(project(path = multi, configuration = "namedElements"))
        }
    }
}

loom {
    runConfigs.all {
        runDir = "../../../run/$mc"
        if (providers.gradleProperty("smoketest").isPresent) {
            vmArg("-Dkeybindmods.smoketest=true")
        }
    }
}

java {
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release = javaVersion
        options.encoding = "UTF-8"
        // --release 8 is deprecated on new JDKs; that is fine for us.
        options.compilerArgs.add("-Xlint:-options")
    }

    processResources {
        val props = mapOf(
            "version" to modVersion,
            "minecraft" to sc.properties["mod.mc_compat"].toString(),
            "loader" to sc.properties["deps.fabric_loader"].toString(),
            "java" to javaVersion.toString(),
            "java_level" to "JAVA_$javaVersion",
        )
        props.forEach { (key, value) -> inputs.property(key, value) }
        filesMatching(listOf("fabric.mod.json", "*.mixins.json")) { expand(props) }
    }

    withType<Jar>().configureEach {
        from(rootProject.file("LICENSE"))
        if (modmenuStubs) exclude("com/terraformersmc/**", "io/github/prospector/**")
    }
}
