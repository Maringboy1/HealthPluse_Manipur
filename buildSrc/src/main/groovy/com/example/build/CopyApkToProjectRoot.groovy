package com.example.build

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

import java.io.File
import java.io.FileFilter
import java.nio.file.Files
import java.nio.file.StandardCopyOption

abstract class CopyApkToProjectRoot extends DefaultTask {
    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    abstract DirectoryProperty getApkDirectory()

    @OutputFile
    abstract RegularFileProperty getDestinationApk()

    @Input
    abstract Property<Boolean> getReleaseSigningReady()

    @TaskAction
    void copyApk() {
        File destination = destinationApk.get().asFile
        if (!releaseSigningReady.get()) {
            throw new GradleException(
                "A signed release keystore is required before copying ${destination.name} to the project root."
            )
        }

        File[] apkFiles = apkDirectory.get().asFile.listFiles({ File file ->
            file.isFile() && file.name.endsWith(".apk")
        } as FileFilter)
        if (apkFiles == null || apkFiles.length != 1) {
            throw new GradleException(
                "Expected one release APK for ${destination.name}, found ${apkFiles == null ? 0 : apkFiles.length}."
            )
        }

        Files.copy(apkFiles[0].toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }
}
