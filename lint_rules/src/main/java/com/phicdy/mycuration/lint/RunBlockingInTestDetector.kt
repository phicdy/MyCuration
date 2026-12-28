package com.phicdy.mycuration.lint

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UElement
import java.util.EnumSet

/**
 * Reports `runBlocking` of kotlinx.coroutines in unit tests and instrumented tests.
 */
class RunBlockingInTestDetector : Detector(), SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> =
        listOf(UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext) = object : UElementHandler() {
        override fun visitCallExpression(node: UCallExpression) {
            if (!context.isTestSource || node.methodName != "runBlocking") return
            // Skip only when the call surely goes to a function outside kotlinx.coroutines
            val owner = node.resolve()?.containingClass?.qualifiedName
            if (owner != null && !owner.startsWith("kotlinx.coroutines.")) return
            context.report(
                ISSUE,
                node,
                context.getCallLocation(node, includeReceiver = false, includeArguments = false),
                "Use `runTest` instead of `runBlocking` in tests"
            )
        }
    }

    companion object {
        val ISSUE: Issue = Issue.create(
            id = "RunBlockingInTest",
            briefDescription = "Using runBlocking in tests",
            explanation = """
                `runTest` of kotlinx-coroutines-test is recommended for testing coroutines. Unlike \
                `runBlocking`, it skips delays, controls virtual time and reports uncaught exceptions \
                of child coroutines.
            """,
            category = Category.CORRECTNESS,
            priority = 5,
            severity = Severity.ERROR,
            implementation = Implementation(
                RunBlockingInTestDetector::class.java,
                EnumSet.of(Scope.JAVA_FILE, Scope.TEST_SOURCES),
                Scope.JAVA_FILE_SCOPE
            )
        )
    }
}
