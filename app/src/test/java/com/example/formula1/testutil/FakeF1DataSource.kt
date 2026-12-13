package com.example.formula1.testutil

import com.example.formula1.data.source.F1DataSource
import com.example.formula1.model.DataException
import com.example.formula1.model.DriverStanding
import com.example.formula1.model.DriverStats
import com.example.formula1.model.ErrorKind
import com.example.formula1.model.Race
import com.example.formula1.model.RaceResult
import com.example.formula1.model.TeamStanding
import com.example.formula1.model.TeamStats
import kotlinx.coroutines.delay

/**
 * Lazni "server" za testove: vraca ono sto mu test podesi, bez interneta.
 * Tri prekidaca: liste (sta server vraca), error (server prijavljuje gresku)
 * i delayMillis (glumi sporu mrezu). Brojaci pokazuju koliko puta je izvor pozvan.
 */
class FakeF1DataSource : F1DataSource {
    var raceList: List<Race> = emptyList()
    var driverList: List<DriverStanding> = emptyList()
    var teamList: List<TeamStanding> = emptyList()
    var resultList: List<RaceResult> = emptyList()

    /** Kad je postavljeno, svaki poziv baca DataException ove vrste. */
    var error: ErrorKind? = null
    var delayMillis = 0L

    var racesCalls = 0
    var driverStandingsCalls = 0
    var resultsCalls = 0

    private suspend fun respond() {
        if (delayMillis > 0) delay(delayMillis)
        error?.let { throw DataException(it) }
    }

    override suspend fun races(): List<Race> {
        racesCalls++
        respond()
        return raceList
    }

    override suspend fun driverStandings(): List<DriverStanding> {
        driverStandingsCalls++
        respond()
        return driverList
    }

    override suspend fun teamStandings(): List<TeamStanding> {
        respond()
        return teamList
    }

    override suspend fun raceResults(round: Int): List<RaceResult> {
        resultsCalls++
        respond()
        return resultList
    }

    override suspend fun driverStats(driverId: String): DriverStats {
        respond()
        return DriverStats(wins = 1, poles = 1, podiums = 1, dnf = 1, fastestLaps = 1, races = 1)
    }

    override suspend fun teamStats(teamId: String): TeamStats {
        respond()
        return TeamStats(wins = 1, poles = 1, podiums = 1, fastestLaps = 1)
    }

    override suspend fun driverTitles(driverId: String): Int {
        respond()
        return 0
    }

    override suspend fun teamTitles(teamId: String): Int {
        respond()
        return 0
    }

    override suspend fun prefetchChampions() = Unit
}
