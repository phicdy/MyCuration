package com.phicdy.mycuration.util

import android.content.Context
import android.content.pm.PackageManager.NameNotFoundException
import java.io.File

object FileUtil {

    fun getAppPath(context: Context): String {
        val pkgMgr = context.packageManager
        try {
            val path = pkgMgr.getPackageInfo(context.packageName, 0).applicationInfo?.dataDir
                ?: return ""
            return if (path.endsWith("/")) {
                path
            } else {
                "$path/"
            }
        } catch (e: NameNotFoundException) {
            e.printStackTrace()
        }

        return ""
    }

    lateinit var appPath: String
    fun setUpAppPath(context: Context) {
        appPath = getAppPath(context)
    }

    fun iconSaveFolder(): String {
        return appPath + "icons/"
    }

}
