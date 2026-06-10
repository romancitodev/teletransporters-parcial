package ar.edu.unsam.algo2

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class TravelCardSpec : DescribeSpec({

    isolationMode = IsolationMode.InstancePerTest;
    
    describe("exceedsDebt") {
        it("true cuando el saldo está dentro de la tolerancia") {
            TravelCard(-90.0, LocalDate.now()).exceedsDebt(100.0) shouldBe true
        }
        it("false cuando el saldo supera la tolerancia") {
            TravelCard(-120.0, LocalDate.now()).exceedsDebt(100.0) shouldBe false
        }
    }

    describe("isOlderThanMonths") {
        it("true si la tarjeta tiene al menos esa cantidad de meses") {
            TravelCard(0.0, LocalDate.now().minusMonths(7)).isOlderThanMonths(6) shouldBe true
        }
        it("false si la tarjeta es más nueva") {
            TravelCard(0.0, LocalDate.now().minusMonths(2)).isOlderThanMonths(6) shouldBe false
        }
    }

    describe("subtract") {
        it("descuenta del saldo") {
            val card = TravelCard(0.0, LocalDate.now())
            card.subtract(5.0)
            card.exceedsDebt(5.0) shouldBe true   // saldo -5 >= -5
            card.exceedsDebt(4.0) shouldBe false  // -5 >= -4 es false
        }
    }
})