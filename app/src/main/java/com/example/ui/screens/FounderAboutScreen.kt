package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BrandSettings
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import java.io.ByteArrayOutputStream

@Composable
fun FounderAvatarMark(
    photoBase64: String,
    size: Dp = 128.dp,
    modifier: Modifier = Modifier,
) {
    val customBitmap = remember(photoBase64) {
        if (photoBase64.isBlank()) null
        else try {
            val bytes = Base64.decode(photoBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MidnightNavy)
            .border(3.dp, ChampagneGold, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap.asImageBitmap(),
                contentDescription = "Founder Ragib Rehan portrait",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Image(
                painter = painterResource(R.drawable.img_founder_ragib),
                contentDescription = "Founder Ragib Rehan portrait",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

internal fun encodePickedImageToBase64(context: Context, uri: Uri, maxSide: Int = 512, quality: Int = 82): String? {
    return try {
        val stream = context.contentResolver.openInputStream(uri) ?: return null
        val original = stream.use { BitmapFactory.decodeStream(it) } ?: return null
        val scale = (maxSide.toFloat() / maxOf(original.width, original.height)).coerceAtMost(1f)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true,
            )
        } else original
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}

@Composable
fun FounderAboutScreen(
    brand: BrandSettings,
    founderPhotoBase64: String,
    onFounderPhotoUpdated: (String) -> Unit,
    onAppLogoUpdated: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val founderPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodePickedImageToBase64(context, uri)?.let(onFounderPhotoUpdated)
        }
    }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodePickedImageToBase64(context, uri, maxSide = 360, quality = 86)?.let(onAppLogoUpdated)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("founder_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Founder / About", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Rehan Foundation • ${brand.founderName}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
            }
        }

        // Hero Card with Circular Founder Photo + clickable "+" upload icon
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(MidnightNavy, DeepEmerald, RoyalEmerald.copy(alpha = 0.9f)))
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ChampagneGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = "REHAN FOUNDATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    // Circular frame + clickable "+" icon (minimum 48.dp touch target!)
                    Box(contentAlignment = Alignment.BottomEnd) {
                        FounderAvatarMark(photoBase64 = founderPhotoBase64, size = 144.dp)
                        Surface(
                            onClick = {
                                founderPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = CircleShape,
                            color = ChampagneGold,
                            shadowElevation = 6.dp,
                            border = BorderStroke(2.dp, MidnightNavy),
                            modifier = Modifier.testTag("upload_founder_photo_plus"),
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Upload Founder Photo",
                                    tint = MidnightNavy,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Tap the + button to upload or replace the Founder's photo anytime",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5E3E6),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = brand.founderName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Founder & Visionary • Rehan Foundation",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Dedicated to building dignified, halal-approved education and ethical teacher recruitment across Urdu, English, Arabic, Mathematics, CS, and future-ready AI literacy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2ECEF),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                founderPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                            modifier = Modifier.testTag("upload_founder_photo_btn"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Upload Photo", fontWeight = FontWeight.Bold)
                        }
                        if (founderPhotoBase64.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onFounderPhotoUpdated("") },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            ) {
                                Text("Reset", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Direct App Logo Upload Card with "+" icon
        item {
            LuxuryCard(borderColor = ChampagneGold.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        BrandLogoMark(brand = brand, size = 76.dp)
                        Surface(
                            onClick = {
                                logoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = CircleShape,
                            color = ChampagneGold,
                            border = BorderStroke(1.5.dp, MidnightNavy),
                            modifier = Modifier.testTag("upload_app_logo_plus"),
                        ) {
                            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = "Upload App Logo", tint = MidnightNavy, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${brand.appName} Logo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Tap + to replace the Double RR app logo across Splash, Header, Login, and Profile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (brand.logoBase64.isNotBlank()) {
                            OutlinedButton(onClick = { onAppLogoUpdated("") }) {
                                Text("Restore Default RR")
                            }
                        }
                    }
                }
            }
        }

        // Rehan Foundation Pillars
        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("About Rehan Foundation", style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${brand.appName} is an educational and teacher recruitment platform created under Rehan Foundation to deliver zero-ad, respectful, high-trust digital learning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FoundationPillar(Icons.Rounded.Verified, "8-Point Halal", "Mandatory review", Modifier.weight(1f))
                        FoundationPillar(Icons.Rounded.Language, "4 Languages", "RTL Urdu & Arabic", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FoundationPillar(Icons.Rounded.Shield, "Zero Ads", "Safe for youth", Modifier.weight(1f))
                        FoundationPillar(Icons.Rounded.AutoAwesome, "AI Ready", "Ethical flagship", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationPillar(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
