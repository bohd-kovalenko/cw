plugins {
    application
}

dependencies {
    implementation(project(":common"))
    implementation("org.jetbrains.kotlin:kotlin-reflect")
}

application {
    mainClass.set("course.work.demo.DemoApplicationKt")
}
