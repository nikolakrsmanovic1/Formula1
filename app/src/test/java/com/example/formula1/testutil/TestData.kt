package com.example.formula1.testutil

import com.example.formula1.model.DriverStanding
import com.example.formula1.model.Race
import com.example.formula1.model.RaceResult

/** Kratke funkcije za pravljenje podataka u testovima. */
object TestData {
    const val DAY_MILLIS = 24L * 60 * 60 * 1000

    /** Trka koja pocinje za offsetMillis od sada (negativno = vec odvozena). */
    fun race(round: Int, offsetMillis: Long, name: String = "Trka $round") = Race(
        round = round,
        name = name,
        circuitName = "Staza $round",
        locality = "Mesto $round",
        country = "Drzava",
        startMillis = System.currentTimeMillis() + offsetMillis,
        sessions = emptyList()
    )

    fun driver(position: Int, id: String, first: String, last: String, teamId: String = "tim_a") = DriverStanding(
        position = position,
        driverId = id,
        firstName = first,
        lastName = last,
        number = position,
        teamId = teamId,
        teamName = "Tim $teamId",
        points = (100 - position).toString(),
        wins = 0
    )

    fun result(
        position: Int,
        driverId: String,
        positionText: String = position.toString(),
        time: String = "",
        status: String = "Finished",
        points: String = "0"
    ) = RaceResult(
        position = position,
        positionText = positionText,
        driverId = driverId,
        driverName = driverId.uppercase(),
        teamName = "Tim",
        grid = position,
        points = points,
        time = time,
        status = status
    )
}
