pluginManagement {
	repositories {
		maven {
			name = "Fabric"
			url = uri("https://maven.fabricmc.net/")
		}
		mavenCentral()
		gradlePluginPortal()
	}

	plugins {
		id("net.fabricmc.fabric-loom") version providers.gradleProperty("loom_version")
	}
}

// Should match your modid
rootProject.name = "lossless_greedy_meshing"

includeBuild("../sodium") {
	dependencySubstitution {
		substitute(module("net.caffeinemc:sodium-common"))
			.using(project(":common"))
	}
}