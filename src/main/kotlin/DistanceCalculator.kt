import ar.edu.unsam.algo2.Place

interface ExternalDistanceService {
    fun calculate(x1: Float, y1: Float, x2: Float, y2: Float, precision: Int): Pair<Int, Int>
}

interface DistanceCalculator {
    fun distanceInKm(from: Place, to: Place): Double
}

class DistanceAdapter(
    private val external: ExternalDistanceService
) : DistanceCalculator {

    override fun distanceInKm(from: Place, to: Place): Double {
        val (whole, decimal) = external.calculate(from.x, from.y, to.x, to.y, 18)
        val miles = whole + decimal / 100.0
        return miles.toKilometers()
    }
}

private const val MILE_UNIT = 1.609344

fun Double.toKilometers() = this * MILE_UNIT