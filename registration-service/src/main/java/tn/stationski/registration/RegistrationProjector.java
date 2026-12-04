package tn.stationski.registration;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import tn.stationski.registration.RegistrationMessages.ListRegistrations;
import tn.stationski.registration.RegistrationMessages.RegistrationList;
import tn.stationski.registration.RegistrationMessages.RegistrationRow;
import tn.stationski.registration.RegistrationMessages.SkierRegistered;

// CQRS / PROJECTION : l'événement alimente MySQL ; @QueryHandler lit cette vue.
@Component
@ProcessingGroup("registrations")
class RegistrationProjector {
    private final RegistrationRepository registrations;

    RegistrationProjector(RegistrationRepository registrations) {
        this.registrations = registrations;
    }

    @EventHandler
    public void on(SkierRegistered event) {
        registrations.save(new RegistrationView(event));
    }

    @QueryHandler
    public RegistrationList list(ListRegistrations query) {
        var rows = registrations.findAll(Sort.by("id")).stream()
                .map(row -> new RegistrationRow(row.getId(), row.getSkierId(), row.getCourseId(),
                        row.getSkierName(), row.getCourseName()))
                .toList();
        return new RegistrationList(rows);
    }
}
