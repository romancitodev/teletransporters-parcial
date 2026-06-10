package ar.edu.unsam.algo2

import DistanceCalculator
import java.time.LocalDateTime

const val BASE_COST: Double = 5.0;

abstract class Trip(var maxDebtToAdvice: Double, val date: LocalDateTime) {

    lateinit var distanceCalculator: DistanceCalculator;
    lateinit var mailSender: MailSender;

    fun baseCost() = BASE_COST;

    var costConditions: MutableList<CostConditions> = mutableListOf();
    fun cost(passenger: Passenger) = costConditions.fold(baseCost()) {
        item, condition -> condition.criteria(item, passenger)
    }
    protected var passengers = mutableListOf<Passenger>()

    abstract fun distance(): Double;

    fun addPassenger(passenger: Passenger) {
        checkIfCanOnboard(passenger);
        passengers.add(passenger);
    }

    protected fun canAffordDebt(passenger: Passenger, debt: Double):
            Boolean =
        passenger.exceedsDebt(debt)

    abstract fun checkIfCanOnboard(passenger: Passenger);

    fun complete(): List<String> {
        val reports = mutableListOf<String>();
        passengers.forEach { passenger ->
            val cost = cost(passenger);
            passenger.subtract(cost);

            passenger.addToHistory(this);
            if (passenger.hasBalanceBelow(maxDebtToAdvice)) {
                mailSender.sendMail(Mail(
                    COMPANY_EMAIL,
                    passenger.email,
                    "P.O.O.R System Alert",
                    "Hello,\n\n" +
                            "This is a friendly reminder from the P.O.O.R. " +
                            "System.\n\n" +
                            "Your balance is currently above the debt limit, " +
                            "but only by a small margin. To avoid future " +
                            "inconveniences, consider adding funds to your account soon.\n\n" +
                            "Remember: being warned by P.O.O.R. is better " +
                            "than becoming poor.\n\n" +
                            "Regards,\n\n" +
                            "P.O.O.R. — Proximity to Overdraft Observation and Reporter"))
            }

            reports.add(passenger.generateMonthlyReport());
        }

        return reports
    }

    abstract fun from(): Place
    abstract fun to(): Place
}

private const val COMPANY_EMAIL = "no_reply@tpcompany.com"

class Programmedtrip(
    val from: Place,
    val to: Place,
    val maxCapacity: Int,
    val maxDebtTolerance: Double,
    maxDebtToAdvice: Double,
    date: LocalDateTime): Trip(maxDebtToAdvice, date) {
    override fun from() = from
    override fun to() = to

    fun isFull() = passengers.size >= maxCapacity

    override fun distance(): Double = distanceCalculator.distanceInKm(from, to);

    override fun checkIfCanOnboard(passenger: Passenger) {
        if (!stillOnTime()) {
            throw TooLateToOnboardException()
         }
        if (!canAffordDebt(passenger, maxDebtTolerance)) {
            throw InsufficientMoney()
        }
        if (isFull()) {
            throw FullTripException()
        }
    }



    private fun stillOnTime(): Boolean =
        LocalDateTime.now().plusHours(2).isBefore(date)
}

const val MINIMUM_MONTHS: Long = 6

class Itinerary(
    maxDebtToAdvice: Double,
    date: LocalDateTime,
): Trip(maxDebtToAdvice, date) {
    private var trips: MutableList<Trip> = mutableListOf();

    fun addTrip(trip: Trip) { trips.add(trip) }

    override fun checkIfCanOnboard(passenger: Passenger) {
        if (!canAffordDebt(passenger, cost(passenger))) {
            throw InsufficientMoney()
        }
        if (!passenger.hasTravelerCardByAtLeast(MINIMUM_MONTHS)) {
            throw TravelCardTooYoung()
        }
    }

    override fun distance() = trips.sumOf { it.distance() }

    override fun from() = trips.first().from()
    override fun to() = trips.last().to()

}