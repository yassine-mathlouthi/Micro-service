package tn.stationski.registration;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class RegistrationMessages {
    private RegistrationMessages() {}

    public record RegisterSkier(@TargetAggregateIdentifier String id, long skierId, long courseId,
                                String skierName, String courseName) {}

    public record SkierRegistered(String id, long skierId, long courseId,
                                  String skierName, String courseName) {}

    public record ListRegistrations() {}

    public record RegistrationRow(String id, long skierId, long courseId, String skierName, String courseName) {}
}
