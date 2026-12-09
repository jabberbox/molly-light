pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("(com\\.(android|google)|androidx?)(\\..*)?")
      }
    }
    // MOLLY: Maven Central mirror to avoid HTTP 429 rate limits.
    // Keep this in sync with build-logic, buildSrc, and the root buildscript.
    maven("https://maven-central.storage.googleapis.com/maven2")
    mavenCentral()
  }
  includeBuild("build-logic")
}
dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google {
      content {
        includeGroupByRegex("(com\\.(android|google)|androidx?)(\\..*)?")
      }
    }
    // MOLLY LIGHT: Molly's own Cloudsmith builds of RingRTC and libsignal are not downloadable (quota),
    // and the Docker builds are not available on this machine, so calls and crypto use Signal's own
    // artifacts. The one thing lost against Molly's forks is proxy routing of call traffic, so
    // calls refuse to start while a proxy is configured (see WebRtcUtil.isProxyConfigured).
    mavenLocal {
      content {
        includeGroup("im.molly")
      }
    }
    maven {
      url = uri("https://build-artifacts.signal.org/libraries/maven/")
      content {
        includeModule("org.signal", "ringrtc-android")
        includeModule("org.signal", "libsignal-client")
        includeModule("org.signal", "libsignal-android")
      }
    }
    maven {
      url = uri("https://raw.githubusercontent.com/signalapp/maven/master/aesgcmprovider/release/")
      content {
        includeModule("org.signal", "aesgcmprovider")
      }
    }
    maven("https://maven-central.storage.googleapis.com/maven2")
    mavenCentral()
  }
  versionCatalogs {
    // libs.versions.toml is automatically registered.
    create("testLibs") {
      from(files("gradle/test-libs.versions.toml"))
    }
    create("lintLibs") {
      from(files("gradle/lint-libs.versions.toml"))
    }
    // MOLLY: Play Services compatibility reference versions.
    create("playServices") {
      from(files("core-gms/play-services.versions.toml"))
    }
  }
}

// To build libsignal from source, set the libsignalClientPath property in gradle.properties.
val libsignalClientPath = if (extra.has("libsignalClientPath")) extra.get("libsignalClientPath") else null
if (libsignalClientPath is String) {
  includeBuild(rootDir.resolve(libsignalClientPath + "/java")) {
    name = "libsignal-client"
    dependencySubstitution {
      substitute(module("org.signal:libsignal-client")).using(project(":client"))
      substitute(module("org.signal:libsignal-android")).using(project(":android"))
    }
  }
}

// Main app
include(":app")

// Core modules
include(":core:util")
include(":core:util-jvm")
include(":core:network")
include(":core:ui")
include(":core:serialization")
include(":core:database")

// FOSS GMS modules
include(":core-gms:base")
include(":core-gms:cloud-messaging")
include(":core-gms:safeparcel")
include(":core-gms:safeparcel-processor")
include(":core-gms:tasks")

// Lib modules
include(":lib:libsignal-service")
include(":lib:netcipher")
include(":lib:network")
include(":lib:glide")
include(":lib:photoview")
include(":lib:sticky-header-grid")
include(":lib:paging")
include(":lib:device-transfer")
include(":lib:donations")
include(":lib:contacts")
include(":lib:qr")
include(":lib:video")
include(":lib:image-editor")
include(":lib:debuglogs-viewer")
include(":lib:blurhash")
include(":lib:apng")
include(":lib:emoji")
include(":lib:archive")
include(":lib:lp3-keyboard")
include(":lib:ui-components")
include(":lib:signal-login")
include(":lib:password-manager")
include(":lib:storage")
include(":lib:remote-config")
include(":lib:locale")

// Feature modules
include(":feature:app-settings")
include(":feature:registration")
include(":feature:camera")
include(":feature:media-send")
include(":feature:chat-settings")
include(":feature:media-keyboard")
include(":feature:media-viewer")
include(":feature:media-overview")

// Testing/Lint modules
include(":lintchecks")
include(":fast-lint")
include(":screener")

rootProject.name = "Molly"
