package com.phicdy.mycuration.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API

class MyCurationIssueRegistry : IssueRegistry() {

    override val issues = listOf(
        RunCatchingDetector.ISSUE,
        RunBlockingInTestDetector.ISSUE
    )

    override val api: Int = CURRENT_API

    override val vendor = Vendor(
        vendorName = "MyCuration",
        feedbackUrl = "https://github.com/phicdy/MyCuration/issues"
    )
}
