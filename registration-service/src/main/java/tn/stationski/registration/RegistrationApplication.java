package tn.stationski.registration;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@EnableFeignClients
@SpringBootApplication
public class RegistrationApplication {
    public static void main(String[] args) {
        SpringApplication.run(RegistrationApplication.class, args);
    }

    @Bean
    ConfigurerModule retryFailedProjections() {
        return configurer -> configurer.eventProcessing(processing ->
                processing.registerListenerInvocationErrorHandler("registrations",
                        configuration -> PropagatingErrorHandler.instance()));
    }
}
