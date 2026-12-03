package tn.stationski.course;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int level;

    protected Course() {}

    Course(String name, int level) {
        change(name, level);
    }

    void change(String name, int level) {
        this.name = name.strip();
        this.level = level;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getLevel() { return level; }
}
