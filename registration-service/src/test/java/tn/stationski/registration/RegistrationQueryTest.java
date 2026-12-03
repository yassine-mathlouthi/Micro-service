package tn.stationski.registration;

import java.util.List;
import org.axonframework.serialization.json.JacksonSerializer;
import org.junit.jupiter.api.Test;
import tn.stationski.registration.RegistrationMessages.RegistrationList;
import tn.stationski.registration.RegistrationMessages.RegistrationRow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RegistrationQueryTest {
    @Test
    void preservesRowTypeWhenAxonSerializesQueryResponse() {
        var serializer = JacksonSerializer.defaultSerializer();
        var result = new RegistrationList(List.of(new RegistrationRow("1-2", 1, 2, "Inès", "Initiation")));
        RegistrationList decoded = serializer.deserialize(serializer.serialize(result, byte[].class));
        assertEquals(result, decoded);
    }
}
