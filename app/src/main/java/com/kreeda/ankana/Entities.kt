package com.kreeda.ankana

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "team_profiles")
data class TeamProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val members: String,
    val village: String
)

@Entity(tableName = "match_results")
data class MatchResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sport: String,
    val teamA: String,
    val teamB: String,
    val scoreline: String,
    val date: String
)

@Entity(tableName = "booking_slots")
data class BookingSlot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teamName: String,
    val sport: String,
    val date: String,
    val timeSlot: String
)

data class Challenge(
    val id: String,
    val title: String,
    val sport: String,
    val description: String,
    val postedBy: String,
    val postedAt: String,
    val replies: List<String> = emptyList()
)
