plugins {
    kotlin("multiplatform") version "2.1.0"
}

/*sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "8.11.1"
    }
}*/

repositories {
    mavenCentral()
}

kotlin {
    // 1. Conserve votre configuration JVM existante
    jvm {
        withJava() // Permet la compatibilité Java si nécessaire
    }

    // 2. Ajoute la cible JavaScript pour le navigateur
    js(IR) {
        browser {
            commonWebpackConfig {
                cssSupport { enabled.set(true) }
            }
        }
        binaries.executable() // Indique à Gradle de générer un fichier .js exécutable
    }

    // 3. Organisation des dossiers sources
    sourceSets {
        val commonMain by getting {
            // Code partagé entre JVM et JS (ex: vos classes de modèles géométriques)
        }
        val jvmMain by getting {
            dependencies {
                // Déplacez ici les dépendances qui étaient dans votre bloc 'dependencies' classique
            }
        }
        val jsMain by getting {
            dependencies {
                // Dépendances spécifiques au navigateur si besoin
            }
        }
    }
}