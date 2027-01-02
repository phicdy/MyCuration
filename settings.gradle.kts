pluginManagement {
    repositories {
        google()
        // Google's mirror of Maven Central. Maven Central itself rejects CI runs with "429 Too Many Requests"
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        gradlePluginPortal()
        mavenCentral()
    }
}

include(
    ":app",
    ":action_article_list",
    ":admob",
    ":advertisement",
    ":baselineprofile",
    ":core",
    ":di_common",
    ":domain",
    ":entity",
    ":feature_add_curation",
    ":feature_article_list",
    ":feature_curation_list",
    ":feature_curated_article_list",
    ":feature_feed_url_hook",
    ":feature_feed_search",
    ":feature_filter_list",
    ":feature_rss_list",
    ":feature_register_filter",
    ":feature_setting",
    ":feature_top",
    ":feature_util",
    ":feature_license",
    ":glide",
    ":benchmark",
    ":lint_rules",
    ":repository",
    ":resource",
    ":test_util",
    ":tracker",
    ":util",
)
