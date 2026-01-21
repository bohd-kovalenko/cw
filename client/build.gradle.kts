plugins {
    application
}

dependencies {
    implementation(project(":common"))
}

application {
    mainClass.set("course.work.client.ClientApplicationKt")
}
