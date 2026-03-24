plugins {
    id("com.github.node-gradle.node") version "7.1.0" apply false
}

// bootRun et frontend:dev sont bloquants — ils ne peuvent pas s'enchaîner.
// Lancer via Compound Run Configuration dans IntelliJ,
// ou dans deux terminaux séparés :
//   ./gradlew :backend:bootRun
//   ./gradlew :frontend:dev

tasks.register("build") {
    dependsOn(":backend:build", ":frontend:build")
    description = "Build backend JAR + frontend dist/"
}
