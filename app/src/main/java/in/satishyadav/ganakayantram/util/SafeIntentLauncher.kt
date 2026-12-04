package `in`.satishyadav.ganakayantram.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Hardened launcher for external URLs, email, and phone/WhatsApp actions.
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

    fun openPhoneOrWhatsApp(
        context: Context,
        phoneNumberE164: String,
        whatsappDigits: String,
        chooserTitle: String
    ): Boolean {
        val pm = context.packageManager
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumberE164"))
        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$whatsappDigits")).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }

        val dialResolved = dialIntent.resolveActivity(pm) != null
        val waResolved = waIntent.resolveActivity(pm) != null

        val primary: Intent
        val extras = mutableListOf<Intent>()
        when {
            dialResolved -> {
                primary = dialIntent
                if (waResolved) extras.add(waIntent)
            }
            waResolved -> {
                primary = waIntent
            }
            else -> return false
        }

        val chooser = Intent.createChooser(primary, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (extras.isNotEmpty()) {
                putExtra(Intent.EXTRA_INITIAL_INTENTS, extras.toTypedArray())
            }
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
