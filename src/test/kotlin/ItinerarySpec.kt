package ar.edu.unsam.algo2

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import java.time.LocalDateTime

class ItinerarySpec : DescribeSpec({

    isolationMode = IsolationMode.InstancePerTest;

    val now = LocalDateTime.now()

    describe("distance (Composite)") {
        it("suma la distancia de cada tramo") {
            val t1 = mockk<Trip>(); every { t1.distance() } returns 3.0
            val t2 = mockk<Trip>(); every { t2.distance() } returns 4.0
            val itinerary = Itinerary(10.0, now).apply { addTrip(t1); addTrip(t2) }

            itinerary.distance() shouldBe (7.0 plusOrMinus 0.0001)
        }

        it("soporta itinerarios anidados") {
            val leaf1 = mockk<Trip>(); every { leaf1.distance() } returns 2.0
            val leaf2 = mockk<Trip>(); every { leaf2.distance() } returns 3.0
            val inner = Itinerary(10.0, now).apply { addTrip(leaf1); addTrip(leaf2) } // 5.0

            val leaf3 = mockk<Trip>(); every { leaf3.distance() } returns 4.0
            val outer = Itinerary(10.0, now).apply { addTrip(inner); addTrip(leaf3) } // 5 + 4 = 9.0

            outer.distance() shouldBe (9.0 plusOrMinus 0.0001)
        }
    }

    describe("from / to") {
        it("from es el origen del primer tramo y to el destino del último") {
            val origen = Place(0f, 0f)
            val destino = Place(9f, 9f)
            val t1 = mockk<Trip>(); every { t1.from() } returns origen
            val t2 = mockk<Trip>(); every { t2.to() } returns destino
            val itinerary = Itinerary(10.0, now).apply { addTrip(t1); addTrip(t2) }

            itinerary.from() shouldBe origen
            itinerary.to() shouldBe destino
        }
    }

    describe("checkIfCanOnboard") {
        fun pasajero(saldo: Double, mesesTarjeta: Long) =
            Passenger("p@mail.com", LocalDate.now().minusYears(30), card = TravelCard(saldo, LocalDate.now().minusMonths(mesesTarjeta)))

        it("lanza InsufficientMoney si no tiene saldo suficiente") {
            val itinerary = Itinerary(10.0, now)
            shouldThrow<InsufficientMoney> { itinerary.addPassenger(pasajero(saldo = -10.0, mesesTarjeta = 12)) }
        }
        it("lanza TravelCardTooYoung si la tarjeta tiene menos de 6 meses") {
            val itinerary = Itinerary(10.0, now)
            shouldThrow<TravelCardTooYoung> { itinerary.addPassenger(pasajero(saldo = 0.0, mesesTarjeta = 1)) }
        }
        it("permite subir con saldo y tarjeta suficientemente vieja") {
            val itinerary = Itinerary(10.0, now)
            shouldNotThrowAny { itinerary.addPassenger(pasajero(saldo = 0.0, mesesTarjeta = 7)) }
        }
    }
})