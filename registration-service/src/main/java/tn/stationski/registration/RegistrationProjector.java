package tn.stationski.registration;

import java.util.List;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import tn.stationski.registration.RegistrationMessages.ListRegistrations;
import tn.stationski.registration.RegistrationMessages.RegistrationRow;
import tn.stationski.registration.RegistrationMessages.SkierRegistered;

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
    public List<RegistrationRow> list(ListRegistrations query) {
        return registrations.findAll(Sort.by("id")).stream()
                .map(row -> new RegistrationRow(row.getId(), row.getSkierId(), row.getCourseId(),
                        row.getSkierName(), row.getCourseName()))
                .toList();
    }
}
