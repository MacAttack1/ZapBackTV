package com.lumen.tv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.lumen.tv.BuildConfig
import java.net.URLEncoder

/**
 * Crash reports go to the app's GitHub repository as issues: there's no server of our own, and the
 * repository is where fixes are made. A report becomes a pre-filled "new issue" page; you only
 * press Submit. On TVs (usually no browser) it's shown as a QR code to open on a phone.
 */
object IssueReport {
    /** Longest link a QR code stays easy to scan from the couch. */
    const val QR_MAX = 1900
    /** Browsers and GitHub handle links up to about this long. */
    const val BROWSER_MAX = 7000

    val available: Boolean get() = BuildConfig.GITHUB_REPO.contains('/')

    /** A link that opens GitHub's new-issue page with [report] filled in, trimmed to fit [maxLength]. */
    fun crashUrl(report: String, maxLength: Int): String {
        val lines = report.lines()
        val problem = lines.firstOrNull { "Exception" in it || "Error" in it }?.trim()
            ?.substringAfterLast('.')?.take(90) ?: "app closed unexpectedly"
        val title = "Crash: $problem"
        var n = lines.size
        while (true) {
            val shown = lines.take(n).joinToString("\n") + if (n < lines.size) "\n… (${lines.size - n} more lines)" else ""
            val body = "Sent from the crash screen in the app.\n\n```\n$shown\n```\n"
            val url = issueUrl(title, body, label = "crash")
            if (url.length <= maxLength || n <= 6) return url
            n -= if (n > 40) 10 else 2
        }
    }

    /** A blank problem report with the app version and device filled in. */
    fun problemUrl(): String = issueUrl(
        "Problem: ",
        "What happened?\n\n\nWhat did you expect?\n\n\n---\nZapBackTV ${BuildConfig.VERSION_NAME} · Android ${android.os.Build.VERSION.RELEASE} · ${android.os.Build.MODEL}\n",
        label = "bug",
    )

    private fun issueUrl(title: String, body: String, label: String) =
        "https://github.com/${BuildConfig.GITHUB_REPO}/issues/new?labels=$label&title=${enc(title)}&body=${enc(body)}"

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")
}

/** A QR code for [text], drawn black on white with a quiet border so phones can read it. */
@Composable
fun QrCode(text: String, size: Dp, modifier: Modifier = Modifier) {
    val matrix: BitMatrix? = remember(text) {
        runCatching {
            QRCodeWriter().encode(
                text, BarcodeFormat.QR_CODE, 0, 0,
                mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L, EncodeHintType.MARGIN to 0),
            )
        }.getOrNull()
    }
    Box(modifier.size(size).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(10.dp)) {
        val m = matrix ?: return@Box
        Canvas(Modifier.size(size - 20.dp)) {
            val cell = this.size.width / m.width
            for (y in 0 until m.height) for (x in 0 until m.width) {
                if (m.get(x, y)) drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 0.5f, cell + 0.5f))
            }
        }
    }
}
