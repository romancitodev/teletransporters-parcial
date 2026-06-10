import ar.edu.unsam.algo2.Place
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class DistanceSpec : DescribeSpec({

    isolationMode = IsolationMode.InstancePerTest;

    describe("DistanceAdapter (Adapter del servicio externo)") {
        it("traduce la respuesta en millas (parte entera + decimal) a km") {
            val external = mockk<ExternalDistanceService>()
            val from = Place(0f, 0f)
            val to = Place(3f, 4f)
            every { external.calculate(0f, 0f, 3f, 4f, 18) } returns Pair(5, 30)

            val adapter = DistanceAdapter(external)

            adapter.distanceInKm(from, to) shouldBe (8.5295232 plusOrMinus 0.0001)
            verify { external.calculate(0f, 0f, 3f, 4f, 18) }   // precisión fija = 18
        }
    }
})