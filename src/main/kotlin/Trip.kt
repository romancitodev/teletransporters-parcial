package ar.edu.unsam.algo2

import java.time.LocalDateTime

private const val BASE_COST: Double = 5.0;


abstract class Trip(val date: LocalDateTime) {

    fun baseCost() = BASE_COST;

    var costConditions: MutableList<CostConditions> = mutableListOf();
    fun cost(passenger: Passenger) = costConditions.fold(baseCost()) {
        item, condition -> condition.criteria(item, passenger)
    }
    protected var passengers = mutableListOf<Passenger>()

    fun addPassenger(passenger: Passenger) {
        checkIfCanOnboard(passenger);
        passengers.add(passenger);
    }

    abstract fun checkIfCanOnboard(passenger: Passenger);

    abstract fun complete();

    abstract fun from(): Place
    abstract fun to(): Place
}

class Programmedtrip(
    val from: Place,
    val to: Place,
    val maxCapacity: Int,
    val maxDebtTolerance: Double,
    date: LocalDateTime): Trip(date) {
    override fun from() = from
    override fun to() = to

    fun isFull() = passengers.size > maxCapacity

    override fun checkIfCanOnboard(passenger: Passenger) {
        if (onTime()) {
            throw TooEarlyToOnboardException()
         }
        if (canAffordDebt(passenger)) {
            throw InsufficientMoney()
        }
        if (isFull()) {
            throw FullTripException()
        }
    }

    private fun canAffordDebt(passenger: Passenger): Boolean =
        passenger.exceedsDebt(maxDebtTolerance)

    private fun onTime(): Boolean =
        LocalDateTime.now().plusHours(2).isBefore(date)

    override fun complete() {
        passengers.forEach {
            val cost = cost(it);
            it.substract(cost);
        }
    }
}

private const val MINIMUM_MONTHS: Long = 6

class Itinerary(
    date: LocalDateTime,
): Trip(date) {
    private var trips: MutableList<Trip> = mutableListOf();

    override fun checkIfCanOnboard(passenger: Passenger) {
        if (passenger.exceedsDebt(cost(passenger))) {
            throw InsufficientMoney()
        }
        if (passenger.hasTravelerCardByAtLeast(MINIMUM_MONTHS)) {
            throw TravelCardTooYoung()
        }
    }

    override fun from() = trips.first().from()
    override fun to() = trips.last().to()

}