package tn.stationski.registration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.stationski.registration.RegistrationMessages.ListRegistrations;
import tn.stationski.registration.RegistrationMessages.RegisterSkier;

@RestController
@RequestMapping("/api/registrations")
class RegistrationController {
    private final Catalog catalog;
    private final CommandGateway commands;
    private final QueryGateway queries;

    RegistrationController(Catalog catalog, CommandGateway commands, QueryGateway queries) {
        this.catalog = catalog;
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    Map<String, String> register(@Valid @RequestBody Input input) {
        var skier = catalog.skier(input.skierId());
        var course = catalog.course(input.courseId());
        String id = input.skierId() + "-" + input.courseId();
        var command = new RegisterSkier(id, input.skierId(), input.courseId(),
                skier.firstName() + " " + skier.lastName(), course.name());
        try {
            commands.send(command).orTimeout(5, TimeUnit.SECONDS).join();
            return Map.of("id", id);
        } catch (java.util.concurrent.CompletionException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Commande non confirmée. Réessayez avec les mêmes identifiants.", ex);
        }
    }

    @GetMapping
    List<RegistrationView> list() {
        try {
            return queries.query(new ListRegistrations(), ResponseTypes.multipleInstancesOf(RegistrationView.class))
                    .orTimeout(5, TimeUnit.SECONDS).join();
        } catch (java.util.concurrent.CompletionException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Projection indisponible", ex);
        }
    }

    record Input(@Positive long skierId, @Positive long courseId) {}
}
