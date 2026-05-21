package com.kreeda.ankana

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class KreedaViewModel(
    private val database: KreedaDatabase,
    private val challengeRepository: FirebaseChallengeRepository
) {
    val bookingSlots: SnapshotStateList<BookingSlot> = mutableStateListOf()
    val challenges: SnapshotStateList<Challenge> = mutableStateListOf()
    val results: SnapshotStateList<MatchResult> = mutableStateListOf()
    val teams: SnapshotStateList<TeamProfile> = mutableStateListOf()

    fun loadInitialData() {
        bookingSlots.clear()
        bookingSlots.addAll(database.bookingDao().getAllSlots())

        results.clear()
        results.addAll(database.matchDao().getAllResults())

        teams.clear()
        teams.addAll(database.teamDao().getAllTeams())

        if (teams.isEmpty()) {
            listOf(
                TeamProfile(name = "Village Eagles", members = "10 players", village = "Sahidpur"),
                TeamProfile(name = "River Riders", members = "8 players", village = "Lakshmipur"),
                TeamProfile(name = "Hill Strikers", members = "12 players", village = "Rampur")
            ).forEach { database.teamDao().insertTeam(it) }
            teams.addAll(database.teamDao().getAllTeams())
        }

        if (results.isEmpty()) {
            val sampleResults = listOf(
                MatchResult(sport = "Volleyball", teamA = "Village Eagles", teamB = "River Riders", scoreline = "2 - 1", date = "2026-05-18"),
                MatchResult(sport = "Cricket", teamA = "Hill Strikers", teamB = "Village Eagles", scoreline = "125/4 vs 121/7", date = "2026-05-12")
            )
            sampleResults.forEach { database.matchDao().insertMatchResult(it) }
            results.clear()
            results.addAll(database.matchDao().getAllResults())
        }

        if (bookingSlots.isEmpty()) {
            val defaultBookings = listOf(
                BookingSlot(teamName = "Village Eagles", sport = "Volleyball", date = todayDate(), timeSlot = "4:00 PM - 6:00 PM"),
                BookingSlot(teamName = "River Riders", sport = "Cricket", date = todayDate(), timeSlot = "6:00 PM - 8:00 PM")
            )
            defaultBookings.forEach { database.bookingDao().insertBooking(it) }
            bookingSlots.clear()
            bookingSlots.addAll(database.bookingDao().getAllSlots())
        }

        challengeRepository.fetchChallenges { loaded ->
            challenges.clear()
            if (loaded.isNotEmpty()) {
                challenges.addAll(loaded)
            } else {
                challenges.addAll(
                    listOf(
                        Challenge(
                            id = UUID.randomUUID().toString(),
                            title = "Volleyball match this Sunday",
                            sport = "Volleyball",
                            description = "Our team is ready for a friendly match at 5 PM.",
                            postedBy = "River Riders",
                            postedAt = todayDate()
                        )
                    )
                )
            }
        }
    }

    fun bookSlot(teamName: String, sport: String, date: String, timeSlot: String): Boolean {
        val existing = database.bookingDao().findConflict(date, timeSlot)
        if (existing != null) {
            return false
        }

        val booking = BookingSlot(teamName = teamName, sport = sport, date = date, timeSlot = timeSlot)
        database.bookingDao().insertBooking(booking)
        bookingSlots.add(booking)
        return true
    }

    fun postChallenge(title: String, sport: String, description: String, postedBy: String) {
        val challenge = Challenge(
            id = UUID.randomUUID().toString(),
            title = title,
            sport = sport,
            description = description,
            postedBy = postedBy,
            postedAt = todayDate()
        )
        challenges.add(challenge)
        challengeRepository.postChallenge(challenge)
    }

    fun replyToChallenge(challengeId: String, replyText: String) {
        val index = challenges.indexOfFirst { it.id == challengeId }
        if (index < 0) return
        val existing = challenges[index]
        val updated = existing.copy(replies = existing.replies + replyText)
        challenges[index] = updated
        challengeRepository.replyToChallenge(challengeId, replyText) { returned ->
            if (returned != null) {
                challenges[index] = returned
            }
        }
    }

    fun addMatchResult(sport: String, teamA: String, teamB: String, scoreline: String, date: String) {
        val result = MatchResult(sport = sport, teamA = teamA, teamB = teamB, scoreline = scoreline, date = date)
        database.matchDao().insertMatchResult(result)
        results.add(0, result)
    }

    private fun todayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}
