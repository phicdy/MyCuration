plugins {
    id("com.android.library")
}

android {
    defaultConfig {
        val admobId = property("ADMOB_ID_MYCURATION").toString()
        manifestPlaceholders["ad_app_id"] = admobId

        buildConfigField("String", "AD_APP_ID", "\"$admobId\"")
        resValue("string", "ad_unit_id_list", property("ADMOB_UNIT_ID_MYCURATION_LIST").toString())
        resValue("string", "ad_unit_id_fragment", property("ADMOB_UNIT_ID_MYCURATION_FRAGMENT").toString())
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures {
        buildConfig = true
        // Disabled by default since AGP 9
        resValues = true
    }
    namespace = "com.phicdy.mycuration.admob"
}

dependencies {
    implementation(project(":advertisement"))

    implementation(libs.firebase.ads)

    implementation(libs.recyclerview)
    implementation(libs.constraintlayout)

    implementation(libs.javax.inject)
}
