package com.example.passwordmanager.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

sealed interface DetailUiState {
    data object Locked : DetailUiState
    data class Unlocked(val password: String) : DetailUiState
    data class Canceled(
        val title: String = "Biometrie abgebrochen",
        val message: String = "Das Passwort bleibt verborgen."
    ) : DetailUiState
    data object KeyInvalidated : DetailUiState
}

private val VaultRed = Color(0xFFC62828)
private val VaultRedBackground = Color(0xFFFDECEC)

@Composable
fun PasswordDetailScreen(
    entry: PasswordListItem,
    state: DetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit,
    onRecreate: () -> Unit
) {
    var isPasswordVisible by remember(state) { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Zurück-Button wie im Mockup
        Text(
            text = "‹ Passwörter",
            color = VaultGreen,
            fontSize = 17.sp,
            modifier = Modifier
                .padding(top = 12.dp, bottom = 8.dp)
                .clickable(onClick = onBack)
        )

        // Großer Titel (z. B. GitHub)
        Text(
            text = entry.title,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1C1C1E),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        when (state) {
            is DetailUiState.KeyInvalidated -> {
                // Zustand 6: Biometrie neu eingerichtet -> Schlüssel ungültig
                KeyInvalidatedSection(
                    onRecreate = onRecreate,
                    onDelete = onDelete
                )
            }

            else -> {
                // Zustände 3, 4, 5: Benutzername + Passwort-Card
                CredentialsCard(
                    username = entry.username,
                    password = (state as? DetailUiState.Unlocked)?.password,
                    isPasswordVisible = isPasswordVisible,
                    onToggleVisibility = { isPasswordVisible = !isPasswordVisible }
                )

                if (state is DetailUiState.Canceled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CanceledSection(
                        title = state.title,
                        message = state.message,
                        onRetry = onRetry
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (state is DetailUiState.Unlocked) {
                    DeleteButton(onClick = onDelete)
                }
            }
        }
    }
}

@Composable
private fun CredentialsCard(
    username: String,
    password: String?,
    isPasswordVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White
    ) {
        Column {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Benutzername",
                    fontSize = 12.sp,
                    color = VaultSubtleGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = username.ifBlank { "–" },
                    fontSize = 16.sp,
                    color = Color(0xFF1C1C1E)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = Color(0xFFE5E5EA)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Passwort",
                        fontSize = 12.sp,
                        color = VaultSubtleGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val displayPassword = when {
                        password == null -> "••••••••••"
                        isPasswordVisible -> password
                        else -> "•".repeat(password.length.coerceAtLeast(8))
                    }
                    Text(
                        text = displayPassword,
                        fontSize = 16.sp,
                        fontFamily = if (password != null && isPasswordVisible) FontFamily.Monospace else FontFamily.Default,
                        color = Color(0xFF1C1C1E)
                    )
                }

                if (password != null) {
                    Text(
                        text = if (isPasswordVisible) "Verbergen" else "Anzeigen",
                        color = VaultGreen,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clickable(onClick = onToggleVisibility)
                            .padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CanceledSection(
    title: String,
    message: String,
    onRetry: () -> Unit
) {
    // Info-Card mit grauem Streifen links
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(VaultSubtleGray)
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1C1C1E)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                color = VaultSubtleGray
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedButton(
        onClick = onRetry,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, VaultGreen),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = VaultGreen
        )
    ) {
        Text(
            text = "Erneut versuchen",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun KeyInvalidatedSection(
    onRecreate: () -> Unit,
    onDelete: () -> Unit
) {
    // Hellrote Fehler-Card mit rotem Streifen links
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(VaultRedBackground)
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(VaultRed)
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Eintrag nicht mehr lesbar",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1C1C1E)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Die Biometrie wurde am Gerät neu eingerichtet. Das gespeicherte Passwort ist dadurch verloren.",
                fontSize = 14.sp,
                color = Color(0xFF3A3A3C),
                lineHeight = 20.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = onRecreate,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VaultGreen,
            contentColor = Color.White
        )
    ) {
        Text(
            text = "Eintrag neu anlegen",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    DeleteButton(onClick = onDelete)
}

@Composable
private fun DeleteButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = VaultRed
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = "Eintrag löschen",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true, name = "Entsperrt")
@Composable
private fun PreviewUnlocked() {
    PasswordDetailScreen(
        entry = PasswordListItem("1", "GitHub", "mhuber"),
        state = DetailUiState.Unlocked("k7#Rp2!vQx"),
        onBack = {}, onRetry = {}, onDelete = {}, onRecreate = {}
    )
}

@Preview(showBackground = true, name = "Abgebrochen")
@Composable
private fun PreviewCanceled() {
    PasswordDetailScreen(
        entry = PasswordListItem("1", "GitHub", "mhuber"),
        state = DetailUiState.Canceled(),
        onBack = {}, onRetry = {}, onDelete = {}, onRecreate = {}
    )
}

@Preview(showBackground = true, name = "Key ungültig")
@Composable
private fun PreviewInvalidated() {
    PasswordDetailScreen(
        entry = PasswordListItem("1", "GitHub", "mhuber"),
        state = DetailUiState.KeyInvalidated,
        onBack = {}, onRetry = {}, onDelete = {}, onRecreate = {}
    )
}