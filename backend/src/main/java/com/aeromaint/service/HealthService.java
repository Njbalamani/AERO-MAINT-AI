package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.AlertSeverity;
import com.aeromaint.domain.Enums.HealthSource;
import com.aeromaint.dto.FleetDtos.AircraftHealthDto;
import com.aeromaint.dto.FleetDtos.HealthReadingDto;
import com.aeromaint.dto.FleetDtos.HealthReadingRequest;
import com.aeromaint.dto.FleetDtos.HealthStatDto;
import com.aeromaint.repository.AircraftComponentRepository;
import com.aeromaint.repository.AircraftHealthReadingRepository;
import com.aeromaint.repository.AircraftRepository;
import com.aeromaint.repository.OrganizationRepository;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;

@Service
public class HealthService {
    public static final String DATA_DISCLAIMER =
            "Sensor readings may include SIMULATED or IMPORTED development data. " +
            "They are not certified airworthiness data and must be verified against approved maintenance documentation.";

    private final AircraftHealthReadingRepository readingRepository;
    private final AircraftRepository aircraftRepository;
    private final AircraftComponentRepository componentRepository;
    private final OrganizationRepository organizationRepository;
    private final AlertService alertService;
    private final AuditService auditService;
    private final RealtimeService realtimeService;

    public HealthService(AircraftHealthReadingRepository readingRepository, AircraftRepository aircraftRepository,
                         AircraftComponentRepository componentRepository, OrganizationRepository organizationRepository,
                         AlertService alertService, AuditService auditService, RealtimeService realtimeService) {
        this.readingRepository = readingRepository;
        this.aircraftRepository = aircraftRepository;
        this.componentRepository = componentRepository;
        this.organizationRepository = organizationRepository;
        this.alertService = alertService;
        this.auditService = auditService;
        this.realtimeService = realtimeService;
    }

    @Transactional(readOnly = true)
    public List<HealthReadingDto> listForAircraft(Long aircraftId, Integer limit) {
        Aircraft aircraft = loadAircraft(aircraftId);
        List<AircraftHealthReading> readings = readingRepository.findTop200ByAircraftIdOrderByRecordedAtDesc(aircraft.getId());
        int max = limit == null ? 100 : Math.min(Math.max(limit, 1), 200);
        return readings.stream().limit(max).map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public List<HealthReadingDto> recent() {
        return readingRepository.findTop50ByAircraftOrganizationIdOrderByRecordedAtDesc(SecurityUtils.orgId())
                .stream().map(this::map).toList();
    }

    @Transactional
    public HealthReadingDto add(HealthReadingRequest request) {
        Aircraft aircraft = loadAircraft(request.aircraftId());
        AircraftComponent component = null;
        if (request.componentId() != null) {
            component = componentRepository.findByIdAndOrganizationId(request.componentId(), SecurityUtils.orgId())
                    .orElseThrow(() -> new NoSuchElementException("Component not found"));
        }
        AircraftHealthReading reading = new AircraftHealthReading();
        reading.setAircraft(aircraft);
        reading.setComponent(component);
        reading.setRecordedAt(request.recordedAt() == null ? LocalDateTime.now() : request.recordedAt());
        reading.setEngineTempC(request.engineTempC());
        reading.setVibrationMmS(request.vibrationMmS());
        reading.setPressurePsi(request.pressurePsi());
        reading.setFuelFlowKgH(request.fuelFlowKgH());
        reading.setN1Percent(request.n1Percent());
        reading.setN2Percent(request.n2Percent());
        reading.setOilPressurePsi(request.oilPressurePsi());
        reading.setSource(request.source() == null ? HealthSource.SIMULATED : HealthSource.valueOf(request.source()));

        boolean anomaly = request.anomaly() != null ? request.anomaly() : detectAnomaly(request);
        reading.setAnomaly(anomaly);
        reading.setAnomalyNote(request.anomalyNote() != null ? request.anomalyNote() : defaultAnomalyNote(request, anomaly));
        readingRepository.save(reading);

        if (anomaly) {
            Organization org = organizationRepository.findById(SecurityUtils.orgId())
                    .orElseThrow(() -> new NoSuchElementException("Organization not found"));
            alertService.create(org, aircraft, component, null, "HEALTH_ANOMALY", AlertSeverity.WARNING,
                    "Health anomaly detected on " + aircraft.getRegistration() + ": " + reading.getAnomalyNote());
        }
        realtimeService.health(java.util.Map.of(
                "event", "HEALTH_READING",
                "aircraftId", aircraft.getId(),
                "registration", aircraft.getRegistration(),
                "vibration", reading.getVibrationMmS() == null ? 0 : reading.getVibrationMmS(),
                "engineTemp", reading.getEngineTempC() == null ? 0 : reading.getEngineTempC(),
                "anomaly", anomaly
        ));
        auditService.record("HEALTH_READING_ADD", "AircraftHealthReading", reading.getId(),
                "Reading recorded for " + aircraft.getRegistration() + " (source=" + reading.getSource() + ")");
        return map(reading);
    }

    private boolean detectAnomaly(HealthReadingRequest r) {
        return (r.vibrationMmS() != null && r.vibrationMmS() > 6.0)
                || (r.engineTempC() != null && r.engineTempC() > 950.0)
                || (r.oilPressurePsi() != null && r.oilPressurePsi() < 25.0);
    }

    private String defaultAnomalyNote(HealthReadingRequest r, boolean anomaly) {
        if (!anomaly) return null;
        List<String> causes = new ArrayList<>();
        if (r.vibrationMmS() != null && r.vibrationMmS() > 6.0) causes.add("high vibration");
        if (r.engineTempC() != null && r.engineTempC() > 950.0) causes.add("high engine temperature");
        if (r.oilPressurePsi() != null && r.oilPressurePsi() < 25.0) causes.add("low oil pressure");
        return "Threshold exceeded: " + String.join(", ", causes);
    }

    @Transactional(readOnly = true)
    public AircraftHealthDto summary(Long aircraftId) {
        Aircraft aircraft = loadAircraft(aircraftId);
        List<AircraftHealthReading> readings = readingRepository.findTop200ByAircraftIdOrderByRecordedAtDesc(aircraft.getId());
        List<HealthReadingDto> series = readings.stream().limit(100).map(this::map).toList();
        List<HealthStatDto> stats = List.of(
                stat("engineTempC", "Engine Temperature", "°C", readings, AircraftHealthReading::getEngineTempC),
                stat("vibrationMmS", "Vibration", "mm/s", readings, AircraftHealthReading::getVibrationMmS),
                stat("pressurePsi", "Pressure", "psi", readings, AircraftHealthReading::getPressurePsi),
                stat("fuelFlowKgH", "Fuel Flow", "kg/h", readings, AircraftHealthReading::getFuelFlowKgH),
                stat("n1Percent", "N1", "%", readings, AircraftHealthReading::getN1Percent),
                stat("n2Percent", "N2", "%", readings, AircraftHealthReading::getN2Percent),
                stat("oilPressurePsi", "Oil Pressure", "psi", readings, AircraftHealthReading::getOilPressurePsi)
        );
        List<AircraftComponent> components = componentRepository.findByAircraftId(aircraft.getId());
        java.util.OptionalDouble avgHealth = components.stream().map(AircraftComponent::getHealthScore)
                .filter(java.util.Objects::nonNull).mapToDouble(Double::doubleValue).average();
        long anomalies = readings.stream().filter(AircraftHealthReading::isAnomaly).count();
        return new AircraftHealthDto(aircraft.getId(), aircraft.getRegistration(), aircraft.getStatus().name(),
                aircraft.getModel().getManufacturer() + " " + aircraft.getModel().getModelName(),
                aircraft.getFlightHours(), aircraft.getFlightCycles(), series, stats, anomalies,
                avgHealth.isPresent() ? avgHealth.getAsDouble() : null, DATA_DISCLAIMER);
    }

    private HealthStatDto stat(String metric, String label, String unit, List<AircraftHealthReading> readings,
                               Function<AircraftHealthReading, Double> extractor) {
        List<Double> values = readings.stream().map(extractor).filter(java.util.Objects::nonNull).toList();
        if (values.isEmpty()) return new HealthStatDto(metric, 0, 0, 0, 0, unit);
        double latest = values.get(0);
        double avg = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        return new HealthStatDto(metric, round(latest), round(avg), round(min), round(max), unit);
    }

    private double round(double v) { return Math.round(v * 100) / 100.0; }

    private Aircraft loadAircraft(Long aircraftId) {
        return aircraftRepository.findByIdAndOrganizationId(aircraftId, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
    }

    public HealthReadingDto map(AircraftHealthReading r) {
        return new HealthReadingDto(r.getId(), r.getAircraft().getId(), r.getAircraft().getRegistration(),
                r.getComponent() == null ? null : r.getComponent().getId(), r.getRecordedAt(),
                r.getEngineTempC(), r.getVibrationMmS(), r.getPressurePsi(), r.getFuelFlowKgH(),
                r.getN1Percent(), r.getN2Percent(), r.getOilPressurePsi(), r.getSource().name(),
                r.isAnomaly(), r.getAnomalyNote());
    }
}
