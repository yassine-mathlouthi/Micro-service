package tn.stationski.registration;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service")
interface CourseClient {
    @GetMapping("/api/courses/{id}")
    ResponseEntity<Course> get(@PathVariable("id") long id);

    record Course(long id, String name) {}
}
