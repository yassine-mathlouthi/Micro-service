package tn.stationski.skier;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// REST API : expose le CRUD des skieurs sous /api/skiers.
@RestController
@RequestMapping("/api/skiers")
class SkierController {
    private final SkierRepository skiers;

    SkierController(SkierRepository skiers) {
        this.skiers = skiers;
    }

    @GetMapping
    List<Skier> list() {
        return skiers.findAll(Sort.by("id"));
    }

    @GetMapping("/{id}")
    Skier get(@PathVariable long id) {
        return skiers.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skieur introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Skier create(@Valid @RequestBody Input input) {
        return skiers.save(new Skier(input.firstName(), input.lastName(), input.city()));
    }

    @PutMapping("/{id}")
    Skier update(@PathVariable long id, @Valid @RequestBody Input input) {
        Skier skier = get(id);
        skier.change(input.firstName(), input.lastName(), input.city());
        return skiers.save(skier);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        skiers.delete(get(id));
    }

    record Input(@NotBlank @Size(max = 80) String firstName,
                 @NotBlank @Size(max = 80) String lastName,
                 @NotBlank @Size(max = 80) String city) {}
}
