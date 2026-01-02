import edu.wpi.first.deployutils.deploy.artifact.FileTreeArtifact
import edu.wpi.first.gradlerio.deploy.roborio.FRCJavaArtifact
import edu.wpi.first.gradlerio.deploy.roborio.RoboRIO
import edu.wpi.first.toolchain.NativePlatforms.desktop
import edu.wpi.first.toolchain.NativePlatforms.roborio
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.net.URI
import java.nio.file.Path

group = "net.tecdroid"
version = "0.1"

val mainClass = "$group.frclib.RobotEntrypoint"

val defaultTeamNumber = 3354

val deployArtifactName = "frcJava"
val filesArtifactName = "frcStaticFileDeploy"

val rscDeployDirectory = "resources/deploy"
val rioDeployDirectory = "/home/lvuser/deploy"

val desktopSupport = false

plugins {
    kotlin("jvm") version "2.0.20"
    id("java")
    id("edu.wpi.first.GradleRIO") version "2024.3.2"
}

repositories {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven(url = wpilibRepository())
        maven(url = ksciRepository())
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

deploy.targets.register(roborio, RoboRIO::class) {
    team = frc.getTeamOrDefault(defaultTeamNumber)
    debug = frc.getDebugOrDefault(false)
}

deploy.targets[roborio].artifacts.create(deployArtifactName, FRCJavaArtifact::class) {}
deploy.targets[roborio].artifacts.create(filesArtifactName, FileTreeArtifact::class) {
    files = fileTree(rscDeployDirectory)
    directory = rioDeployDirectory
}

wpi.java.debugJni = false

dependencies {
    wpi.java.deps.wpilib().forEach(::implementation)
    wpi.java.vendor.java().forEach(::implementation)

    wpi.java.deps.wpilibJniDebug(roborio).forEach(::nativeDebug)
    wpi.java.vendor.jniDebug(roborio).forEach(::nativeDebug)

    wpi.java.deps.wpilibJniRelease(roborio).forEach(::nativeRelease)
    wpi.java.vendor.jniRelease(roborio).forEach(::nativeRelease)

    wpi.java.deps.wpilibJniDebug(desktop).forEach(::nativeDebug)
    wpi.java.vendor.jniDebug(desktop).forEach(::nativeDebug)
    wpi.sim.enableDebug().forEach(::simulationDebug)

    wpi.java.deps.wpilibJniRelease(desktop).forEach(::nativeRelease)
    wpi.java.vendor.jniRelease(desktop).forEach(::nativeRelease)
    wpi.sim.enableRelease().forEach(::simulationRelease)

    implementation("io.github.oshai:kotlin-logging-jvm:7.0.0")
    api("space.kscience:kmath-core:0.3.1")
}

tasks.jar.configure {
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    from(sourceSets.main.get().output)
    manifest(edu.wpi.first.gradlerio.GradleRIOPlugin.javaManifest(mainClass))
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}

(deploy.targets[roborio].artifacts[deployArtifactName] as FRCJavaArtifact).setJarTask(tasks.jar)
wpi.java.configureExecutableTasks(tasks.jar.get())
wpi.java.configureTestTasks(tasks.test.get())

tasks.withType(JavaCompile::class) {
    options.compilerArgs.add("-XDstringConcat=inline")
}

tasks.withType(KotlinCompile::class) {
    compilerOptions.freeCompilerArgs.add("-Xstring-concat=inline")
}

fun ksciRepository(): URI {
    return URI("https://repo.kotlin.link")
}

fun wpilibRepository(): URI {
    val year = "2024"
    val publicDir =
        if (org.gradle.internal.os.OperatingSystem.current().isWindows) System.getenv("PUBLIC") ?: "C:\\Users\\Public"
        else System.getProperty("user.home")!!

    return Path.of(publicDir, "wpilib", year, "maven").toUri()
}
