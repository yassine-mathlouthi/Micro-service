package tn.stationski.course;

import io.swagger.v3.oas.annotations.Hidden;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Profile("demo")
@RestController
@Hidden
@RequestMapping("/demo/course")
class CourseFaultController {
    @GetMapping("/{scenario}")
    Map<String, Object> simulate(@PathVariable String scenario) throws InterruptedException {
        return switch (scenario) {
            case "slow" -> {
                Thread.sleep(6000);
                yield Map.of("id", 1, "name", "Cours");
            }
            case "invalid" -> Map.of("id", -1, "name", "");
            case "unavailable" -> throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Panne simulée");
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
    }
}
