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
 * Reports `runCatching` of the Kotlin standard library.
 */
class RunCatchingDetector : Detector(), SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> =
        listOf(UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext) = object : UElementHandler() {
        override fun visitCallExpression(node: UCallExpression) {
            if (node.methodName != "runCatching") return
            // Skip only when the call surely goes to a function outside the standard library
            val owner = node.resolve()?.containingClass?.qualifiedName
            if (owner != null && !owner.startsWith("kotlin.")) return
            context.report(
                ISSUE,
                node,
                context.getCallLocation(node, includeReceiver = false, includeArguments = false),
                "`runCatching` also catches `CancellationException`. Use `try`-`catch` with specific exceptions instead."
            )
        }
    }

    companion object {
        val ISSUE: Issue = Issue.create(
            id = "RunCatching",
            briefDescription = "Using runCatching",
            explanation = """
                `runCatching` catches every `Throwable`, including the `CancellationException` that \
                coroutines need to be rethrown, so it breaks cancellation. Use `try`-`catch` and catch \
                only the exceptions that the code can handle.
            """,
            category = Category.CORRECTNESS,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(
                RunCatchingDetector::class.java,
                EnumSet.of(Scope.JAVA_FILE, Scope.TEST_SOURCES),
                Scope.JAVA_FILE_SCOPE
            )
        )
    }
}
