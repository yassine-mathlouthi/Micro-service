package tn.stationski.registration;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
class Catalog {
    private final CourseClient courses;
    private final SkierClient skiers;
    private final ResilientLookup lookup;

    Catalog(CourseClient courses, SkierClient skiers, ResilientLookup lookup) {
        this.courses = courses;
        this.skiers = skiers;
        this.lookup = lookup;
    }

    SkierClient.Skier skier(long id) {
        return lookup.get("skier-service", () -> {
            var skier = skiers.get(id);
            if (skier == null || skier.id() != id || blank(skier.firstName()) || blank(skier.lastName())) {
                throw new IllegalStateException("Réponse skieur invalide");
            }
            return skier;
        });
    }

    CourseLookup course(long id) {
        return lookup.get("course-service", () -> decode(id, courses.get(id)));
    }

    static CourseLookup decode(long id, ResponseEntity<CourseClient.Course> response) {
        var course = response.getBody();
        if (course == null || course.id() != id || blank(course.name())) {
            throw new IllegalStateException("Réponse cours invalide");
        }
        return new CourseLookup(course.name(), response.getHeaders().getFirst("X-Instance"));
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    record CourseLookup(String name, String instance) {}
}
