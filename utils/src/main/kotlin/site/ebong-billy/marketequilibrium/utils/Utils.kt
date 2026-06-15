package site.`ebong-billy`.marketequilibrium.utils

data class MarketCurve(
    val autonomousValue: Double,
    val slope: Double
) {
    init{
        require(autonomousValue >= 0) {"Autonomous value cannot be negative."}
    }
}

data class EquilibriumPoint(
    val price: Double,
    val quantity: Double
)

class MarketSimulation(
    val demand: MarketCurve,
    val supply: MarketCurve
) {
    fun calculateEquilibrium(): Settlement {
        val alpha = demand.autonomousValue
        val beta = demand.slope
        val gamma = supply.autonomousValue
        val delta = supply.slope

        val denominator = delta + kotlin.math.abs(beta)

        if(denominator == 0.0) {
            return Settlement.NoEquilibrium("The curves are parallel, no intersection found")
        }

        val equilibriumPrice = (alpha - gamma) / denominator

        if(equilibriumPrice < 0) {
            return Settlement.NoEquilibrium("The equilibrium price is negative (${equilibriumPrice}). Market cannot clear")
        }

        val equilibriumQuantity = alpha + (beta * equilibriumPrice)

        return Settlement.Success(EquilibriumPoint(equilibriumPrice, equilibriumQuantity))
    }
}

sealed class Settlement {
    data class Success(val data: EquilibriumPoint) : Settlement()
    data class NoEquilibrium(val message: String) : Settlement()
}