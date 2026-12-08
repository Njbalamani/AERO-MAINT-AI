package com.aeromaint.repository;

import com.aeromaint.domain.AircraftModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AircraftModelRepository extends JpaRepository<AircraftModel, Long> {
    List<AircraftModel> findAllByOrderByManufacturerAscModelNameAsc();
    Optional<AircraftModel> findByManufacturerAndModelNameAndVariant(String manufacturer, String modelName, String variant);
}
