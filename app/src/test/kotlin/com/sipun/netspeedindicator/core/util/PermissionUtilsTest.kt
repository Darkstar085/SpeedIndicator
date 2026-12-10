package com.sipun.netspeedindicator.core.util

import android.content.Context
import android.content.pm.PackageInstaller
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class PermissionUtilsTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun `isLikelyRestrictedSideload returns false below Android 13`() {
        assertFalse(PermissionUtils.isLikelyRestrictedSideload(context))
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
    fun `isLikelyRestrictedSideload returns false for store install`() {
        setInstallSource(PackageInstaller.PACKAGE_SOURCE_STORE)
        assertFalse(PermissionUtils.isLikelyRestrictedSideload(context))
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
    fun `isLikelyRestrictedSideload returns false for adb install`() {
        setInstallSource(PackageInstaller.PACKAGE_SOURCE_OTHER)
        assertFalse(PermissionUtils.isLikelyRestrictedSideload(context))
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
    fun `isLikelyRestrictedSideload returns true for local file sideload`() {
        setInstallSource(PackageInstaller.PACKAGE_SOURCE_LOCAL_FILE)
        assertTrue(PermissionUtils.isLikelyRestrictedSideload(context))
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
    fun `isLikelyRestrictedSideload returns true for downloaded file sideload`() {
        setInstallSource(PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE)
        assertTrue(PermissionUtils.isLikelyRestrictedSideload(context))
    }

    private fun setInstallSource(packageSource: Int) {
        Shadows.shadowOf(context.packageManager).setInstallSourceInfo(
            context.packageName,
            "com.google.android.packageinstaller",
            null,
            "com.google.android.packageinstaller",
            "com.google.android.packageinstaller",
            null,
            packageSource
        )
    }
}
