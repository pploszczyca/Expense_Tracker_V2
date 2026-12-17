package com.example.expensetrackerv2.screenshots

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import java.io.File
import kotlin.math.abs

/**
 * Captures the Compose root node into an [Android Bitmap] using Robolectric Native Graphics.
 */
fun ComposeTestRule.captureRootBitmap(): Bitmap {
    waitForIdle()
    return onRoot().captureToImage().asAndroidBitmap()
}

/**
 * Compares rendered Compose bitmaps against golden PNG snapshots stored in [snapshotsDir],
 * or records new golden PNGs when [isRecordMode] is enabled (`-PrecordScreenshots=true`).
 */
class ScreenshotVerifier(
    private val snapshotsDir: File = defaultSnapshotsDir(),
    private val failureDir: File = defaultFailureDir(),
    private val isRecordMode: Boolean = java.lang.Boolean.getBoolean("recordScreenshots"),
) {

    fun assertMatchesSnapshot(
        name: String,
        bitmap: Bitmap,
        maxPercentDiff: Double = DEFAULT_MAX_PERCENT_DIFF,
        maxChannelDiff: Int = DEFAULT_MAX_CHANNEL_DIFF,
    ) {
        require(bitmap.width > 0 && bitmap.height > 0) {
            "Captured bitmap for '$name' has invalid dimensions: ${bitmap.width}x${bitmap.height}"
        }
        assertNonBlankBitmap(name, bitmap)

        val goldenFile = File(snapshotsDir, "$name.png")
        if (isRecordMode) {
            snapshotsDir.mkdirs()
            writePng(goldenFile, bitmap)
            return
        }

        if (!goldenFile.exists()) {
            throw AssertionError(
                "Golden snapshot missing: ${goldenFile.absolutePath}. " +
                    "Record snapshots with -PrecordScreenshots=true.",
            )
        }

        val expected = decodeGoldenBitmap(goldenFile)
        if (bitmap.width != expected.width || bitmap.height != expected.height) {
            failureDir.mkdirs()
            val actualFile = File(failureDir, "${name}_actual.png")
            val expectedCopy = File(failureDir, "${name}_expected.png")
            writePng(actualFile, bitmap)
            writePng(expectedCopy, expected)
            throw AssertionError(
                "Snapshot '$name' dimensions mismatch: expected ${expected.width}x${expected.height}, " +
                    "actual ${bitmap.width}x${bitmap.height}. Saved artifacts in ${failureDir.absolutePath}",
            )
        }

        val totalPixels = bitmap.width * bitmap.height
        val actualPixels = IntArray(totalPixels)
        val expectedPixels = IntArray(totalPixels)
        bitmap.getPixels(actualPixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        expected.getPixels(expectedPixels, 0, expected.width, 0, 0, expected.width, expected.height)

        var diffCount = 0
        val diffPixels = IntArray(totalPixels)
        for (i in 0 until totalPixels) {
            val aPx = actualPixels[i]
            val ePx = expectedPixels[i]
            val channelDiff = maxChannelDelta(aPx, ePx)
            if (channelDiff > maxChannelDiff) {
                diffCount++
                diffPixels[i] = Color.RED
            } else {
                // Dim matching background pixels to make red diff markers stand out clearly.
                val r = (Color.red(aPx) * 0.35f).toInt()
                val g = (Color.green(aPx) * 0.35f).toInt()
                val b = (Color.blue(aPx) * 0.35f).toInt()
                diffPixels[i] = Color.argb(Color.alpha(aPx), r, g, b)
            }
        }

        val diffPercent = diffCount * 100.0 / totalPixels
        if (diffPercent > maxPercentDiff) {
            failureDir.mkdirs()
            val actualFile = File(failureDir, "${name}_actual.png")
            val expectedCopy = File(failureDir, "${name}_expected.png")
            val diffFile = File(failureDir, "${name}_diff.png")
            writePng(actualFile, bitmap)
            writePng(expectedCopy, expected)
            val diffBitmap = Bitmap.createBitmap(diffPixels, bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
            writePng(diffFile, diffBitmap)
            throw AssertionError(
                "Snapshot '$name' differed by %.3f%% (%d/%d pixels > channelDiff %d, limit %.3f%%). "
                    .format(diffPercent, diffCount, totalPixels, maxChannelDiff, maxPercentDiff) +
                    "Actual: ${actualFile.absolutePath}, Diff: ${diffFile.absolutePath}",
            )
        }
    }

    private fun assertNonBlankBitmap(name: String, bitmap: Bitmap) {
        val totalPixels = bitmap.width * bitmap.height
        val pixels = IntArray(totalPixels)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val firstColor = pixels[0]
        val hasDistinctColor = pixels.any { it != firstColor }
        if (!hasDistinctColor) {
            throw AssertionError(
                "Captured bitmap for '$name' is a uniform single-color frame (0x${Integer.toHexString(firstColor)}).",
            )
        }
    }

    private fun maxChannelDelta(pixelA: Int, pixelB: Int): Int {
        val dA = abs(Color.alpha(pixelA) - Color.alpha(pixelB))
        val dR = abs(Color.red(pixelA) - Color.red(pixelB))
        val dG = abs(Color.green(pixelA) - Color.green(pixelB))
        val dB = abs(Color.blue(pixelA) - Color.blue(pixelB))
        return maxOf(dA, dR, dG, dB)
    }

    private fun decodeGoldenBitmap(file: File): Bitmap {
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inScaled = false
        }
        return requireNotNull(BitmapFactory.decodeFile(file.absolutePath, options)) {
            "Failed to decode golden snapshot at ${file.absolutePath}"
        }
    }

    private fun writePng(file: File, bitmap: Bitmap) {
        file.outputStream().use { out ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                "Failed to compress PNG snapshot to ${file.absolutePath}"
            }
        }
    }

    companion object {
        const val DEFAULT_MAX_PERCENT_DIFF = 0.2
        const val DEFAULT_MAX_CHANNEL_DIFF = 2

        private fun defaultSnapshotsDir(): File =
            System.getProperty("snapshotsDir")
                ?.takeIf { it.isNotBlank() }
                ?.let(::File)
                ?: File("src/test/snapshots")

        private fun defaultFailureDir(): File =
            System.getProperty("screenshotFailureDir")
                ?.takeIf { it.isNotBlank() }
                ?.let(::File)
                ?: File("build/outputs/screenshots")
    }
}
