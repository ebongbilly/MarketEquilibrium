package site.`ebong-billy`.marketequilibrium.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class MarketSimulationTest {

    @Test
    fun `calculateEquilibrium returns Success when normal supply and demand curves intersect`() {
        // Given: Demand curve Qd = 100 - 2P (beta is negative for demand)
        val demand = MarketCurve(autonomousValue = 100.0, slope = -2.0)
        // Given: Supply curve Qs = 10 + 3P
        val supply = MarketCurve(autonomousValue = 10.0, slope = 3.0)

        val simulation = MarketSimulation(demand, supply)

        // When: (100 - 10) / (3 + |-2|) = 90 / 5 = 18.0
        // Price = 18.0, Quantity = 100 + (-2 * 18) = 64.0
        val settlement = simulation.calculateEquilibrium()

        // Then
        assertIs<Settlement.Success>(settlement)

        val successData = (settlement as Settlement.Success).data
        assertEquals(18.0, successData.price, 0.001, "Equilibrium price should be 18.0")
        assertEquals(64.0, successData.quantity, 0.001, "Equilibrium quantity should be 64.0")
    }

    @Test
    fun `calculateEquilibrium returns NoEquilibrium when curves are parallel`() {
        // Given: Slopes are set up so denominator (delta + |beta|) equals 0.0
        // If supply slope is 0 and demand slope is 0
        val demand = MarketCurve(autonomousValue = 100.0, slope = 0.0)
        val supply = MarketCurve(autonomousValue = 50.0, slope = 0.0)

        val simulation = MarketSimulation(demand, supply)

        // When
        val settlement = simulation.calculateEquilibrium()

        // Then
        assert(settlement is Settlement.NoEquilibrium) { "Expected Settlement.NoEquilibrium" }
        val failure = settlement as Settlement.NoEquilibrium
        assertEquals("The curves are parallel, no intersection found", failure.message)
    }

    @Test
    fun `calculateEquilibrium returns NoEquilibrium when equilibrium price would be negative`() {
        // Given: Supply autonomous value is higher than demand, forcing price negative
        // Qd = 50 - 2P, Qs = 100 + 3P -> Price calculation: (50 - 100) / 5 = -10.0
        val demand = MarketCurve(autonomousValue = 50.0, slope = -2.0)
        val supply = MarketCurve(autonomousValue = 100.0, slope = 3.0)

        val simulation = MarketSimulation(demand, supply)

        // When
        val settlement = simulation.calculateEquilibrium()

        // Then
        assert(settlement is Settlement.NoEquilibrium) { "Expected Settlement.NoEquilibrium" }
        val failure = settlement as Settlement.NoEquilibrium
        assert(failure.message.contains("The equilibrium price is negative"))
    }

    @Test
    fun `MarketCurve initialization throws IllegalArgumentException for negative autonomous value`() {
        // Then: Verifies the init block constraint works properly
        val exception = assertFailsWith<IllegalArgumentException> {
            MarketCurve(autonomousValue = -10.0, slope = 2.0)
        }

        assertEquals("Autonomous value cannot be negative.", exception.message)
    }
}