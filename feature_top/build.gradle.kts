plugins {
    id("com.android.library")
    alias(libs.plugins.google.ksp)
    id("dagger.hilt.android.plugin")
}

android {
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures {
        buildConfig = true
    }
    namespace = "com.phicdy.mycuration.top"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":domain"))
    implementation(project(":feature_add_curation"))
    implementation(project(":feature_article_list"))
    implementation(project(":feature_curated_article_list"))
    implementation(project(":feature_curation_list"))
    implementation(project(":feature_feed_search"))
    implementation(project(":feature_filter_list"))
    implementation(project(":feature_register_filter"))
    implementation(project(":feature_rss_list"))
    implementation(project(":feature_setting"))
    implementation(project(":feature_util"))
    implementation(project(":repository"))
    implementation(project(":resource"))
    implementation(project(":tracker"))

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.core)
    implementation(libs.core.splashscreen)
    implementation(libs.constraintlayout)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.dagger.hilt)
    ksp(libs.dagger.hilt.compiler)

    implementation(libs.materialshowcaseview)

    implementation(libs.play.review)
    implementation(libs.play.review.ktx)
    implementation(libs.timber)
}
