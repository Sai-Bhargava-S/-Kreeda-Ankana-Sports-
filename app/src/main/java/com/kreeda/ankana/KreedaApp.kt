package com.kreeda.ankana

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val tabs = listOf("Calendar", "Book Slot", "Challenge", "Score Wall")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KreedaAnkanaApp(viewModel: KreedaViewModel) {
    val selectedTab = rememberSaveable { mutableStateOf(0) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(text = "Kreeda Ankana", fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                windowInsets = androidx.compose.material3.WindowInsets(0.dp)
            )

            TabRow(selectedTabIndex = selectedTab.value) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = selectedTab.value == index,
                        onClick = { selectedTab.value = index }
                    )
                }
            }

            when (selectedTab.value) {
                0 -> GroundCalendarScreen(viewModel.bookingSlots)
                1 -> BookSlotScreen(onBook = { team, sport, date, time ->
                    viewModel.bookSlot(team, sport, date, time)
                })
                2 -> ChallengeBoardScreen(viewModel)
                3 -> ScoreWallScreen(viewModel)
                else -> GroundCalendarScreen(viewModel.bookingSlots)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroundCalendarScreen(bookings: List<BookingSlot>) {
    val timeBuckets = listOf("2:00 PM - 4:00 PM", "4:00 PM - 6:00 PM", "6:00 PM - 8:00 PM", "8:00 PM - 10:00 PM")
    val today = bookings.map { it.date }.firstOrNull().orEmpty()
    val descriptions = timeBuckets.map { bucket ->
        val booking = bookings.firstOrNull { it.timeSlot == bucket }
        slotDisplay(bucket, booking)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Ground Calendar", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Bookings for today: $today", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(descriptions) { description ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = description.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(text = description.team, style = MaterialTheme.typography.bodyMedium)
                        Text(text = description.sport, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

data class ChallengeSlotDisplay(val title: String, val team: String, val sport: String)

private fun slotDisplay(time: String, booking: BookingSlot?): ChallengeSlotDisplay {
    return if (booking == null) {
        ChallengeSlotDisplay(title = time, team = "Open slot", sport = "Book now")
    } else {
        ChallengeSlotDisplay(title = time, team = booking.teamName, sport = booking.sport)
    }
}

@Composable
fun BookSlotScreen(onBook: (String, String, String, String) -> Boolean) {
    val team = rememberSaveable { mutableStateOf("") }
    val sport = rememberSaveable { mutableStateOf("") }
    val date = rememberSaveable { mutableStateOf("") }
    val timeSlot = rememberSaveable { mutableStateOf("") }
    val message = rememberSaveable { mutableStateOf("" ) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Book a Slot", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        InputField(label = "Team Name", value = team.value, onValueChange = { team.value = it })
        InputField(label = "Sport (Volleyball / Cricket)", value = sport.value, onValueChange = { sport.value = it })
        InputField(label = "Date (YYYY-MM-DD)", value = date.value, onValueChange = { date.value = it })
        InputField(label = "Time Slot", value = timeSlot.value, onValueChange = { timeSlot.value = it })

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            if (team.value.isBlank() || sport.value.isBlank() || date.value.isBlank() || timeSlot.value.isBlank()) {
                message.value = "Complete all fields to reserve the ground."
            } else if (onBook(team.value, sport.value, date.value, timeSlot.value)) {
                message.value = "Booked successfully!"
                team.value = ""
                sport.value = ""
                date.value = ""
                timeSlot.value = ""
            } else {
                message.value = "Conflict detected: choose another time slot."
            }
        }) {
            Text(text = "Reserve Slot")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message.value, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ChallengeBoardScreen(viewModel: KreedaViewModel) {
    val title = rememberSaveable { mutableStateOf("") }
    val sport = rememberSaveable { mutableStateOf("") }
    val description = rememberSaveable { mutableStateOf("") }
    val postedBy = rememberSaveable { mutableStateOf("") }
    val message = rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Challenge Board", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        InputField(label = "Your Team", value = postedBy.value, onValueChange = { postedBy.value = it })
        InputField(label = "Challenge Title", value = title.value, onValueChange = { title.value = it })
        InputField(label = "Sport", value = sport.value, onValueChange = { sport.value = it })
        InputField(label = "Description", value = description.value, onValueChange = { description.value = it })

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            if (postedBy.value.isBlank() || title.value.isBlank() || sport.value.isBlank() || description.value.isBlank()) {
                message.value = "Please fill in all challenge fields."
            } else {
                viewModel.postChallenge(title.value, sport.value, description.value, postedBy.value)
                message.value = "Challenge posted successfully!"
                title.value = ""
                sport.value = ""
                description.value = ""
            }
        }) {
            Text(text = "Post Challenge")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message.value, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(viewModel.challenges) { challenge ->
                ChallengeCard(challenge, onReply = { response ->
                    if (response.isNotBlank()) {
                        viewModel.replyToChallenge(challenge.id, response)
                    }
                })
            }
        }
    }
}

@Composable
fun ScoreWallScreen(viewModel: KreedaViewModel) {
    val sport = rememberSaveable { mutableStateOf("") }
    val teamA = rememberSaveable { mutableStateOf("") }
    val teamB = rememberSaveable { mutableStateOf("") }
    val scoreline = rememberSaveable { mutableStateOf("") }
    val date = rememberSaveable { mutableStateOf("") }
    val message = rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Score Wall", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        InputField(label = "Sport", value = sport.value, onValueChange = { sport.value = it })
        InputField(label = "Team A", value = teamA.value, onValueChange = { teamA.value = it })
        InputField(label = "Team B", value = teamB.value, onValueChange = { teamB.value = it })
        InputField(label = "Scoreline", value = scoreline.value, onValueChange = { scoreline.value = it })
        InputField(label = "Date", value = date.value, onValueChange = { date.value = it })

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {
            if (sport.value.isBlank() || teamA.value.isBlank() || teamB.value.isBlank() || scoreline.value.isBlank() || date.value.isBlank()) {
                message.value = "Complete all fields to post the score."
            } else {
                viewModel.addMatchResult(sport.value, teamA.value, teamB.value, scoreline.value, date.value)
                message.value = "Score added to wall."
                sport.value = ""
                teamA.value = ""
                teamB.value = ""
                scoreline.value = ""
                date.value = ""
            }
        }) {
            Text(text = "Add Result")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message.value, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(viewModel.results) { result ->
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "${result.sport} | ${result.date}", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "${result.teamA} vs ${result.teamB}")
                        Text(text = "Score: ${result.scoreline}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun InputField(label: String, value: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
fun ChallengeCard(challenge: Challenge, onReply: (String) -> Unit) {
    val replyText = rememberSaveable { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = challenge.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Sport: ${challenge.sport}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "By: ${challenge.postedBy} • ${challenge.postedAt}", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = challenge.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Replies", fontWeight = FontWeight.SemiBold)
            challenge.replies.ifEmpty {
                Text(text = "No replies yet", style = MaterialTheme.typography.bodySmall)
            }
            challenge.replies.forEach { reply ->
                Text(text = "• $reply", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = replyText.value,
                onValueChange = { replyText.value = it },
                label = { Text("Reply to challenge") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                if (replyText.value.isNotBlank()) {
                    onReply(replyText.value)
                    replyText.value = ""
                }
            }) {
                Text(text = "Send Reply")
            }
        }
    }
}
