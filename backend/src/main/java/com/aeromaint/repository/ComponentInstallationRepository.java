package com.aeromaint.repository;

import com.aeromaint.domain.ComponentInstallation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComponentInstallationRepository extends JpaRepository<ComponentInstallation, Long> {
    List<ComponentInstallation> findByComponentIdOrderByInstalledAtDesc(Long componentId);
    List<ComponentInstallation> findByAircraftIdOrderByInstalledAtDesc(Long aircraftId);
    Optional<ComponentInstallation> findFirstByComponentIdAndRemovedAtIsNullOrderByInstalledAtDesc(Long componentId);
}
