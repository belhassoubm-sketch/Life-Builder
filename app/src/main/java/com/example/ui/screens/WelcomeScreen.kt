package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.AppLanguage
import com.example.ui.components.LifeBuilderLogoMark
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.DarkInkPrimary
import com.example.ui.theme.DarkInkSecondary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.IvoryBorder
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LuminousTeal
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SoftWhiteCard
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun WelcomeScreen(
    currentName: String,
    onTryDemo: () -> Unit,
    onSaveProfileAndEnter: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var showLangMenu by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var draftName by remember(currentName) { mutableStateOf(currentName) }
    var nameError by remember { mutableStateOf(false) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_welcome_hero_1798732441704)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
    ) {
        // Subtle ambient artwork header
        AsyncImage(
            model = R.drawable.img_welcome_hero_1798732441704,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianCanvas.copy(alpha = 0.55f),
                            ObsidianCanvas.copy(alpha = 0.85f),
                            ObsidianCanvas
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                // Header: Brand Mark + Language Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LifeBuilderLogoMark(modifier = Modifier.size(38.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleLarge,
                            color = DarkInkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box {
                        Surface(
                            onClick = { showLangMenu = true },
                            shape = RoundedCornerShape(50),
                            color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.testTag("welcome_language_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = strings.languageLabel,
                                    tint = LuminousTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = language.code.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DarkInkPrimary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showLangMenu,
                            onDismissRequest = { showLangMenu = false }
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang.nativeLabel) },
                                    onClick = {
                                        onSelectLanguage(lang)
                                        showLangMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LuminousTeal.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, LuminousTeal.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = strings.welcomeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousTeal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Value Proposition
                Text(
                    text = strings.welcomeTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = DarkInkPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.welcomeSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DarkInkSecondary
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Primary & Secondary CTAs
                Button(
                    onClick = onTryDemo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("welcome_try_demo_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuminousTeal,
                        contentColor = ObsidianCanvas
                    )
                ) {
                    Text(
                        text = strings.tryDemo,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { showProfileDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("welcome_profile_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkInkPrimary)
                ) {
                    Text(strings.signInLocal, style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Styled Phone-Frame App Preview
                PhoneFramePreview(
                    dateLabel = strings.phonePreviewDate,
                    greeting = strings.phonePreviewGreeting,
                    tasksLabel = strings.phonePreviewTasks,
                    morningLabel = strings.morningBlock,
                    afternoonLabel = strings.afternoonBlock,
                    captureLabel = strings.captureButton,
                    note = strings.previewModeNote
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Feature Highlights
                WelcomeFeatureRow(
                    icon = Icons.Rounded.WbSunny,
                    title = strings.featureFocusTitle,
                    description = strings.featureFocusDesc
                )
                Spacer(modifier = Modifier.height(10.dp))
                WelcomeFeatureRow(
                    icon = Icons.Rounded.GridView,
                    title = strings.featureProjectsTitle,
                    description = strings.featureProjectsDesc
                )
                Spacer(modifier = Modifier.height(10.dp))
                WelcomeFeatureRow(
                    icon = Icons.Rounded.Lock,
                    title = strings.featurePrivacyTitle,
                    description = strings.featurePrivacyDesc
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(strings.localProfileTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.localProfileDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = {
                            draftName = it
                            nameError = false
                        },
                        label = { Text(strings.displayNameLabel) },
                        isError = nameError,
                        supportingText = if (nameError) {
                            { Text(strings.requiredFieldError) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("local_profile_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.trim().isEmpty()) {
                            nameError = true
                        } else {
                            showProfileDialog = false
                            onSaveProfileAndEnter(draftName.trim())
                        }
                    },
                    modifier = Modifier.testTag("local_profile_save_button")
                ) {
                    Text(strings.saveAndEnter)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun PhoneFramePreview(
    dateLabel: String,
    greeting: String,
    tasksLabel: String,
    morningLabel: String,
    afternoonLabel: String,
    captureLabel: String,
    note: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xFF202A36))
                .border(1.5.dp, LuminousTeal.copy(alpha = 0.35f), RoundedCornerShape(30.dp))
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(IvoryCanvas)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Status pill notch
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(44.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(IvoryBorder)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(TealPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("NA", style = MaterialTheme.typography.labelSmall, color = SoftWhiteCard)
                    }
                }

                // Progress bar card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftWhiteCard,
                    border = BorderStroke(1.dp, IvoryBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tasksLabel, style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                            Text("33%", style = MaterialTheme.typography.labelMedium, color = TealPrimary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(TealContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.36f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(TealPrimary)
                            )
                        }
                    }
                }

                // Quick capture mock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftWhiteCard)
                        .border(1.dp, IvoryBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Podcast idea...",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Surface(shape = RoundedCornerShape(8.dp), color = TealPrimary) {
                        Text(
                            text = captureLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftWhiteCard,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Mini schedule preview
                PreviewTaskLine(label = morningLabel, title = "Review daily priorities", done = true)
                PreviewTaskLine(label = afternoonLabel, title = "Draft launch hero copy", done = false)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = note,
            style = MaterialTheme.typography.labelSmall,
            color = DarkInkSecondary
        )
    }
}

@Composable
private fun PreviewTaskLine(label: String, title: String, done: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SoftWhiteCard)
            .border(1.dp, IvoryBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (done) SageSuccess else AmberAccent.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = InkPrimary)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        }
    }
}

@Composable
private fun WelcomeFeatureRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LuminousTeal.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LuminousTeal,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DarkInkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkInkSecondary
                )
            }
        }
    }
}
