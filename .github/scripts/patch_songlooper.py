from pathlib import Path

root = Path("SongLooper")
main = root / "src/main/java/com/songlooper/SongLooper.java"
text = main.read_text(encoding="utf-8").replace('acceptedMinecraftVersions = "[1.12.2]"',
                                                'acceptedMinecraftVersions = "[1.11.2]"')
main.write_text(text, encoding="utf-8")

(root / "build.gradle").write_text("""buildscript {
    repositories {
        maven { url = "https://maven.minecraftforge.net" }
        mavenCentral()
    }
    dependencies {
        classpath 'net.minecraftforge.gradle:ForgeGradle:2.2-SNAPSHOT'
    }
}
apply plugin: 'net.minecraftforge.gradle.forge'

version = '1.11.2-1.0.0'
group = 'com.songlooper'
archivesBaseName = 'songlooper'
sourceCompatibility = 1.8
targetCompatibility = 1.8

minecraft {
    version = "1.11.2-13.20.1.2588"
    runDir = "run"
    mappings = "snapshot_20161220"
}
""", encoding="utf-8")
