package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.BuildConfig
import `in`.satishyadav.ganakayantram.ui.theme.ThemeMode
import `in`.satishyadav.ganakayantram.util.SafeIntentLauncher

private const val CONTACT_EMAIL = "hello@satishyadav.in"
private const val CONTACT_WEBSITE = "https://www.satishyadav.in"
private const val CONTACT_PHONE_E164 = "+919738330729"
private const val CONTACT_WHATSAPP_DIGITS = "919738330729"
private const val CONTACT_LINKEDIN = "https://www.linkedin.com/in/satish-yadav-69133317a/"

private const val VERBATIM_BIO =
    "This Free Application is Created by “Satish Yadav”, A Computer Science Engineer with Engineering and Master’s Degrees in Computer Science Engineering and Information Technology and various Global Tech Certifications like A+, N+, Linux,+ CCNA, JS, CSS, C++, Python, SEO, AI/ML, AI Development, AI Tools,  etc. Professionally, a Software Development Engineer and A Creative Freelancer with around 14+ years of experience in Tech Fields like Hardware Administration, Advanced Network Engineering, Web Development, Software Development, Cloud Infrastructure and AI/ML, and have worked with different startups and various global brand names like “Taboola and MSN” "

private const val VERBATIM_CONTACT_HEADER =
    "Want to talk and join me for work? Feel free to contact me at:"

@Composable
fun AboutModal(
    themeMode: ThemeMode,
    onResetThemeToAuto: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var launchFeedback by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GanakayantramMiniLogo(size = 34.dp)
                Column {
                    Text(
                        text = "Gaṇakayantram",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "100% Native & Offline • Zero INTERNET permission, zero ads, zero tracking, no cloud backup.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (themeMode != ThemeMode.AUTO) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.8f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Manual theme active",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(onClick = onResetThemeToAuto) {
                                Text(
                                    text = "Restore Auto",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Text(
                    text = VERBATIM_BIO,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = VERBATIM_CONTACT_HEADER,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContactActionRow(
                        icon = Icons.Rounded.Email,
                        text = "- Email: hello@satishyadav.in"
                    ) {
                        val ok = SafeIntentLauncher.openEmailChooser(
                            context = context,
                            emailAddress = CONTACT_EMAIL,
                            subject = "Gaṇakayantram v${BuildConfig.VERSION_NAME}",
                            chooserTitle = "Send Email"
                        )
                        launchFeedback = if (ok) null else "No email app installed on this offline device."
                    }

                    ContactActionRow(
                        icon = Icons.Rounded.Language,
                        text = "- Website: www.satishyadav.in"
                    ) {
                        val ok = SafeIntentLauncher.openHttpsUrl(
                            context = context,
                            url = CONTACT_WEBSITE,
                            chooserTitle = "Open Website"
                        )
                        launchFeedback = if (ok) null else "No browser app installed on this offline device."
                    }

                    ContactActionRow(
                        icon = Icons.Rounded.Call,
                        text = "- Phone/WhatsApp: +91-973-833-0729 (India)"
                    ) {
                        val ok = SafeIntentLauncher.openPhoneOrWhatsApp(
                            context = context,
                            phoneNumberE164 = CONTACT_PHONE_E164,
                            whatsappDigits = CONTACT_WHATSAPP_DIGITS,
                            chooserTitle = "Call or Message on WhatsApp"
                        )
                        launchFeedback = if (ok) null else "No phone or WhatsApp app found on this device."
                    }

                    ContactActionRow(
                        icon = Icons.Rounded.Person,
                        text = "- LinkedIn: https://www.linkedin.com/in/satish-yadav-69133317a/"
                    ) {
                        val ok = SafeIntentLauncher.openHttpsUrl(
                            context = context,
                            url = CONTACT_LINKEDIN,
                            chooserTitle = "Open LinkedIn Profile"
                        )
                        launchFeedback = if (ok) null else "No browser or LinkedIn app installed on this device."
                    }
                }

                if (launchFeedback != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = launchFeedback!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun ContactActionRow(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = text,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
