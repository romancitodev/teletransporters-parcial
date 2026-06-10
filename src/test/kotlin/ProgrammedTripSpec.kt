package ar.edu.unsam.algo2

import DistanceCalculator
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

private val FROM = Place(0f, 0f)
private val TO = Place(1f, 1f)
private fun goodPassenger(email: String = "p@mail.com") =
    Passenger(email, LocalDate.now().minusYears(30), card = TravelCard(0.0, LocalDate.now()))

class ProgrammedTripSpec : DescribeSpec({

    isolationMode = IsolationMode.InstancePerTest;

    describe("distance") {
        it("delega en el DistanceCalculator") {
            val calc = mockk<DistanceCalculator>()
            every { calc.distanceInKm(FROM, TO) } returns 12.5
            val trip = Programmedtrip(FROM, TO, 5, 1000.0, 10.0, LocalDateTime.now())
            trip.distanceCalculator = calc

            trip.distance() shouldBe (12.5 plusOrMinus 0.0001)
            verify { calc.distanceInKm(FROM, TO) }
        }
    }

    describe("isFull") {
        it("se llena al alcanzar la capacidad máxima") {
            val trip = Programmedtrip(FROM, TO, 2, 1000.0, 10.0,
                LocalDateTime.now().plusHours(3))
            trip.isFull() shouldBe false
            trip.addPassenger(goodPassenger("a@mail.com"))
            trip.isFull() shouldBe false
            trip.addPassenger(goodPassenger("b@mail.com"))
            trip.isFull() shouldBe true
        }
    }

    describe("checkIfCanOnboard") {
        it("lanza TooLateToOnboardException si faltan menos de 2 horas") {
            val trip = Programmedtrip(FROM, TO, 5, 1000.0, 10.0,
                LocalDateTime.now().plusHours(1))
            shouldThrow<TooLateToOnboardException> { trip.addPassenger(goodPassenger()) }
        }
        it("lanza InsufficientMoney si el pasajero supera la tolerancia de deuda") {
            val trip = Programmedtrip(FROM, TO, 5, 50.0, 10.0, LocalDateTime
                .now().plusHours(3))
            val pobre = Passenger("pobre@mail.com", LocalDate.now().minusYears(30), card = TravelCard(-100.0, LocalDate.now()))
            shouldThrow<InsufficientMoney> { trip.addPassenger(pobre) }
        }
        it("lanza FullTripException cuando el viaje está completo") {
            val trip = Programmedtrip(FROM, TO, 1, 1000.0, 10.0,
                LocalDateTime.now().plusHours(3))
            trip.addPassenger(goodPassenger("a@mail.com"))
            shouldThrow<FullTripException> { trip.addPassenger(goodPassenger("b@mail.com")) }
        }
        it("permite subir cuando se cumplen todas las reglas") {
            val trip = Programmedtrip(FROM, TO, 5, 1000.0, 10.0,
                LocalDateTime.now().plusHours(10))
            shouldNotThrowAny { trip.addPassenger(goodPassenger()) }
        }
    }

    describe("complete") {
        fun tripWith5Passengers() = Programmedtrip(FROM, TO, 5, 1000.0, 10.0,
            LocalDateTime.now().plusHours(3))

        it("cobra el viaje, registra el historial y devuelve el reporte mensual, sin mail si no se endeuda") {
            val mailSender = mockk<MailSender>(relaxed = true)
            val calc = mockk<DistanceCalculator>()
            every { calc.distanceInKm(any(), any()) } returns 10.0

            val trip = tripWith5Passengers()
            trip.mailSender = mailSender
            trip.distanceCalculator = calc

            val passenger = Passenger("ok@mail.com", LocalDate.now()
                .minusYears(30),
                card = TravelCard(100.0, LocalDate.now()))

            // tras
                    // cobrar 5 queda en -5
            trip.addPassenger(passenger)

            val reports = trip.complete()

            reports.size shouldBe 1
            reports.first() shouldBe "ok@mail.com in ${YearMonth.now()} teleported ${"%.2f".format(10.0)} kilometers."
            verify(exactly = 0) { mailSender.sendMail(any()) }
        }

        it("envía mail cuando el pasajero queda con deuda mayor al límite de aviso") {
            val mailSender = mockk<MailSender>(relaxed = true)
            val calc = mockk<DistanceCalculator>()
            every { calc.distanceInKm(any(), any()) } returns 10.0

            val trip = tripWith5Passengers()
            trip.mailSender = mailSender
            trip.distanceCalculator = calc

            val endeudado = Passenger("debt@mail.com", LocalDate.now().minusYears(30), card = TravelCard(8.0, LocalDate.now()))
            trip.addPassenger(endeudado)

            val mailSlot = slot<Mail>()
            trip.complete()

            verify(exactly = 1) { mailSender.sendMail(capture(mailSlot)) }
            mailSlot.captured.to shouldBe "debt@mail.com"
            mailSlot.captured.subject shouldContain "P.O.O.R"
        }
    }
})