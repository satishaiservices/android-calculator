package `in`.satishyadav.ganakayantram.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Hardened launcher for external URLs and email intents.
 * Validates URI schemes strictly and guards against ActivityNotFoundException / intent spoofing.
 */
object SafeIntentLauncher {

    fun openHttpsUrl(context: Context, url: String, chooserTitle: String): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true) || uri.host.isNullOrBlank()) {
            return false
        }

        val viewIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        return launchWithChooser(context, viewIntent, chooserTitle)
    }

    fun openEmailChooser(
        context: Context,
        emailAddress: String,
        subject: String,
        chooserTitle: String
    ): Boolean {
        if (emailAddress.isBlank() || !emailAddress.contains("@")) return false
        val uri = Uri.parse("mailto:${Uri.encode(emailAddress)}?subject=${Uri.encode(subject)}")
        val mailIntent = Intent(Intent.ACTION_SENDTO, uri)
        return launchWithChooser(context, mailIntent, chooserTitle)
    }

    private fun launchWithChooser(
        context: Context,
        targetIntent: Intent,
        chooserTitle: String
    ): Boolean {
        val pm = context.packageManager
        if (targetIntent.resolveActivity(pm) == null) {
            return false
        }
        val chooser = Intent.createChooser(targetIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
