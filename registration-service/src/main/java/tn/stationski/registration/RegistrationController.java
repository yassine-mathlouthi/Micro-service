package tn.stationski.registration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.stationski.registration.RegistrationMessages.ListRegistrations;
import tn.stationski.registration.RegistrationMessages.RegistrationList;
import tn.stationski.registration.RegistrationMessages.RegisterSkier;
import tn.stationski.registration.RegistrationMessages.RegistrationRow;

// REST API / CQRS : POST envoie une commande, GET interroge la projection.
@RestController
@RequestMapping("/api/registrations")
class RegistrationController {
    private static final Logger log = LoggerFactory.getLogger(RegistrationController.class);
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
        // PANNE : si un appel REST échoue, on n'envoie pas la commande à Axon.
        var skier = catalog.skier(input.skierId());
        var course = catalog.course(input.courseId());
        String id = input.skierId() + "-" + input.courseId();
        var command = new RegisterSkier(id, input.skierId(), input.courseId(),
                skier.firstName() + " " + skier.lastName(), course.name());
        try {
            commands.send(command).orTimeout(5, TimeUnit.SECONDS).join();
            return Map.of("id", id);
        } catch (java.util.concurrent.CompletionException ex) {
            log.warn("Registration command was not confirmed", ex);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Commande non confirmée. Réessayez avec les mêmes identifiants.", ex);
        }
    }

    @GetMapping
    List<RegistrationRow> list() {
        try {
            return queries.query(new ListRegistrations(), RegistrationList.class)
                    .orTimeout(5, TimeUnit.SECONDS).join().rows();
        } catch (java.util.concurrent.CompletionException ex) {
            log.warn("Registration query failed", ex);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Projection indisponible", ex);
        }
    }

    record Input(@Positive long skierId, @Positive long courseId) {}
}
