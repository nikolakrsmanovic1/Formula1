package com.example.formula1.testutil

import com.example.formula1.model.Race

/** Kratke funkcije za pravljenje podataka u testovima. */
object TestData {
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
}
