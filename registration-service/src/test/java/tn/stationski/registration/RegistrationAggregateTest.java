package tn.stationski.registration;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;
import tn.stationski.registration.RegistrationMessages.RegisterSkier;
import tn.stationski.registration.RegistrationMessages.SkierRegistered;

class RegistrationAggregateTest {
    private final RegisterSkier command = new RegisterSkier("1-2", 1, 2, "Ines Ali", "Ski débutant");
    private final SkierRegistered event = new SkierRegistered("1-2", 1, 2, "Ines Ali", "Ski débutant");

    @Test
    void createsRegistration() {
        new AggregateTestFixture<>(RegistrationAggregate.class).givenNoPriorActivity().when(command)
                .expectSuccessfulHandlerExecution().expectEvents(event);
    }

    @Test
    void replayingSameCommandDoesNotDuplicateRegistration() {
        new AggregateTestFixture<>(RegistrationAggregate.class).given(event).when(command)
                .expectSuccessfulHandlerExecution().expectNoEvents();
    }
}
