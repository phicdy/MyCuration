package com.phicdy.mycuration.lint

import com.android.tools.lint.checks.infrastructure.TestFiles.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import org.junit.Test

class RunCatchingDetectorTest {

    @Test
    fun `runCatching is reported`() {
        lint().files(
            kotlin(
                """
                package test

                fun load(): String? = runCatching { "a" }.getOrNull()
                """
            ).indented()
        ).issues(RunCatchingDetector.ISSUE).allowMissingSdk().run()
            .expectErrorCount(1)
            .expectContains("CancellationException")
    }

    @Test
    fun `runCatching with receiver is reported`() {
        lint().files(
            kotlin(
                """
                package test

                fun load(value: String): Int? = value.runCatching { toInt() }.getOrNull()
                """
            ).indented()
        ).issues(RunCatchingDetector.ISSUE).allowMissingSdk().run()
            .expectErrorCount(1)
    }

    @Test
    fun `try-catch is not reported`() {
        lint().files(
            kotlin(
                """
                package test

                fun load(value: String): Int? = try {
                    value.toInt()
                } catch (_: NumberFormatException) {
                    null
                }
                """
            ).indented()
        ).issues(RunCatchingDetector.ISSUE).allowMissingSdk().run()
            .expectClean()
    }

    @Test
    fun `own function with the same name is not reported`() {
        lint().files(
            kotlin(
                """
                package test

                class Runner {
                    fun runCatching(block: () -> Unit) = block()
                }

                fun load(runner: Runner) = runner.runCatching { }
                """
            ).indented()
        ).issues(RunCatchingDetector.ISSUE).allowMissingSdk().run()
            .expectClean()
    }
}
