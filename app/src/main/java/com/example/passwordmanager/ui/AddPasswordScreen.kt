package com.example.passwordmanager.ui // <-- falls du noch keinen ui-Ordner hast: .ui weglassen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddPasswordScreen(
    onCancel: () -> Unit,
    onSave: (title: String, username: String, password: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val canSave = title.isNotBlank() && password.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // "Abbrechen" oben links
        Text(
            text = "Abbrechen",
            color = VaultGreen,
            fontSize = 17.sp,
            modifier = Modifier
                .padding(top = 12.dp, bottom = 8.dp)
                .clickable(onClick = onCancel)
        )

        // Großer Titel
        Text(
            text = "Neuer Eintrag",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1C1C1E),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Gruppierte weiße Eingabe-Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color.White
        ) {
            Column {
                LabeledInputRow(
                    label = "Titel",
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "z. B. GitHub"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp),
                    thickness = 0.5.dp,
                    color = Color(0xFFE5E5EA)
                )
                LabeledInputRow(
                    label = "Benutzername",
                    value = username,
                    onValueChange = { username = it },
                    placeholder = "z. B. mhuber"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp),
                    thickness = 0.5.dp,
                    color = Color(0xFFE5E5EA)
                )
                LabeledInputRow(
                    label = "Passwort",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "••••••••••••",
                    isPassword = true
                )
            }
        }

        // Hinweistext (auf Android angepasst)
        Text(
            text = "Das Passwort wird im Android Keystore verschlüsselt und per Biometrie geschützt. Beim Speichern ist dein Fingerabdruck erforderlich.",
            color = VaultSubtleGray,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // Grüner "Speichern"-Button unten
        Button(
            onClick = { onSave(title.trim(), username.trim(), password) },
            enabled = canSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VaultGreen,
                contentColor = Color.White,
                disabledContainerColor = VaultGreen.copy(alpha = 0.4f),
                disabledContentColor = Color.White.copy(alpha = 0.7f)
            )
        ) {
            Text(
                text = "Speichern",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LabeledInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = VaultSubtleGray
        )
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = TextStyle(
                fontSize = 16.sp,
                color = Color(0xFF1C1C1E)
            ),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 16.sp,
                        color = Color(0xFFC7C7CC)
                    )
                }
                innerTextField()
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AddPasswordScreenPreview() {
    AddPasswordScreen(
        onCancel = {},
        onSave = { _, _, _ -> }
    )
}