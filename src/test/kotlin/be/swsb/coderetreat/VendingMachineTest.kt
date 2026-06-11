package be.swsb.coderetreat

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatExceptionOfType
import org.assertj.core.api.AssertionsForClassTypes.assertThatCode
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class VendingMachineTest {
    @Test
    fun `when there are no coins inserted the display displays INSERT COINS`() {
        val vendingMachine = VendingMachine()
        assertThat(vendingMachine.getDisplay()).isEqualTo("INSERT COINS")
    }

    @Test
    fun `when a valid coin is inserted the display displays COIN INSERTED DORK`() {
        val vendingMachine = VendingMachine().acceptCoin(Coin.Valid("1"))
        assertThat(vendingMachine.getDisplay()).isEqualTo("COIN INSERTED DORK")
    }

    @Test
    fun `when a invalid coin is inserted the display shows INVALID COIN`() {
        val vendingMachine = VendingMachine().acceptCoin(Coin.Invalid)
        assertThat(vendingMachine.getDisplay()).isEqualTo("INVALID COIN")
    }



    @Nested
    inner class CoinTest {

        @ParameterizedTest
        @ValueSource(strings = ["0.05", "0.10", "0.20", "0.50", "1", "2"])
        fun `a is valid`(value: String) {
            assertThatCode { Coin.Valid(value) }.doesNotThrowAnyException()
        }

        @ParameterizedTest
        @ValueSource(strings = ["0.01", "0.5", "parking token"])
        fun `a coin of 0,01 is not valid`(value: String) {
            assertThatExceptionOfType(IllegalArgumentException::class.java).isThrownBy {
                Coin.Valid(value)
            }
        }

    }
}

val VALID_COINS = listOf("0.05", "0.10", "0.20", "0.50", "1", "2")

sealed interface Coin {
    data class Valid(val amount: String) : Coin {
        init {
            require (amount in VALID_COINS)
        }
    }

    data object Invalid : Coin
}


class VendingMachine(val coins: List<Coin> = emptyList()) {

    fun getDisplay(): String {
        if (Coin.Invalid in coins) {
            return "INVALID COIN"
        }
        if (this.coins.isNotEmpty()) {
            return "COIN INSERTED DORK"
        }
        return "INSERT COINS"
    }

    fun acceptCoin(coin: Coin): VendingMachine {
        return VendingMachine(coins + coin)
    }

}
