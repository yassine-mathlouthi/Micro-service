package tn.stationski.registration;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Profile("demo")
@FeignClient(name = "course-service", contextId = "courseFaultClient")
interface CourseFaultClient {
    @GetMapping("/demo/course/{scenario}")
    ResponseEntity<CourseClient.Course> fault(@PathVariable("scenario") String scenario);
}

@Profile("demo")
@FeignClient(name = "bad-course-address", url = "http://127.0.0.1:1")
interface BadCourseAddressClient {
    @GetMapping("/api/courses/1")
    ResponseEntity<CourseClient.Course> get();
}
