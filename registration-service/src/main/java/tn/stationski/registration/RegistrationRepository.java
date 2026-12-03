package tn.stationski.registration;

import org.springframework.data.jpa.repository.JpaRepository;

interface RegistrationRepository extends JpaRepository<RegistrationView, String> {}
