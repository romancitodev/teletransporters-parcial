package ar.edu.unsam.algo2

import java.time.LocalDate
import java.time.Period

class Passenger(
    var card: TravelCard = TravelCard(0.0, LocalDate.now()),
    val birthDate: LocalDate,
) {
    private fun age(): Int =
        Period.between(birthDate, LocalDate.now()).years

    fun substract(amount: Double) = card.substract(amount)

    fun discountFactor(): Double =
        when (age()) {
            in 0..18 -> 0.7
            in 65..Int.MAX_VALUE -> 0.3
            else -> 1.0
        }

    fun hasTravelerCardByAtLeast(months: Long) = card.isOlderThanMonths(months)
    fun exceedsDebt(debt: Double) = card.exceedsDebt(debt)
}
