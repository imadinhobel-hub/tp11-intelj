plugins {
    id("com.github.node-gradle.node") version "7.1.0"
}

node {
    download = true
    version  = "22.14.0"
    npmVersion = "10.9.2"
    workDir     = file("${project.projectDir}/.gradle/nodejs")
    npmWorkDir  = file("${project.projectDir}/.gradle/npm")
    nodeProjectDir = file("${project.projectDir}")
}

// npmInstall est créé automatiquement par le plugin — on le configure seulement
tasks.named("npmInstall") {
    inputs.file("package.json")
    outputs.dir("node_modules")
}

// npm run dev  (serveur de développement Vite)
tasks.register<com.github.gradle.node.npm.task.NpmTask>("dev") {
    dependsOn("npmInstall")
    args = listOf("run", "dev")
}

// npm run build  (build de production dans dist/)
tasks.register<com.github.gradle.node.npm.task.NpmTask>("build") {
    dependsOn("npmInstall")
    args = listOf("run", "build")
    inputs.dir("src")
    inputs.file("vite.config.js")
    inputs.file("package.json")
    outputs.dir("dist")
}
