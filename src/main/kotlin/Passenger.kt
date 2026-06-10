package ar.edu.unsam.algo2

import java.time.LocalDate
import java.time.Period
import java.time.YearMonth

class Passenger(
    val email: String,
    val birthDate: LocalDate,
    val history: MutableList<Trip> = mutableListOf(),
    var card: TravelCard = TravelCard(0.0, LocalDate.now()),
) {
    private fun age(): Int =
        Period.between(birthDate, LocalDate.now()).years

    fun addToHistory(trip: Trip) {
        history.add(trip)
    }

    fun subtract(amount: Double) = card.subtract(amount)

    fun discountFactor(): Double =
        when (age()) {
            in 0..18 -> 0.7
            in 65..Int.MAX_VALUE -> 0.5
            else -> 1.0
        }

    fun hasTravelerCardByAtLeast(months: Long) = card.isOlderThanMonths(months)
    fun exceedsDebt(debt: Double) = card.exceedsDebt(debt)
    fun generateMonthlyReport(): String {
        val currentMonth = YearMonth.now()
        val totalKm = history
            .filter { YearMonth.from(it.date) == currentMonth }
            .sumOf { it.distance() }
        return "$email in $currentMonth teleported ${"%.2f".format(totalKm)} " +
                "kilometers."
    }

    fun hasBalanceBelow(maxDebtToAdvice: Double): Boolean = card
        .hasBalanceBelow(maxDebtToAdvice)
}
