package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DeviceCategory
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.local.TournamentStatus
import com.example.ui.KhawajaUiState
import com.example.ui.KhawajaViewModel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBusy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelContainer
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletTournament
import com.example.ui.theme.tabular

@Composable
fun TournamentsScreen(
    uiState: KhawajaUiState,
    viewModel: KhawajaViewModel,
    modifier: Modifier = Modifier,
) {
    var selectedTournamentId by remember { mutableStateOf<Long?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var matchToScore by remember { mutableStateOf<TournamentMatchEntity?>(null) }

    val activeTournament = remember(selectedTournamentId, uiState.tournaments) {
        uiState.tournaments.find { it.id == selectedTournamentId } ?: uiState.tournaments.firstOrNull()
    }

    Scaffold(
        containerColor = BgObsidian,
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = VioletTournament,
                contentColor = Color(0xFF150E29),
                modifier = Modifier
                    .padding(bottom = 78.dp)
                    .testTag("create_tournament_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "بطولة جديدة")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("البطولات والقرعة", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        text = "قرعة عشوائية تلقائية مع نظام خروج المغلوب وتحديد البطل تلقائياً",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            if (uiState.tournaments.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "لا توجد بطولات حالياً",
                        description = "اضغط + لإنشاء بطولة بلياردو أو بلايستيشن أو فيشة وإجراء القرعة العشوائية.",
                    )
                }
            } else {
                // Tournament selector pills
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.tournaments.forEach { t ->
                            FilterChip(
                                selected = activeTournament?.id == t.id,
                                onClick = { selectedTournamentId = t.id },
                                label = { Text(t.name) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.EmojiEvents,
                                        null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (t.status == TournamentStatus.COMPLETED) AmberWarn else VioletTournament,
                                    )
                                },
                            )
                        }
                    }
                }

                activeTournament?.let { tournament ->
                    item {
                        TournamentHeaderCard(
                            tournament = tournament,
                            onDelete = {
                                viewModel.deleteTournament(tournament.id)
                                selectedTournamentId = null
                            },
                        )
                    }

                    val matches = uiState.tournamentMatches.filter { it.tournamentId == tournament.id }
                    val maxRound = matches.maxOfOrNull { it.round } ?: 0
                    val rounds = matches.groupBy { it.round }.toSortedMap()

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rounds.forEach { (roundIndex, roundMatches) ->
                                val roundTitle = when {
                                    roundIndex == maxRound -> "النهائي 🏆"
                                    roundIndex == maxRound - 1 -> "نصف النهائي"
                                    roundIndex == maxRound - 2 -> "ربع النهائي"
                                    else -> "الدور ${roundIndex + 1}"
                                }
                                Column(
                                    modifier = Modifier.width(230.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        color = VioletContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = roundTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = VioletTournament,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        )
                                    }
                                    roundMatches.sortedBy { it.matchIndex }.forEach { match ->
                                        BracketMatchCard(
                                            match = match,
                                            onClick = {
                                                if (match.player1 != null && match.player2 != null) {
                                                    matchToScore = match
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(150.dp)) }
        }
    }

    if (showCreateDialog) {
        CreateTournamentDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, type, participants ->
                viewModel.createTournament(name, type, participants) { ok ->
                    if (ok) showCreateDialog = false
                }
            },
        )
    }

    matchToScore?.let { match ->
        ScoreMatchDialog(
            match = match,
            onDismiss = { matchToScore = null },
            onSave = { s1, s2, winner ->
                viewModel.recordMatchResult(match.tournamentId, match.id, s1, s2, winner)
                matchToScore = null
            },
        )
    }
}

@Composable
private fun TournamentHeaderCard(
    tournament: TournamentEntity,
    onDelete: () -> Unit,
) {
    Surface(
        color = SurfaceSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (tournament.status == TournamentStatus.COMPLETED) AmberWarn.copy(alpha = 0.6f) else BorderSubtle,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tournament.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text(
                    text = "${DeviceCategory.labelAr(tournament.gameType)} • ${tournament.dateKey} • جدول ${tournament.bracketSize}",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = TextSecondary,
                )
                if (!tournament.winnerName.isNullOrBlank()) {
                    StatusPill(
                        label = "البطل: ${tournament.winnerName} 🏆",
                        accentColor = AmberWarn,
                        containerColor = AmberContainer,
                        showPulseDot = false,
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, "حذف البطولة", tint = CrimsonBusy)
            }
        }
    }
}

@Composable
private fun BracketMatchCard(
    match: TournamentMatchEntity,
    onClick: () -> Unit,
) {
    val canScore = match.player1 != null && match.player2 != null
    Surface(
        color = SurfaceSlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            when {
                match.winner != null -> EmeraldReady.copy(alpha = 0.45f)
                canScore -> SteelBlue.copy(alpha = 0.45f)
                else -> BorderSubtle
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = canScore, onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MatchPlayerRow(
                name = match.player1 ?: "بانتظار...",
                score = match.score1,
                isWinner = match.winner != null && match.winner == match.player1,
            )
            MatchPlayerRow(
                name = match.player2 ?: if (match.winner != null) "تأهل مباشر" else "بانتظار...",
                score = match.score2,
                isWinner = match.winner != null && match.winner == match.player2,
            )
            if (canScore && match.winner == null) {
                Text(
                    text = "اضغط لتسجيل النتيجة",
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelBlue,
                )
            }
        }
    }
}

@Composable
private fun MatchPlayerRow(
    name: String,
    score: Int?,
    isWinner: Boolean,
) {
    Surface(
        color = if (isWinner) EmeraldContainer else BgObsidian,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isWinner) EmeraldReady else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = score?.toString() ?: "-",
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = if (isWinner) EmeraldReady else TextMuted,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateTournamentDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, gameType: String, participants: List<String>) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var gameType by remember { mutableStateOf(DeviceCategory.BILLIARDS) }
    var participantsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("إنشاء بطولة وقرعة عشوائية") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم البطولة") },
                    placeholder = { Text("مثال: بطولة الخواجة الرمضانية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("نوع اللعبة", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DeviceCategory.all.forEach { cat ->
                        FilterChip(
                            selected = gameType == cat,
                            onClick = { gameType = cat },
                            label = { Text(DeviceCategory.labelAr(cat)) },
                        )
                    }
                }
                OutlinedTextField(
                    value = participantsText,
                    onValueChange = { participantsText = it },
                    label = { Text("أسماء المشاركين (اسم في كل سطر)") },
                    placeholder = { Text("محمد\nأحمد\nخالد\nطارق") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
                val count = participantsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct().size
                Text(
                    text = "عدد المشاركين: $count لاعب",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = if (count >= 2) EmeraldReady else AmberWarn,
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        confirmButton = {
            val list = participantsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            Button(
                onClick = { onCreate(name, gameType, list) },
                enabled = list.size >= 2,
            ) {
                Icon(Icons.Rounded.Casino, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("إجراء القرعة")
            }
        },
    )
}

@Composable
private fun ScoreMatchDialog(
    match: TournamentMatchEntity,
    onDismiss: () -> Unit,
    onSave: (score1: Int, score2: Int, forcedWinner: String?) -> Unit,
) {
    var s1Text by remember { mutableStateOf(match.score1?.toString() ?: "0") }
    var s2Text by remember { mutableStateOf(match.score2?.toString() ?: "0") }
    var manualWinner by remember { mutableStateOf<String?>(null) }

    val p1 = match.player1 ?: ""
    val p2 = match.player2 ?: ""
    val s1 = s1Text.toIntOrNull() ?: 0
    val s2 = s2Text.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("تسجيل نتيجة المباراة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(p1, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = s1Text,
                        onValueChange = { s1Text = it.filter(Char::isDigit) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(84.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(p2, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = s2Text,
                        onValueChange = { s2Text = it.filter(Char::isDigit) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(84.dp),
                    )
                }
                if (s1 == s2) {
                    Text("في حال التعادل اختر الفائز للتأهل:", style = MaterialTheme.typography.labelSmall, color = AmberWarn)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = manualWinner == p1, onClick = { manualWinner = p1 }, label = { Text(p1) })
                        FilterChip(selected = manualWinner == p2, onClick = { manualWinner = p2 }, label = { Text(p2) })
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        confirmButton = {
            Button(
                onClick = { onSave(s1, s2, if (s1 == s2) manualWinner else null) },
                enabled = s1 != s2 || manualWinner != null,
                colors = ButtonDefaults.buttonColors(containerColor = SteelContainer, contentColor = SteelBlue),
            ) {
                Text("اعتماد الفائز")
            }
        },
    )
}
