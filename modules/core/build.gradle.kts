plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.kotlin.serialization)
}

kotlin {
  jvmToolchain(21)

  // The JVM target is consumed by the Android app and the data pipeline.
  jvm { testRuns["test"].executionTask.configure { useJUnitPlatform() } }

  // The web planner, see `web-planner`. Tests run on Node, which needs no browser.
  js {
    browser { testTask { enabled = false } }
    // The core's tests run on Node.js; some take longer than Mocha's default 2 s on a slow CI
    // runner.
    nodejs { testTask { useMocha { timeout = "20s" } } }
  }

  // The iOS app links this framework, see apps/ios/project.yml.
  listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
      baseName = "KnoopByKnoopCore"
      isStatic = true
    }
  }

  sourceSets {
    commonMain.dependencies { implementation(libs.kotlinx.serialization.json) }
    commonTest.dependencies { implementation(libs.kotlin.test) }
    jsMain.dependencies { implementation(npm("pako", libs.versions.pako.get())) }
  }
}

// Mutation testing with PIT on the JVM target, on demand only (not part of `check`):
// ./gradlew :modules:core:mutationTest, report in build/reports/pitest/index.html.
// It takes about three minutes; narrow it with -PmutateClasses=com.knoopbyknoop.core.Navigation*
// (a PIT class glob), or widen it to the recorded real rides with -PwithRealRides (ten minutes).
// The Gradle PIT plugin needs `java` source sets, which a multiplatform JVM target lacks, so
// this runs PIT's command line.
val pitest by configurations.creating

dependencies {
  pitest(libs.pitest.command.line)
  pitest(libs.pitest.junit5.plugin) { isTransitive = false }
}

tasks.register<JavaExec>("mutationTest") {
  description = "Mutates the core's JVM classes and reports which mutations no test notices"
  group = "verification"
  val jvmCompilations = kotlin.jvm().compilations
  val mainClasses = jvmCompilations["main"].output.classesDirs
  val testCompilation = jvmCompilations["test"]
  dependsOn(testCompilation.compileTaskProvider, jvmCompilations["test"].processResourcesTaskName)
  val reportDir = layout.buildDirectory.dir("reports/pitest")
  outputs.dir(reportDir)
  outputs.upToDateWhen { false }
  classpath = pitest + testCompilation.runtimeDependencyFiles!! + testCompilation.output.allOutputs
  mainClass = "org.pitest.mutationtest.commandline.MutationCoverageReport"
  val targetClasses = providers.gradleProperty("mutateClasses").orElse("com.knoopbyknoop.*")
  // The recorded real rides take over a second each and triple the run for about 2% more kills.
  val excludedTests =
    providers.gradleProperty("withRealRides").map { "none" }.orElse("*RealRideTest")
  val sourceDirs =
    listOf("commonMain", "jvmMain").map { kotlin.sourceSets[it].kotlin.srcDirs }.flatten()
  argumentProviders.add(
    CommandLineArgumentProvider {
      listOf(
        "--targetClasses=${targetClasses.get()}",
        "--targetTests=com.knoopbyknoop.*",
        "--mutableCodePaths=${mainClasses.files.joinToString(",")}",
        "--sourceDirs=${sourceDirs.joinToString(",")}",
        "--reportDir=${reportDir.get().asFile}",
        "--outputFormats=HTML,XML",
        "--timestampedReports=false",
        "--threads=${Runtime.getRuntime().availableProcessors()}",
        // Code the Kotlin compiler writes: serializers, data class members, default arguments.
        "--excludedClasses=*\$\$serializer",
        "--excludedMethods=equals,hashCode,toString,copy,component*,*\$default,write\$Self*",
        "--excludedTestClasses=${excludedTests.get()}",
      )
    }
  )
}
