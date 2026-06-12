@file:OptIn(ExperimentalUuidApi::class)

package be.swsb.coderetreat

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class EventSourcingTest {
    @Test
    fun `some test`() {
        val id = ConferenceId()
        val registeringConferenceDecider = RegisteringConferenceDecider(RegisteringConferenceDecider.State(id = id))
        registeringConferenceDecider.decide(RegisterCommand(id))
        assertThat(registeringConferenceDecider.uncommittedEvents).containsExactly(SuccessEvent(id, "yay"))
    }
}

data class Conference private constructor(
    val id: ConferenceId = ConferenceId(),
    val availableTicketsCount: Int = 0,
    val maxCapacity: Int = 100,
) {
    companion object {
        fun rehydrate(id: ConferenceId, events: List<ConferenceEvent>): Conference =
            events
                .filter { it.id == id }
                .fold(Conference()) { acc, e ->
                    when (e) {
                        is ConferenceScheduled -> Conference(e.id)
                        else -> acc
                    }
                }
    }
}

data class RegisteringConferenceDecider(private val state: State) {
    val uncommittedEvents: List<ConferenceEvent>
        field = mutableListOf<ConferenceEvent>()

    fun decide(command: RegisterCommand) { //more concrete command type, not just a command bound to "aggregate"
        if (state allows command) {
            uncommittedEvents += SuccessEvent(id = state.id, message = "yay")
        }
    }

    data class State(
        val id: ConferenceId,
        val availableTicketsCount: Int = 0,
        val maxCapacity: Int = 100,
    ) {
        infix fun allows(command: RegisterCommand): Boolean =
            availableTicketsCount + command.amountOfTickets <= maxCapacity
    }
}


data class SuccessEvent(override val id: ConferenceId, val message: String) : Event<RegisteringConferenceDecider>
data class ConferenceScheduled(override val id: ConferenceId, val date: LocalDate) : Event<RegisteringConferenceDecider>
data class RegisterCommand(override val id: ConferenceId, val amountOfTickets: Int = 1) :
    Command<RegisteringConferenceDecider>

data class CancelCommand(override val id: EntityId<Any>) : Command<Any>

sealed interface Event<AGGREGATE : Any> {
    val id: EntityId<AGGREGATE>
}

sealed interface Command<AGGREGATE : Any> {
    val id: EntityId<AGGREGATE>
}

@JvmInline
value class EntityId<@Suppress("unused") AGGREGATE : Any>(private val value: Uuid = Uuid.generateV7())

typealias ConferenceId = EntityId<RegisteringConferenceDecider>
typealias ConferenceEvent = Event<RegisteringConferenceDecider>
typealias ConferenceCommand = Command<RegisteringConferenceDecider>