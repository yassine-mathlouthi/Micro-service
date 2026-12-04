package tn.stationski.course;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// REST API : expose le CRUD des cours sous /api/courses.
@RestController
@RequestMapping("/api/courses")
class CourseController {
    private final CourseRepository courses;
    private final String instance;

    CourseController(CourseRepository courses, @Value("${HOSTNAME:}:${server.port}") String instance) {
        this.courses = courses;
        this.instance = instance;
    }

    @GetMapping
    List<Course> list() {
        return courses.findAll(Sort.by("id"));
    }

    @GetMapping("/{id}")
    ResponseEntity<Course> get(@PathVariable long id) {
        // LOAD BALANCER : cet en-tête permet au test de distinguer les deux instances.
        return ResponseEntity.ok().header("X-Instance", instance).body(find(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Course create(@Valid @RequestBody Input input) {
        return courses.save(new Course(input.name(), input.level()));
    }

    @PutMapping("/{id}")
    Course update(@PathVariable long id, @Valid @RequestBody Input input) {
        Course course = find(id);
        course.change(input.name(), input.level());
        return courses.save(course);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        courses.delete(find(id));
    }

    private Course find(long id) {
        return courses.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable"));
    }

    record Input(@NotBlank @Size(max = 100) String name, @Min(1) @Max(3) int level) {}
}
