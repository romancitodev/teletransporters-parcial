package ar.edu.unsam.algo2

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.time.LocalDate
import java.time.LocalDateTime

private fun <T> withMockedNow(dateTime: LocalDateTime, block: () -> T): T {
    mockkStatic(LocalDateTime::class)
    every { LocalDateTime.now() } returns dateTime
    try {
        return block()
    } finally {
        unmockkStatic(LocalDateTime::class)
    }
}

private val FROM = Place(0f, 0f)
private val TO = Place(1f, 1f)
private fun minor() = Passenger("kid@mail.com", LocalDate.now().minusYears(15), card = TravelCard(0.0, LocalDate.now()))
private fun newTrip() = Programmedtrip(FROM, TO, 5, 1000.0, 10.0, LocalDateTime.of(2026, 1, 1, 9, 0))

class CostConditionsSpec : DescribeSpec({

    isolationMode = IsolationMode.InstancePerTest;

    describe("Discount") {
        it("multiplica el costo por el factor de descuento del pasajero") {
            val passenger = mockk<Passenger>()
            every { passenger.discountFactor() } returns 0.7
            Discount().criteria(5.0, passenger) shouldBe (3.5 plusOrMinus 0.0001)
        }
    }

    describe("PeakHour") {
        it("suma 2 mangos en hora pico (8:00)") {
            val result = withMockedNow(LocalDateTime.of(2026, 1, 1, 8, 0)) {
                PeakHour().criteria(5.0, mockk())
            }
            result shouldBe (7.0 plusOrMinus 0.0001)
        }
        it("no modifica el costo fuera de hora pico (13:00)") {
            val result = withMockedNow(LocalDateTime.of(2026, 1, 1, 13, 0)) {
                PeakHour().criteria(5.0, mockk())
            }
            result shouldBe (5.0 plusOrMinus 0.0001)
        }
    }

    describe("cost: las condiciones se aplican en el orden de la lista") {
        it("descuento y luego recargo: (5 * 0.7) + 2 = 5.5") {
            val result = withMockedNow(LocalDateTime.of(2026, 1, 1, 8, 0)) {
                newTrip().apply { costConditions = mutableListOf(Discount(), PeakHour()) }.cost(minor())
            }
            result shouldBe (5.5 plusOrMinus 0.0001)
        }
        it("recargo y luego descuento: (5 + 2) * 0.7 = 4.9") {
            val result = withMockedNow(LocalDateTime.of(2026, 1, 1, 8, 0)) {
                newTrip().apply { costConditions = mutableListOf(PeakHour(), Discount()) }.cost(minor())
            }
            result shouldBe (4.9 plusOrMinus 0.0001)
        }
    }
})