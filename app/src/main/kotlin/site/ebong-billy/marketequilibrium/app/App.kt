package site.`ebong-billy`.marketequilibrium.app

import site.`ebong-billy`.marketequilibrium.utils.*

fun main() {
    val baselineDemand = MarketCurve(autonomousValue = 500.0, slope = -4.0)
    val baselineSupply = MarketCurve(autonomousValue = 100.0, slope = 2.0)

    println("--- Baseline Market Status ---")
    runSimulation(baselineDemand, baselineSupply)

    // 2. Introduce an adverse Supply Shock (Autonomous supply drops from 100 to 40)
    val shockedSupply = baselineSupply.copy(autonomousValue = 40.0)

    println("\n--- Post-Supply Shock Status (Port Bottleneck) ---")
    runSimulation(baselineDemand, shockedSupply)
}

fun runSimulation(demand: MarketCurve, supply: MarketCurve): Unit {
    val engine = MarketSimulation(demand, supply)

    when (val settlement = engine.calculateEquilibrium()) {
        is Settlement.Success -> {
            val point = settlement.data
            // Format to 2 decimal places for clean reporting
            val formattedPrice = String.format("%.2f", point.price)
            val formattedQuantity = String.format("%.2f", point.quantity)

            println("Market Cleared Successfully.")
            println("Equilibrium Price (P*): $$formattedPrice XAF")
            println("Equilibrium Quantity (Q*): $formattedQuantity units")
        }
        is Settlement.NoEquilibrium -> {
            println("Simulation Failed: ${settlement.message}")
        }
    }
}