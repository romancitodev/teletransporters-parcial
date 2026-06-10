package ar.edu.unsam.algo2

import DistanceAdapter
import ExternalDistanceService
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class ParcialSpec : DescribeSpec({

    isolationMode = IsolationMode.InstancePerTest;

    describe("Viaje programado de punta a punta") {
        it("cobra, no avisa por mail y reporta los km reales del servicio externo") {
            val external = mockk<ExternalDistanceService>()
            every { external.calculate(any(), any(), any(), any(), 18) } returns Pair(10, 0) // 10 millas -> 16.09344 km
            val mailSender = mockk<MailSender>(relaxed = true)

            val trip = Programmedtrip(Place(0f, 0f), Place(3f, 4f), 5, 1000.0
            , 10.0, LocalDateTime.now().plusHours(3))
            trip.distanceCalculator = DistanceAdapter(external)
            trip.mailSender = mailSender
            trip.costConditions = mutableListOf(Discount())

            val passenger = Passenger("ana@mail.com", LocalDate.now()
                .minusYears(30), card = TravelCard(100.0, LocalDate.now()))
            trip.addPassenger(passenger)

            val reports = trip.complete()

            // adulto -> factor 1.0 -> costo 5.0; saldo 0 - 5 = -5 (no supera aviso de 10)
            reports.single() shouldBe "ana@mail.com in ${YearMonth.now()} teleported ${"%.2f".format(16.09344)} kilometers."
            verify(exactly = 0) { mailSender.sendMail(any()) }
        }

        it("avisa por mail cuando el pasajero entra en deuda") {
            val external = mockk<ExternalDistanceService>()
            every { external.calculate(any(), any(), any(), any(), 18) } returns Pair(10, 0)
            val mailSender = mockk<MailSender>(relaxed = true)

            val trip = Programmedtrip(Place(0f, 0f), Place(3f, 4f), 5, 1000.0, 10.0, LocalDateTime.now().plusHours(3))
            trip.distanceCalculator = DistanceAdapter(external)
            trip.mailSender = mailSender

            val passenger = Passenger("luis@mail.com", LocalDate.now().minusYears(30), card = TravelCard(8.0, LocalDate.now()))
            trip.addPassenger(passenger)
            trip.complete()

            verify(exactly = 1) { mailSender.sendMail(any()) }
        }
    }

    describe("Itinerario de punta a punta") {
        it("suma las distancias reales de cada tramo calculadas con el Adapter") {
            val external = mockk<ExternalDistanceService>()
            every { external.calculate(0f, 0f, 3f, 4f, 18) } returns Pair(5, 0) // 8.04672 km
            every { external.calculate(3f, 4f, 6f, 8f, 18) } returns Pair(5, 0) // 8.04672 km
            val calculator = DistanceAdapter(external)

            val tramo1 = Programmedtrip(Place(0f, 0f), Place(3f, 4f), 5, 1000.0, 10.0, LocalDateTime.now())
                .apply { distanceCalculator = calculator }
            val tramo2 = Programmedtrip(Place(3f, 4f), Place(6f, 8f), 5, 1000.0, 10.0, LocalDateTime.now())
                .apply { distanceCalculator = calculator }

            val itinerary = Itinerary(10.0, LocalDateTime.now()).apply { addTrip(tramo1); addTrip(tramo2) }

            itinerary.distance() shouldBe (16.09344 plusOrMinus 0.0001)
        }
    }
})