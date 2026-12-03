package tn.stationski.registration;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "skier-service")
interface SkierClient {
    @GetMapping("/api/skiers/{id}")
    Skier get(@PathVariable("id") long id);

    record Skier(long id, String firstName, String lastName) {}
}
