package ar.edu.unsam.algo2

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class PassengerSpec : DescribeSpec({

    isolationMode = IsolationMode.InstancePerTest;

    describe("discountFactor") {
        it("0.7 para un menor de edad") {
            Passenger("a@mail.com", LocalDate.now().minusYears(15)).discountFactor() shouldBe 0.7
        }
        it("0.5 para un mayor de 65") {
            Passenger("a@mail.com", LocalDate.now().minusYears(70)).discountFactor() shouldBe 0.5
        }
        it("1.0 para un adulto") {
            Passenger("a@mail.com", LocalDate.now().minusYears(30)).discountFactor() shouldBe 1.0
        }
    }

    describe("delegación a la tarjeta") {
        it("exceedsDebt delega en la TravelCard") {
            val passenger = Passenger("a@mail.com", LocalDate.now().minusYears(30), card = TravelCard(-90.0, LocalDate.now()))
            passenger.exceedsDebt(100.0) shouldBe true
            passenger.exceedsDebt(50.0) shouldBe false
        }
        it("hasTravelerCardByAtLeast delega en la TravelCard") {
            val vieja = Passenger("a@mail.com", LocalDate.now().minusYears(30), card = TravelCard(0.0, LocalDate.now().minusMonths(7)))
            val nueva = Passenger("a@mail.com", LocalDate.now().minusYears(30), card = TravelCard(0.0, LocalDate.now()))
            vieja.hasTravelerCardByAtLeast(6) shouldBe true
            nueva.hasTravelerCardByAtLeast(6) shouldBe false
        }
    }

    describe("generateMonthlyReport") {
        it("suma los km de los viajes del mes actual e ignora los de otros meses") {
            val passenger = Passenger("pedro@mail.com", LocalDate.now().minusYears(30))

            val viaje1 = mockk<Trip>()
            every { viaje1.date } returns LocalDateTime.now()
            every { viaje1.distance() } returns 12.0

            val viaje2 = mockk<Trip>()
            every { viaje2.date } returns LocalDateTime.now()
            every { viaje2.distance() } returns 8.5

            val viajeViejo = mockk<Trip>()
            every { viajeViejo.date } returns LocalDateTime.now().minusMonths(2)

            passenger.addToHistory(viaje1)
            passenger.addToHistory(viaje2)
            passenger.addToHistory(viajeViejo)

            // 12.0 + 8.5 = 20.5; el viejo no se suma
            val expected = "pedro@mail.com in ${YearMonth.now()} teleported ${"%.2f".format(20.5)} kilometers."
            passenger.generateMonthlyReport() shouldBe expected
        }

        it("reporta 0 km si no hubo viajes este mes") {
            val passenger = Passenger("pedro@mail.com", LocalDate.now().minusYears(30))
            val expected = "pedro@mail.com in ${YearMonth.now()} teleported ${"%.2f".format(0.0)} kilometers."
            passenger.generateMonthlyReport() shouldBe expected
        }
    }
})