package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.model.BrandSettings
import com.example.i18n.stringsFor
import com.example.ui.components.BrandLogoMark
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald

@Composable
fun AuthScreen(
    brand: BrandSettings,
    languageCode: String,
    onLanguageSelected: (String) -> Unit,
    onViewOnboarding: () -> Unit,
    onExploreAsGuest: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = remember(languageCode) { stringsFor(languageCode) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedAuthTab by remember { mutableIntStateOf(0) }

    // UI-ready Email & Phone fields (require enabling providers in Firebase Console)
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var providerNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = Color(0xFFB4C2D4),
        cursorColor = ChampagneGold,
        focusedLeadingIconColor = ChampagneGold,
        unfocusedLeadingIconColor = Color(0xFFB4C2D4),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightNavy, Color(0xFF07232B), DeepEmerald)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BrandLogoMark(brand = brand, size = 90.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = brand.appName.uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "अपनी हिम्मत आरआर • اپنی ہمت آر آر",
                style = MaterialTheme.typography.titleMedium,
                color = ChampagneGold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.taglineDefault,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFD5E3E6),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.foundedBy,
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold.copy(alpha = 0.85f),
            )

            Spacer(Modifier.height(20.dp))

            // Language quick selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("en" to "English", "ur" to "اردو", "ar" to "العربية", "hi" to "हिन्दी").forEach { (code, label) ->
                    FilterChip(
                        selected = languageCode == code,
                        onClick = { onLanguageSelected(code) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        modifier = Modifier.weight(1f).testTag("auth_lang_$code"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = MidnightNavy,
                            containerColor = Color.White.copy(alpha = 0.08f),
                            labelColor = Color.White,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Prominent Guest Preview CTA right above/easy to reach before login
            OutlinedButton(
                onClick = onExploreAsGuest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("explore_guest_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, ChampagneGold),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = RoyalEmerald.copy(alpha = 0.35f),
                    contentColor = Color.White,
                ),
            ) {
                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(10.dp))
                Text("Explore as Guest / Preview App", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.07f),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Sign In to Sync Cloud Data",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(12.dp))

                    TabRow(
                        selectedTabIndex = selectedAuthTab,
                        containerColor = Color.White.copy(alpha = 0.06f),
                        contentColor = ChampagneGold,
                        indicator = { tabPositions ->
                            if (selectedAuthTab < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedAuthTab]),
                                    color = ChampagneGold,
                                )
                            }
                        },
                        divider = { HorizontalDivider(color = Color.White.copy(alpha = 0.14f)) },
                    ) {
                        Tab(
                            selected = selectedAuthTab == 0,
                            onClick = { selectedAuthTab = 0; providerNotice = null },
                            text = { Text("Google", maxLines = 1) },
                            modifier = Modifier.testTag("auth_tab_google"),
                        )
                        Tab(
                            selected = selectedAuthTab == 1,
                            onClick = { selectedAuthTab = 1; providerNotice = null },
                            text = { Text("Email", maxLines = 1) },
                            modifier = Modifier.testTag("auth_tab_email"),
                        )
                        Tab(
                            selected = selectedAuthTab == 2,
                            onClick = { selectedAuthTab = 2; providerNotice = null },
                            text = { Text("Phone", maxLines = 1) },
                            modifier = Modifier.testTag("auth_tab_phone"),
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF7F1D1D).copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.5f)),
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFECACA),
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    when (selectedAuthTab) {
                        0 -> {
                            Text(
                                text = "Primary secure sign-in via Google Credential Manager. The very first verified user automatically receives the Founder/Admin role.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD5E3E6),
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    isLoading = true
                                    errorMessage = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            isLoading = false
                                        },
                                    )
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_sign_in_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = MidnightNavy,
                                ),
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = MidnightNavy,
                                        strokeWidth = 2.5.dp,
                                    )
                                } else {
                                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.size(10.dp))
                                    Text(strings.signInWithGoogle, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        1 -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it },
                                    label = { Text("Email Address") },
                                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
                                )
                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it },
                                    label = { Text("Password") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                                )
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = ChampagneGold.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Icon(Icons.Rounded.Info, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Email/Password sign-in is UI-ready and awaits enabling the Email/Password provider in Firebase Console. Use Continue with Google for live cloud login.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE5EEF0),
                                        )
                                    }
                                }
                                if (providerNotice != null) {
                                    Text(
                                        text = providerNotice ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampagneGold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Button(
                                    onClick = {
                                        providerNotice = "Enable Email/Password in Firebase Console to activate this form. Switching to Google tab lets you sign in now."
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_email_continue_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                                ) {
                                    Text("Email Login (Setup Required)", fontWeight = FontWeight.Bold)
                                }
                                TextButton(
                                    onClick = { selectedAuthTab = 0; providerNotice = null },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                ) {
                                    Text("Switch to Continue with Google", color = ChampagneGold)
                                }
                            }
                        }
                        else -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it },
                                    label = { Text("Phone Number (+92 / +91 / +971)") },
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("auth_phone_input"),
                                )
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = it },
                                    label = { Text("6-Digit Verification OTP") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("auth_otp_input"),
                                )
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = ChampagneGold.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Icon(Icons.Rounded.Info, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Phone OTP sign-in is UI-ready and awaits enabling Phone Authentication in Firebase Console. Use Continue with Google for live cloud login.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE5EEF0),
                                        )
                                    }
                                }
                                if (providerNotice != null) {
                                    Text(
                                        text = providerNotice ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampagneGold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Button(
                                    onClick = {
                                        providerNotice = "Enable Phone OTP in Firebase Console to send SMS codes. Use Continue with Google for live sign-in."
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_phone_continue_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                                ) {
                                    Text("Phone OTP (Setup Required)", fontWeight = FontWeight.Bold)
                                }
                                TextButton(
                                    onClick = { selectedAuthTab = 0; providerNotice = null },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                ) {
                                    Text("Switch to Continue with Google", color = ChampagneGold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Role-based access • First verified user becomes Admin",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB4C2D4),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                        Text(
                            text = "Zero ads • Halal-moderated educational community",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB4C2D4),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onViewOnboarding) {
                Text("View Platform Mission & Intro", color = Color(0xFFD5E3E6))
            }
        }
    }
}
