package tn.stationski.registration;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Profile("demo")
@RestController
@RequestMapping("/api/demo")
class DemoController {
    private final Catalog catalog;
    private final CourseFaultClient faults;
    private final BadCourseAddressClient badAddress;
    private final ResilientLookup lookup;

    DemoController(Catalog catalog, CourseFaultClient faults, BadCourseAddressClient badAddress, ResilientLookup lookup) {
        this.catalog = catalog;
        this.faults = faults;
        this.badAddress = badAddress;
        this.lookup = lookup;
    }

    @GetMapping("/courses/{id}")
    Catalog.CourseLookup course(@PathVariable long id) {
        return catalog.course(id);
    }

    @GetMapping("/fault/{scenario}")
    Catalog.CourseLookup fault(@PathVariable String scenario) {
        return switch (scenario) {
            case "slow", "invalid", "unavailable" ->
                    lookup.get("demo-" + scenario, () -> Catalog.decode(1, faults.fault(scenario)));
            case "network" -> lookup.get("demo-network", () -> Catalog.decode(1, badAddress.get()));
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
    }
}
