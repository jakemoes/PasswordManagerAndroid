package com.example.passwordmanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Leichtgewichtiges UI-Modell für die Liste (enthält bewusst NIE das Passwort)
data class PasswordListItem(
    val id: String,
    val title: String,
    val username: String
)

// Farben passend zum Mockup
val VaultBackground = Color(0xFFF2F2F7)
val VaultGreen = Color(0xFF5A9A1C)
val VaultSubtleGray = Color(0xFF8E8E93)

@Composable
fun PasswordListScreen(
    entries: List<PasswordListItem>,
    onAddClick: () -> Unit,
    onEntryClick: (PasswordListItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultBackground)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Obere Leiste mit "+" rechts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Neuer Eintrag",
                    tint = VaultGreen,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Großer Titel
        Text(
            text = "Passwörter",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1C1C1E),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Noch keine Einträge vorhanden.\nTippe oben rechts auf +, um einen anzulegen.",
                    color = VaultSubtleGray,
                    fontSize = 15.sp
                )
            }
        } else {
            // Gruppierte weiße Card wie im Mockup
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color.White
            ) {
                LazyColumn {
                    itemsIndexed(entries, key = { _, item -> item.id }) { index, entry ->
                        PasswordRow(
                            entry = entry,
                            onClick = { onEntryClick(entry) }
                        )
                        if (index < entries.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp),
                                thickness = 0.5.dp,
                                color = Color(0xFFE5E5EA)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordRow(
    entry: PasswordListItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = VaultSubtleGray,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1C1C1E)
            )
            Text(
                text = entry.username.ifBlank { "–" },
                fontSize = 14.sp,
                color = VaultSubtleGray
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFFC7C7CC)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PasswordListScreenPreview() {
    val demoEntries = listOf(
        PasswordListItem("1", "GitHub", "mhuber"),
        PasswordListItem("2", "Moodle FH", "maria.huber"),
        PasswordListItem("3", "WLAN Zuhause", "")
    )
    PasswordListScreen(
        entries = demoEntries,
        onAddClick = {},
        onEntryClick = {}
    )
}