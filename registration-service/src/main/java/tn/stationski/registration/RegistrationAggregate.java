package tn.stationski.registration;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import tn.stationski.registration.RegistrationMessages.RegisterSkier;
import tn.stationski.registration.RegistrationMessages.SkierRegistered;

// AGRÉGAT / AGGREGATE : la même paire skieur-cours ne produit qu'un événement d'inscription.
@Aggregate
public class RegistrationAggregate {
    @AggregateIdentifier
    private String id;

    protected RegistrationAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public String register(RegisterSkier command) {
        if (id == null) {
            AggregateLifecycle.apply(new SkierRegistered(command.id(), command.skierId(), command.courseId(),
                    command.skierName(), command.courseName()));
        }
        return id;
    }

    @EventSourcingHandler
    void on(SkierRegistered event) {
        id = event.id();
    }
}
