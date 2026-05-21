package com.kreeda.ankana

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BookingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBooking(booking: BookingSlot)

    @Query("SELECT * FROM booking_slots ORDER BY date, timeSlot")
    fun getAllSlots(): List<BookingSlot>

    @Query("SELECT * FROM booking_slots WHERE date = :date AND timeSlot = :slot LIMIT 1")
    fun findConflict(date: String, slot: String): BookingSlot?
}

@Dao
interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMatchResult(result: MatchResult)

    @Query("SELECT * FROM match_results ORDER BY date DESC")
    fun getAllResults(): List<MatchResult>
}

@Dao
interface TeamDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTeam(teamProfile: TeamProfile)

    @Query("SELECT * FROM team_profiles ORDER BY name")
    fun getAllTeams(): List<TeamProfile>
}

@Database(
    entities = [BookingSlot::class, MatchResult::class, TeamProfile::class],
    version = 1,
    exportSchema = false
)
abstract class KreedaDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao
    abstract fun matchDao(): MatchDao
    abstract fun teamDao(): TeamDao
}
