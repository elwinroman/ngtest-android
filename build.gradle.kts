plugins {
  java
  id("com.diffplug.spotless") version "7.0.2"
}

group = "com.ngtest"
version = "1.0.0"

java {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
}

val testngVersion = "7.10.2"
val seleniumVersion = "4.21.0"
val appiumVersion = "9.2.2"
val allureVersion = "2.27.0"
val log4jVersion = "2.23.1"
val cucumberVersion = "7.18.0"

repositories {
  mavenCentral()
}

dependencies {
  // TestNG
  testImplementation("org.testng:testng:$testngVersion")

  // Selenium
  implementation("org.seleniumhq.selenium:selenium-java:$seleniumVersion")

  // Appium
  implementation("io.appium:java-client:$appiumVersion")

  // Cucumber
  testImplementation("io.cucumber:cucumber-java:$cucumberVersion")
  testImplementation("io.cucumber:cucumber-testng:$cucumberVersion")
  testImplementation("io.cucumber:cucumber-picocontainer:$cucumberVersion")

  // Allure
  testImplementation("io.qameta.allure:allure-testng:$allureVersion")
  testImplementation("io.qameta.allure:allure-cucumber7-jvm:$allureVersion")

  // AssertJ
  testImplementation("org.assertj:assertj-core:3.26.0")

  // SQL Server
  implementation("com.microsoft.sqlserver:mssql-jdbc:12.6.1.jre11")

  // Logging
  implementation("org.apache.logging.log4j:log4j-core:$log4jVersion")
  implementation("org.apache.logging.log4j:log4j-api:$log4jVersion")
}

tasks.test {
  useTestNG()

  val groups: String? by project
  if (!groups.isNullOrBlank()) {
    useTestNG { includeGroups(*groups!!.split(",").toTypedArray()) }
  }

  systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)

  testLogging {
    events("passed", "skipped", "failed")
  }
}

spotless {
  java {
    googleJavaFormat("1.19.1").aosp()
  }
}

// Instala git hook pre-commit automaticamente al sincronizar Gradle
tasks.register("installGitHooks", Copy::class) {
  from("${rootProject.rootDir}/scripts/pre-commit")
  into("${rootProject.rootDir}/.git/hooks")
  filePermissions { unix("rwxr-xr-x") }
}

tasks.named("compileTestJava") {
  dependsOn("installGitHooks")
}
