package com.phicdy.mycuration.lint

import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestFiles.gradle
import com.android.tools.lint.checks.infrastructure.TestFiles.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import org.junit.Test

class RunBlockingInTestDetectorTest {

    private val coroutinesStub: TestFile = kotlin(
        """
        package kotlinx.coroutines

        fun <T> runBlocking(block: suspend () -> T): T = TODO()
        """
    ).indented()

    private val source = """
        package test

        import kotlinx.coroutines.runBlocking

        class LoadTest {
            fun load() = runBlocking { }
        }
        """

    @Test
    fun `runBlocking in unit test is reported`() {
        lint().files(gradle(""), coroutinesStub, kotlin("src/test/java/test/LoadTest.kt", source).indented())
            .issues(RunBlockingInTestDetector.ISSUE).allowMissingSdk().run()
            .expectErrorCount(1)
            .expectContains("runTest")
    }

    @Test
    fun `runBlocking in instrumented test is reported`() {
        lint().files(gradle(""), coroutinesStub, kotlin("src/androidTest/java/test/LoadTest.kt", source).indented())
            .issues(RunBlockingInTestDetector.ISSUE).allowMissingSdk().run()
            .expectErrorCount(1)
    }

    @Test
    fun `runBlocking in production code is not reported`() {
        lint().files(gradle(""), coroutinesStub, kotlin("src/main/java/test/Load.kt", source).indented())
            .issues(RunBlockingInTestDetector.ISSUE).allowMissingSdk().run()
            .expectClean()
    }
}
