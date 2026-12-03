package tn.stationski.skier;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Skier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private String city;

    protected Skier() {}

    Skier(String firstName, String lastName, String city) {
        change(firstName, lastName, city);
    }

    void change(String firstName, String lastName, String city) {
        this.firstName = firstName.strip();
        this.lastName = lastName.strip();
        this.city = city.strip();
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getCity() { return city; }
}
