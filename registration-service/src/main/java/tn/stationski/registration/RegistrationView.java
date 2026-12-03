package tn.stationski.registration;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import tn.stationski.registration.RegistrationMessages.SkierRegistered;

@Entity
public class RegistrationView {
    @Id
    private String id;
    private long skierId;
    private long courseId;
    private String skierName;
    private String courseName;

    protected RegistrationView() {}

    RegistrationView(SkierRegistered event) {
        id = event.id();
        skierId = event.skierId();
        courseId = event.courseId();
        skierName = event.skierName();
        courseName = event.courseName();
    }

    public String getId() { return id; }
    public long getSkierId() { return skierId; }
    public long getCourseId() { return courseId; }
    public String getSkierName() { return skierName; }
    public String getCourseName() { return courseName; }
}
