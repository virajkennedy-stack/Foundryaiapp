package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserRepository
import com.example.ui.components.FoundryCard
import com.example.ui.components.FoundryPrimaryButton
import com.example.ui.components.FoundrySymbol
import com.example.ui.components.FoundryTextField
import com.example.ui.theme.FoundryCyanAccent
import com.example.ui.theme.FoundryEmeraldAccent
import com.example.ui.theme.FoundryOrangePrimary
import com.example.ui.theme.FoundryPurpleSecondary
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    userRepository: UserRepository,
    onOnboardingComplete: () -> Unit
) {
    val activeUser by userRepository.activeUserFlow.collectAsState(initial = null)
    var step by remember { mutableIntStateOf(1) }

    var displayName by remember { mutableStateOf(activeUser?.displayName ?: "") }
    var selectedPersonality by remember { mutableStateOf(activeUser?.personalityPreference ?: "BALANCED") }
    var selectedAppearance by remember { mutableStateOf(activeUser?.appearancePreference ?: "DARK") }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Ambient background glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            FoundryOrangePrimary.copy(alpha = 0.10f),
                            FoundryPurpleSecondary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = 1200f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FoundrySymbol(size = 32.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "FOUNDRY SETUP",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Step progress pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..3) {
                        Box(
                            modifier = Modifier
                                .width(if (step == i) 24.dp else 12.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (step >= i) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                label = "OnboardingSteps"
            ) { currentStep ->
                when (currentStep) {
                    1 -> StepDisplayName(
                        name = displayName,
                        onNameChange = { displayName = it }
                    )
                    2 -> StepPersonality(
                        selected = selectedPersonality,
                        onSelect = { selectedPersonality = it }
                    )
                    3 -> StepAppearance(
                        selected = selectedAppearance,
                        onSelect = { selectedAppearance = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FoundryPrimaryButton(
                text = if (step < 3) "Continue" else "Finish Setup",
                onClick = {
                    if (step < 3) {
                        step++
                    } else {
                        coroutineScope.launch {
                            userRepository.completeOnboarding(
                                displayName = displayName,
                                personality = selectedPersonality,
                                appearance = selectedAppearance
                            )
                            onOnboardingComplete()
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StepDisplayName(
    name: String,
    onNameChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "What should we call you?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Your display name will be personalized across your AI conversations and workspace deliverables.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        FoundryTextField(
            value = name,
            onValueChange = onNameChange,
            label = "Your Name / Handle",
            placeholder = "e.g. Alex Vance"
        )
    }
}

@Composable
private fun StepPersonality(
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Choose Assistant Vibe",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Select how Foundry's AI co-pilot communicates and assists you.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        PersonalityOptionCard(
            title = "Relaxed & Encouraging",
            desc = "Gentle prompts, low pressure, supportive breakdown of goals.",
            key = "CHILL",
            icon = Icons.Default.Spa,
            accentColor = FoundryEmeraldAccent,
            isSelected = selected == "CHILL",
            onClick = { onSelect("CHILL") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PersonalityOptionCard(
            title = "Balanced & Pragmatic",
            desc = "Concise insights, structured action items, direct execution guidance.",
            key = "BALANCED",
            icon = Icons.Default.Psychology,
            accentColor = FoundryOrangePrimary,
            isSelected = selected == "BALANCED",
            onClick = { onSelect("BALANCED") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PersonalityOptionCard(
            title = "High-Intensity Challenger",
            desc = "Sprint accountability, high-efficiency critique, and no-excuses push.",
            key = "CHALLENGER",
            icon = Icons.Default.RocketLaunch,
            accentColor = FoundryPurpleSecondary,
            isSelected = selected == "CHALLENGER",
            onClick = { onSelect("CHALLENGER") }
        )
    }
}

@Composable
private fun PersonalityOptionCard(
    title: String,
    desc: String,
    key: String,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

    FoundryCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        containerColor = containerColor,
        borderColor = borderColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepAppearance(
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Preferred Theme",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Select your default appearance mode. You can adjust this anytime in Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AppearanceOption(
                label = "Dark Mode",
                icon = Icons.Default.DarkMode,
                key = "DARK",
                isSelected = selected == "DARK",
                onSelect = { onSelect("DARK") },
                modifier = Modifier.weight(1f)
            )

            AppearanceOption(
                label = "Light Mode",
                icon = Icons.Default.LightMode,
                key = "LIGHT",
                isSelected = selected == "LIGHT",
                onSelect = { onSelect("LIGHT") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AppearanceOption(
    label: String,
    icon: ImageVector,
    key: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable { onSelect() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
