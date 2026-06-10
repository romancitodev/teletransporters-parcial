package ar.edu.unsam.algo2

import java.time.LocalDate

class TravelCard(private var balance: Double = 0.0, val acquired: LocalDate) {
    fun exceedsDebt(debt: Double) = balance >= -debt

    fun isOlderThanMonths(months: Long): Boolean =
        acquired.isBefore(LocalDate.now().minusMonths(months + 1)) ||
        !acquired.isAfter(LocalDate.now().minusMonths(months))

    fun subtract(amount: Double) {
        balance -= amount
    }

    fun hasBalanceBelow(amount: Double): Boolean = balance < amount
}