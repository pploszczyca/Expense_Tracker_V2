package com.example.expensetrackerv2.screenshots

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class ScreenshotVerifierTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun recordMode_savesGoldenPng_andRejectsBlankBitmap() {
        val snapshotsDir = tempFolder.newFolder("snapshots")
        val failureDir = tempFolder.newFolder("failures")
        val verifier = ScreenshotVerifier(snapshotsDir, failureDir, isRecordMode = true)

        val blank = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE)
        }
        try {
            verifier.assertMatchesSnapshot("blank", blank)
            fail("Expected uniform blank bitmap to be rejected")
        } catch (expected: AssertionError) {
            assertTrue(expected.message!!.contains("uniform single-color"))
        }

        val valid = sampleBitmap(Color.WHITE, Color.BLACK)
        verifier.assertMatchesSnapshot("sample", valid)
        assertTrue(File(snapshotsDir, "sample.png").exists())
    }

    @Test
    fun verifyMode_passesWithinChannelTolerance_andWritesDiffOnMismatch() {
        val snapshotsDir = tempFolder.newFolder("snapshots")
        val failureDir = tempFolder.newFolder("failures")
        val recorder = ScreenshotVerifier(snapshotsDir, failureDir, isRecordMode = true)
        val verifier = ScreenshotVerifier(snapshotsDir, failureDir, isRecordMode = false)

        val golden = sampleBitmap(Color.WHITE, Color.rgb(100, 100, 100))
        recorder.assertMatchesSnapshot("card", golden)

        // Exact match passes
        verifier.assertMatchesSnapshot("card", golden)

        // Within maxChannelDiff (delta = 2) passes
        val minorAntiAliasing = sampleBitmap(Color.WHITE, Color.rgb(102, 100, 99))
        verifier.assertMatchesSnapshot("card", minorAntiAliasing)

        // Significant change fails and produces _actual, _expected, and _diff PNGs
        val changed = sampleBitmap(Color.WHITE, Color.BLUE)
        try {
            verifier.assertMatchesSnapshot("card", changed)
            fail("Expected pixel mismatch failure")
        } catch (expected: AssertionError) {
            assertTrue(expected.message!!.contains("differed by"))
            assertTrue(File(failureDir, "card_actual.png").exists())
            assertTrue(File(failureDir, "card_expected.png").exists())
            assertTrue(File(failureDir, "card_diff.png").exists())
        }
    }

    @Test
    fun verifyMode_failsOnMissingGoldenAndDimensionMismatch() {
        val snapshotsDir = tempFolder.newFolder("snapshots")
        val failureDir = tempFolder.newFolder("failures")
        val recorder = ScreenshotVerifier(snapshotsDir, failureDir, isRecordMode = true)
        val verifier = ScreenshotVerifier(snapshotsDir, failureDir, isRecordMode = false)

        try {
            verifier.assertMatchesSnapshot("missing", sampleBitmap(Color.WHITE, Color.BLACK))
            fail("Expected missing golden error")
        } catch (expected: AssertionError) {
            assertTrue(expected.message!!.contains("-PrecordScreenshots=true"))
        }

        recorder.assertMatchesSnapshot("sized", sampleBitmap(Color.WHITE, Color.BLACK, width = 20, height = 20))
        try {
            verifier.assertMatchesSnapshot("sized", sampleBitmap(Color.WHITE, Color.BLACK, width = 16, height = 20))
            fail("Expected dimension mismatch error")
        } catch (expected: AssertionError) {
            assertTrue(expected.message!!.contains("dimensions mismatch"))
            assertTrue(File(failureDir, "sized_actual.png").exists())
            assertTrue(File(failureDir, "sized_expected.png").exists())
        }
    }

    private fun sampleBitmap(
        bgColor: Int,
        fgColor: Int,
        width: Int = 20,
        height: Int = 20,
    ): Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        eraseColor(bgColor)
        for (x in 2 until width - 2) {
            for (y in 2 until height - 2) {
                setPixel(x, y, fgColor)
            }
        }
    }
}
