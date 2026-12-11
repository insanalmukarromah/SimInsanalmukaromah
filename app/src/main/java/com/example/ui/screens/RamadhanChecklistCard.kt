package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.RamadhanLog
import com.example.data.model.Student
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadhanFullMonthChecklistCard(
    student: Student,
    hijriYear: Long,
    ramadhanLog: RamadhanLog?,
    isTeacherMode: Boolean,
    readOnly: Boolean = false,
    onSave: (Set<Int>, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDays by remember(student.id, hijriYear, ramadhanLog) {
        mutableStateOf(ramadhanLog?.completedDaySet ?: emptySet())
    }
    var validatedByTeacher by remember(student.id, hijriYear, ramadhanLog) {
        mutableStateOf(ramadhanLog?.validatedByTeacher ?: false)
    }

    LaunchedEffect(ramadhanLog) {
        selectedDays = ramadhanLog?.completedDaySet ?: emptySet()
        validatedByTeacher = ramadhanLog?.validatedByTeacher ?: false
    }

    val totalDone = selectedDays.size
    val progress = (totalDone / 30f).coerceIn(0f, 1f)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MadrasahGold.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.NightlightRound,
                        contentDescription = "Shaum Ramadhan 1 Bulan",
                        tint = MadrasahGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Ibadah Shaum Ramadhan ($hijriYear H)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ceklis Puasa 1 Bulan Penuh (Hari 1 – 30) • ${student.fullName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (totalDone == 30) StatusSuccessContainer else MadrasahGoldContainer
                ) {
                    Text(
                        text = "$totalDone/30 Hari",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (totalDone == 30) StatusSuccess else MadrasahGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = MadrasahGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 30-day interactive calendar grid (6 columns x 5 rows)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..30).chunked(6).forEach { rowDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowDays.forEach { day ->
                            val checked = day in selectedDays
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (checked) 1.5.dp else 1.dp,
                                    color = if (checked) MadrasahGold else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (!readOnly) {
                                            Modifier.clickable {
                                                selectedDays = if (checked) selectedDays - day else selectedDays + day
                                            }
                                        } else Modifier
                                    )
                                    .testTag("ramadhan_day_$day")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$day",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (checked) PureWhite else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        if (checked) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Puasa Hari ke-$day",
                                                tint = MadrasahGoldContainer,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "Ram",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (!readOnly) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { selectedDays = (1..30).toSet() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Tandai 30 Hari")
                    }
                    OutlinedButton(
                        onClick = { selectedDays = emptySet() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Reset")
                    }
                }

                if (isTeacherMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Validasi Shaum 1 Bulan (Guru)", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = validatedByTeacher, onCheckedChange = { validatedByTeacher = it })
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSave(selectedDays, validatedByTeacher) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MadrasahGold,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_ramadhan_month_button")
                ) {
                    Text("Simpan Ceklis Shaum Ramadhan ($totalDone/30 Hari)")
                }
            } else {
                Surface(
                    color = if (ramadhanLog?.validatedByTeacher == true) StatusSuccessContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (ramadhanLog?.validatedByTeacher == true) {
                            "Divalidasi Guru • Diisi Khusus Guru Madrasah"
                        } else {
                            "Diisi Khusus Guru Madrasah (Hanya Lihat)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ramadhanLog?.validatedByTeacher == true) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
