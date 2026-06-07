package ar.edu.unsam.algo2

import java.time.LocalDateTime

interface CostConditions {
    fun criteria(cost: Double, passenger: Passenger): Double
}

class Discount : CostConditions {
    override fun criteria(cost: Double, passenger: Passenger) = cost * passenger.discountFactor()
}

class PeakHour: CostConditions {
    override fun criteria(cost: Double, passenger: Passenger): Double {
        val hour = LocalDateTime.now().hour;
        return if (hour in 7..11 || hour in 16..20) {
            cost + 2.0
        } else {
            cost
        }
    }
}