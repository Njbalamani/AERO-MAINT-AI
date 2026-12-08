package com.aeromaint.config;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.*;
import com.aeromaint.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Seeds clearly-labelled DEVELOPMENT data (synthetic). It is idempotent: if the demo
 * organization already exists, seeding is skipped. Disable with app.seed.enabled=false.
 */
@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String DEMO_CODE = "AERODEMO";

    private final OrganizationRepository organizations;
    private final UserRepository users;
    private final AircraftModelRepository models;
    private final AircraftRepository aircraftRepo;
    private final AircraftComponentRepository components;
    private final ComponentInstallationRepository installations;
    private final FlightRecordRepository flights;
    private final AircraftHealthReadingRepository healthReadings;
    private final MaintenanceScheduleRepository schedules;
    private final MaintenanceTaskRepository maintenanceTasks;
    private final TechnicianRepository technicians;
    private final WorkOrderRepository workOrders;
    private final WorkOrderTaskRepository workOrderTasks;
    private final InspectionRepository inspections;
    private final SupplierRepository suppliers;
    private final SparePartRepository parts;
    private final InventoryTransactionRepository inventoryTx;
    private final PurchaseRequestRepository purchaseRequests;
    private final PredictiveMaintenanceModelRepository mlModels;
    private final MaintenancePredictionRepository predictions;
    private final AlertRepository alerts;
    private final AuditLogRepository auditLogs;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;

    public DataSeeder(OrganizationRepository organizations, UserRepository users, AircraftModelRepository models,
                      AircraftRepository aircraftRepo, AircraftComponentRepository components,
                      ComponentInstallationRepository installations, FlightRecordRepository flights,
                      AircraftHealthReadingRepository healthReadings, MaintenanceScheduleRepository schedules,
                      MaintenanceTaskRepository maintenanceTasks, TechnicianRepository technicians,
                      WorkOrderRepository workOrders, WorkOrderTaskRepository workOrderTasks,
                      InspectionRepository inspections, SupplierRepository suppliers, SparePartRepository parts,
                      InventoryTransactionRepository inventoryTx, PurchaseRequestRepository purchaseRequests,
                      PredictiveMaintenanceModelRepository mlModels, MaintenancePredictionRepository predictions,
                      AlertRepository alerts, AuditLogRepository auditLogs, PasswordEncoder passwordEncoder,
                      @Value("${app.seed.enabled:true}") boolean enabled) {
        this.organizations = organizations;
        this.users = users;
        this.models = models;
        this.aircraftRepo = aircraftRepo;
        this.components = components;
        this.installations = installations;
        this.flights = flights;
        this.healthReadings = healthReadings;
        this.schedules = schedules;
        this.maintenanceTasks = maintenanceTasks;
        this.technicians = technicians;
        this.workOrders = workOrders;
        this.workOrderTasks = workOrderTasks;
        this.inspections = inspections;
        this.suppliers = suppliers;
        this.parts = parts;
        this.inventoryTx = inventoryTx;
        this.purchaseRequests = purchaseRequests;
        this.mlModels = mlModels;
        this.predictions = predictions;
        this.alerts = alerts;
        this.auditLogs = auditLogs;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            log.info("Development data seeding disabled");
            return;
        }
        if (organizations.findByCode(DEMO_CODE).isPresent()) {
            log.info("Demo organization already present; skipping seed");
            return;
        }
        log.info("Seeding AeroMaint AI development data (synthetic/simulated)");
        Random rnd = new Random(20260101L);
        LocalDate today = LocalDate.now();

        Organization org = new Organization();
        org.setName("Atlas Demo Airlines");
        org.setCode(DEMO_CODE);
        org.setCountry("United States");
        org.setActive(true);
        organizations.save(org);

        User admin = user(org, "admin", "Admin@12345", "Avery Stone", "admin@atlas-demo.example", Role.ADMIN);
        User manager = user(org, "manager", "Manager@12345", "Morgan Reyes", "manager@atlas-demo.example", Role.MAINTENANCE_MANAGER);
        User tech = user(org, "technician", "Technician@12345", "Taylor Brooks", "tech@atlas-demo.example", Role.TECHNICIAN);
        user(org, "inspector", "Inspector@12345", "Jordan Hale", "inspector@atlas-demo.example", Role.INSPECTOR);
        user(org, "viewer", "Viewer@12345", "Casey Lane", "viewer@atlas-demo.example", Role.VIEWER);

        AircraftModel a320 = model("Airbus", "A320neo", "A320-251N", "CFM LEAP-1A", 50000L, 30000L, 180);
        AircraftModel b738 = model("Boeing", "737-800", "737-8K5", "CFM56-7B", 60000L, 35000L, 189);
        AircraftModel e195 = model("Embraer", "E195-E2", "ERJ-190-400", "PW1900G", 45000L, 28000L, 132);

        List<Aircraft> fleet = new ArrayList<>();
        fleet.add(aircraft(org, a320, "N201AT", "AT-320-0001", "Atlas Narrowbody", AircraftStatus.IN_SERVICE, 14250.5, 9120, 2020));
        fleet.add(aircraft(org, a320, "N202AT", "AT-320-0002", "Atlas Narrowbody", AircraftStatus.MAINTENANCE, 18930.0, 12110, 2019));
        fleet.add(aircraft(org, b738, "N301AT", "AT-737-0001", "Atlas Classic", AircraftStatus.IN_SERVICE, 31240.8, 19870, 2017));
        fleet.add(aircraft(org, b738, "N302AT", "AT-737-0002", "Atlas Classic", AircraftStatus.AOG, 27650.2, 18120, 2018));
        fleet.add(aircraft(org, e195, "N401AT", "AT-E195-0001", "Atlas Regional", AircraftStatus.IN_SERVICE, 9870.4, 8120, 2021));
        fleet.add(aircraft(org, e195, "N402AT", "AT-E195-0002", "Atlas Regional", AircraftStatus.STORED, 6420.0, 5010, 2022));

        Technician techRecords = new Technician();
        techRecords.setOrganization(org);
        techRecords.setUser(tech);
        techRecords.setEmployeeId("EMP-1001");
        techRecords.setFullName("Taylor Brooks");
        techRecords.setSpecialty("Powerplant & Airframe");
        techRecords.setCertifications("A&P, CFM LEAP Type Course");
        techRecords.setHourlyRate(new BigDecimal("62.00"));
        techRecords.setActive(true);
        technicians.save(techRecords);
        Technician tech2 = technician(org, "EMP-1002", "Riley Chen", "Avionics", "A&P, Avionics Specialist", "58.50");
        Technician tech3 = technician(org, "EMP-1003", "Drew Patel", "Structures", "A&P, NDT Level II", "60.00");

        List<AircraftComponent> allComponents = new ArrayList<>();
        Map<Long, List<AircraftComponent>> componentsByAircraft = new HashMap<>();
        for (Aircraft ac : fleet) {
            List<AircraftComponent> list = new ArrayList<>();
            list.add(component(org, ac, "CFM-LEAP-FAN-001", "ENG-" + ac.getSerialNumber() + "-1", "Engine #1 Fan Module", ComponentCategory.ENGINE, 20000.0, 12000L, ac.getFlightHours() * 0.82, (long) (ac.getFlightCycles() * 0.82), "ENG-1"));
            list.add(component(org, ac, "CFM-LEAP-FAN-001", "ENG-" + ac.getSerialNumber() + "-2", "Engine #2 Fan Module", ComponentCategory.ENGINE, 20000.0, 12000L, ac.getFlightHours() * 0.9, (long) (ac.getFlightCycles() * 0.9), "ENG-2"));
            list.add(component(org, ac, "LG-MAIN-320", "LG-" + ac.getSerialNumber(), "Main Landing Gear Assembly", ComponentCategory.LANDING_GEAR, 30000.0, 18000L, ac.getFlightHours() * 0.7, ac.getFlightCycles(), "MLG"));
            list.add(component(org, ac, "APU-131-9A", "APU-" + ac.getSerialNumber(), "Auxiliary Power Unit", ComponentCategory.APU, 15000.0, 9000L, ac.getFlightHours() * 0.55, (long) (ac.getFlightCycles() * 0.6), "APU"));
            list.add(component(org, ac, "HYD-PUMP-E2", "HYD-" + ac.getSerialNumber(), "Engine Driven Hydraulic Pump", ComponentCategory.HYDRAULIC, 12000.0, 8000L, ac.getFlightHours() * 0.66, (long) (ac.getFlightCycles() * 0.66), "HYD-1"));
            list.add(component(org, ac, "FADEC-E2", "AVN-" + ac.getSerialNumber(), "Engine FADEC Unit", ComponentCategory.AVIONICS, null, null, ac.getFlightHours() * 0.5, (long) (ac.getFlightCycles() * 0.5), "FADEC"));
            for (AircraftComponent c : list) {
                allComponents.add(c);
                ComponentInstallation ci = new ComponentInstallation();
                ci.setComponent(c);
                ci.setAircraft(ac);
                ci.setPositionLabel(c.getPositionLabel());
                ci.setInstalledAt(LocalDateTime.now().minusDays(200 + rnd.nextInt(400)));
                ci.setHoursAtInstall(Math.max(0, c.getOperatingHours() - 500));
                ci.setInstalledBy("Maintenance Records");
                installations.save(ci);
            }
            componentsByAircraft.put(ac.getId(), list);
        }

        for (Aircraft ac : fleet) {
            int records = 18;
            for (int i = records; i >= 1; i--) {
                FlightRecord fr = new FlightRecord();
                fr.setAircraft(ac);
                fr.setFlightDate(today.minusDays(i * 3L));
                fr.setFlightHours(1.2 + rnd.nextDouble() * 2.8);
                fr.setFlightCycles(1L + rnd.nextInt(2));
                fr.setDepartureAirport("K" + String.format("%03d", 100 + rnd.nextInt(800)));
                fr.setArrivalAirport("K" + String.format("%03d", 100 + rnd.nextInt(800)));
                fr.setFuelUsedKg(900 + rnd.nextDouble() * 1500);
                flights.save(fr);
            }
            int readings = 36;
            boolean anomalyCarrier = ac.getStatus() == AircraftStatus.AOG || ac.getStatus() == AircraftStatus.MAINTENANCE;
            for (int i = readings; i >= 1; i--) {
                AircraftHealthReading hr = new AircraftHealthReading();
                hr.setAircraft(ac);
                hr.setRecordedAt(LocalDateTime.now().minusDays(i).withHour(6 + rnd.nextInt(12)));
                double temp = 690 + rnd.nextDouble() * 90;
                double vib = 1.6 + rnd.nextDouble() * 2.4;
                double oil = 38 + rnd.nextDouble() * 12;
                boolean anomaly = false;
                if (anomalyCarrier && i <= 3) {
                    vib = 6.4 + rnd.nextDouble() * 2.2;
                    temp = 930 + rnd.nextDouble() * 60;
                    anomaly = true;
                }
                hr.setEngineTempC(round(temp));
                hr.setVibrationMmS(round(vib));
                hr.setPressurePsi(round(48 + rnd.nextDouble() * 10));
                hr.setFuelFlowKgH(round(1100 + rnd.nextDouble() * 400));
                hr.setN1Percent(round(68 + rnd.nextDouble() * 12));
                hr.setN2Percent(round(80 + rnd.nextDouble() * 8));
                hr.setOilPressurePsi(round(oil));
                hr.setSource(HealthSource.SIMULATED);
                hr.setAnomaly(anomaly);
                hr.setAnomalyNote(anomaly ? "Threshold exceeded: high vibration, high engine temperature (synthetic)" : null);
                healthReadings.save(hr);
            }
        }

        List<MaintenanceSchedule> scheduleList = new ArrayList<>();
        scheduleList.add(schedule(org, fleet.get(0), "A-Check (48h)", "Routine A-check package", MaintenanceType.PREVENTIVE, 600.0, null, null, today.plusDays(12), "ACTIVE",
                List.of("Visual inspection of structure", "Check engine oil levels", "Inspect hydraulic lines")));
        scheduleList.add(schedule(org, fleet.get(1), "C-Check (heavy)", "Heavy maintenance visit", MaintenanceType.PREVENTIVE, null, null, 90, today.plusDays(5), "DUE_SOON",
                List.of("Structural inspection", "Landing gear overhaul", "Avionics functional check")));
        scheduleList.add(schedule(org, fleet.get(2), "Engine borescope", "Borescope inspection of HP turbine", MaintenanceType.SCHEDULED_INSPECTION, 1200.0, null, null, today.minusDays(4), "OVERDUE",
                List.of("Borescope fan blades", "Inspect combustor", "Document findings")));
        scheduleList.add(schedule(org, fleet.get(3), "AOG engine investigation", "Unscheduled engine vibration investigation", MaintenanceType.UNSCHEDULED, null, null, null, today, "ACTIVE",
                List.of("Download FADEC data", "Vibration survey", "Inspect engine mounts")));
        scheduleList.add(schedule(org, fleet.get(4), "Landing gear inspection", "Gear retraction test and inspection", MaintenanceType.SCHEDULED_INSPECTION, 900.0, null, null, today.plusDays(24), "ACTIVE",
                List.of("Retraction test", "Brake wear check")));
        scheduleList.add(schedule(org, fleet.get(5), "Preservation check", "Storage preservation inspection", MaintenanceType.PREVENTIVE, null, null, 30, today.plusDays(9), "ACTIVE",
                List.of("Verify preservation seals", "Humidity check")));

        WorkOrder completed = workOrder(org, fleet.get(0), "WO", WorkOrderType.PREVENTIVE, WorkOrderPriority.MEDIUM, WorkOrderStatus.COMPLETED,
                "A-Check completed", "Completed routine A-check", techRecords, admin, admin, today.minusDays(20), 8.0, 8.5, "2480.00", "1930.00",
                List.of("Visual inspection", "Oil service", "Hydraulic check"), 3);
        completed.setCompletedAt(LocalDateTime.now().minusDays(19));
        completed.setApprovedAt(LocalDateTime.now().minusDays(19));
        workOrders.save(completed);

        WorkOrder inProgress = workOrder(org, fleet.get(1), "WO", WorkOrderType.PREVENTIVE, WorkOrderPriority.HIGH, WorkOrderStatus.IN_PROGRESS,
                "C-Check in progress", "Heavy maintenance visit underway", techRecords, manager, null, today.plusDays(5), 40.0, null, null, null,
                List.of("Structural inspection", "Landing gear overhaul", "Avionics functional check", "Corrosion treatment"), 2);
        inProgress.setStartedAt(LocalDateTime.now().minusDays(2));
        workOrders.save(inProgress);

        WorkOrder awaiting = workOrder(org, fleet.get(2), "WO", WorkOrderType.INSPECTION, WorkOrderPriority.HIGH, WorkOrderStatus.AWAITING_APPROVAL,
                "Engine borescope findings", "Borescope inspection results awaiting approval", tech2, manager, null, today.minusDays(1), 6.0, 6.5, "390.00", "120.00",
                List.of("Borescope fan blades", "Inspect combustor"), 2);
        awaiting.setStartedAt(LocalDateTime.now().minusDays(3));
        workOrders.save(awaiting);

        WorkOrder aogWork = workOrder(org, fleet.get(3), "WO", WorkOrderType.UNSCHEDULED, WorkOrderPriority.AOG, WorkOrderStatus.ASSIGNED,
                "AOG engine vibration investigation", "Aircraft on ground pending investigation", tech3, manager, null, today, 12.0, null, null, null,
                List.of("Download FADEC data", "Vibration survey", "Inspect engine mounts", "Replace sensor if required"), 0);
        workOrders.save(aogWork);

        WorkOrder open = workOrder(org, fleet.get(4), "WO", WorkOrderType.INSPECTION, WorkOrderPriority.MEDIUM, WorkOrderStatus.OPEN,
                "Scheduled landing gear inspection", "Prepare for scheduled gear inspection", null, technicianOrNull(manager), null, today.plusDays(24), 5.0, null, null, null,
                List.of("Retraction test", "Brake wear check"), 0);
        workOrders.save(open);

        WorkOrder onHold = workOrder(org, fleet.get(2), "WO", WorkOrderType.CORRECTIVE, WorkOrderPriority.LOW, WorkOrderStatus.ON_HOLD,
                "Cabin trim repair", "Awaiting parts for cabin trim", tech2, manager, null, today.plusDays(14), 3.0, null, null, null,
                List.of("Order trim panel", "Install when received"), 1);
        workOrders.save(onHold);

        inspection(org, fleet.get(0), "A-Check Inspection", InspectionStatus.PASSED, today.minusDays(20), today.minusDays(19), admin, "Passed with no findings");
        inspection(org, fleet.get(1), "C-Check Inspection", InspectionStatus.IN_PROGRESS, today.minusDays(1), null, null, null);
        inspection(org, fleet.get(2), "Engine Borescope", InspectionStatus.OVERDUE, today.minusDays(6), null, null, null);
        inspection(org, fleet.get(3), "AOG Assessment", InspectionStatus.SCHEDULED, today.plusDays(1), null, null, null);
        inspection(org, fleet.get(4), "Landing Gear Inspection", InspectionStatus.SCHEDULED, today.plusDays(20), null, null, null);

        Supplier s1 = supplier(org, "AeroParts Global", "Lena Ortiz", "sales@aeroparts.example", "+1-555-0100", "United States");
        Supplier s2 = supplier(org, "Skyline Components", "Hiro Tanaka", "contact@skyline.example", "+44-20-555-0111", "United Kingdom");
        Supplier s3 = supplier(org, "Turbine Works Ltd", "Ana Silva", "orders@turbineworks.example", "+351-21-555-0122", "Portugal");

        SparePart p1 = part(org, "CFM-LEAP-FAN-001", "Engine Fan Blade Set", ComponentCategory.ENGINE, "A320neo", s1, 6, 2, 4, "18500.00", "A-01-02");
        SparePart p2 = part(org, "LG-MAIN-320", "Main Landing Gear Shock Strut", ComponentCategory.LANDING_GEAR, "A320neo", s2, 2, 0, 2, "42000.00", "B-02-01");
        SparePart p3 = part(org, "APU-131-9A", "APU Fuel Control Unit", ComponentCategory.APU, "737-800", s3, 3, 1, 2, "9600.00", "C-03-04");
        SparePart p4 = part(org, "HYD-PUMP-E2", "Hydraulic Pump Seal Kit", ComponentCategory.HYDRAULIC, "A320neo", s1, 14, 4, 10, "640.00", "A-04-03");
        SparePart p5 = part(org, "BRAKE-737", "Carbon Brake Assembly", ComponentCategory.LANDING_GEAR, "737-800", s2, 1, 1, 3, "7800.00", "B-01-05");
        SparePart p6 = part(org, "OIL-FILTER-E2", "Engine Oil Filter", ComponentCategory.ENGINE, "E195-E2", s3, 0, 0, 8, "180.00", "A-05-01");
        SparePart p7 = part(org, "FADEC-E2", "FADEC Control Unit", ComponentCategory.AVIONICS, "E195-E2", s1, 2, 0, 1, "26000.00", "D-01-02");
        SparePart p8 = part(org, "WINDSHIELD-737", "Cockpit Windshield", ComponentCategory.AIRFRAME, "737-800", s2, 5, 1, 3, "5200.00", "E-02-02");

        inventory(org, p1, InventoryTransactionType.RECEIPT, 6, admin);
        inventory(org, p1, InventoryTransactionType.RESERVATION, 2, manager);
        inventory(org, p3, InventoryTransactionType.RECEIPT, 3, admin);
        inventory(org, p4, InventoryTransactionType.RECEIPT, 20, admin);
        inventory(org, p4, InventoryTransactionType.ISSUE, 6, tech);
        inventory(org, p6, InventoryTransactionType.ISSUE, 8, tech);

        purchase(org, p6, 12, "Below minimum stock", admin);
        purchase(org, p5, 4, "Low stock for scheduled gear work", manager);

        Alert a1 = alert(org, fleet.get(3), componentsByAircraft.get(fleet.get(3).getId()).get(0), aogWork,
                "HEALTH_ANOMALY", AlertSeverity.CRITICAL, "Engine #1 vibration above threshold on N302AT (synthetic data)");
        a1.setStatus(AlertStatus.OPEN);
        Alert a2 = alert(org, fleet.get(2), null, awaiting,
                "INSPECTION_OVERDUE", AlertSeverity.WARNING, "Engine borescope overdue on N301AT");
        a2.setStatus(AlertStatus.ACKNOWLEDGED);
        a2.setAcknowledgedAt(LocalDateTime.now().minusHours(6));
        alert(org, null, null, null, "LOW_STOCK", AlertSeverity.WARNING, "Engine Oil Filter (OIL-FILTER-E2) is below minimum stock");
        alert(org, fleet.get(1), null, inProgress, "SCHEDULE_DUE", AlertSeverity.INFO, "C-Check due within 5 days on N202AT");

        PredictiveMaintenanceModel model = new PredictiveMaintenanceModel();
        model.setName("aeromaint-rul");
        model.setVersion("1.0.0");
        model.setAlgorithm("RandomForestRegressor + IsolationForest");
        model.setTarget("rul_hours");
        model.setMetricsJson("{\"rmse\": 12.4, \"mae\": 8.9, \"r2\": 0.91, \"note\": \"Trained on synthetic CMAPSS-style data\"}");
        model.setFeatureImportanceJson("{\"operatingHours\": 0.34, \"vibrationMmS\": 0.22, \"engineTempC\": 0.18, \"operatingCycles\": 0.14, \"oilPressurePsi\": 0.12}");
        model.setStatus(ModelStatus.ACTIVE);
        model.setTrainedAt(LocalDateTime.now().minusDays(2));
        model.setDatasetSource("synthetic-cmapss-style-development-data");
        model.setNotes("Development model for demonstration. Not certified for airworthiness decisions.");
        mlModels.save(model);

        prediction(org, fleet.get(3), componentsByAircraft.get(fleet.get(3).getId()).get(0), model, 42.5, 0.87, 0.81, PredictionSeverity.CRITICAL,
                "Schedule immediate inspection; restrict dispatch until verified by certified personnel.");
        prediction(org, fleet.get(2), componentsByAircraft.get(fleet.get(2).getId()).get(1), model, 310.0, 0.58, 0.62, PredictionSeverity.HIGH,
                "Plan borescope at next opportunity and monitor vibration trend.");
        prediction(org, fleet.get(1), componentsByAircraft.get(fleet.get(1).getId()).get(2), model, 680.0, 0.33, 0.41, PredictionSeverity.MEDIUM,
                "Include in next scheduled C-check package.");
        prediction(org, fleet.get(0), componentsByAircraft.get(fleet.get(0).getId()).get(3), model, 1450.0, 0.12, 0.18, PredictionSeverity.LOW,
                "Continue routine monitoring.");

        AuditLog seedLog = new AuditLog();
        seedLog.setOrganizationId(org.getId());
        seedLog.setUsername("system");
        seedLog.setAction("SEED_DATA");
        seedLog.setEntityType("Organization");
        seedLog.setEntityId(String.valueOf(org.getId()));
        seedLog.setDetails("Seeded synthetic development data for demo organization");
        auditLogs.save(seedLog);

        log.info("Seeded demo org {} with {} aircraft, {} components, {} work orders",
                org.getCode(), fleet.size(), allComponents.size(), 6);
    }

    private User user(Organization org, String username, String password, String name, String email, Role role) {
        User u = new User();
        u.setOrganization(org);
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setFullName(name);
        u.setEmail(email);
        u.setRole(role);
        u.setEnabled(true);
        return users.save(u);
    }

    private AircraftModel model(String manufacturer, String model, String variant, String engine, Long maxH, Long maxC, Integer seats) {
        AircraftModel m = new AircraftModel();
        m.setManufacturer(manufacturer);
        m.setModelName(model);
        m.setVariant(variant);
        m.setEngineType(engine);
        m.setMaxFlightHours(maxH);
        m.setMaxFlightCycles(maxC);
        m.setTypicalSeats(seats);
        return models.save(m);
    }

    private Aircraft aircraft(Organization org, AircraftModel model, String reg, String serial, String fleet,
                              AircraftStatus status, double hours, long cycles, int year) {
        Aircraft a = new Aircraft();
        a.setOrganization(org);
        a.setModel(model);
        a.setRegistration(reg);
        a.setSerialNumber(serial);
        a.setFleetName(fleet);
        a.setStatus(status);
        a.setFlightHours(hours);
        a.setFlightCycles(cycles);
        a.setYearManufactured(year);
        a.setBaseLocation("KJFK");
        a.setLastMaintenanceDate(LocalDate.now().minusDays(20 + new Random(reg.hashCode()).nextInt(60)));
        a.setNextDueDate(LocalDate.now().plusDays(10));
        return aircraftRepo.save(a);
    }

    private Technician technician(Organization org, String emp, String name, String specialty, String certs, String rate) {
        Technician t = new Technician();
        t.setOrganization(org);
        t.setEmployeeId(emp);
        t.setFullName(name);
        t.setSpecialty(specialty);
        t.setCertifications(certs);
        t.setHourlyRate(new BigDecimal(rate));
        t.setActive(true);
        return technicians.save(t);
    }

    private User technicianOrNull(User u) { return u; }

    private AircraftComponent component(Organization org, Aircraft ac, String pn, String sn, String name,
                                        ComponentCategory cat, Double lifeH, Long lifeC, double opH, long opC, String pos) {
        AircraftComponent c = new AircraftComponent();
        c.setOrganization(org);
        c.setAircraft(ac);
        c.setPartNumber(pn);
        c.setSerialNumber(sn);
        c.setName(name);
        c.setCategory(cat);
        c.setStatus(ComponentStatus.INSTALLED);
        c.setPositionLabel(pos);
        c.setLifeLimitHours(lifeH);
        c.setLifeLimitCycles(lifeC);
        c.setOperatingHours(round(opH));
        c.setOperatingCycles(opC);
        c.setInstalledAt(LocalDateTime.now().minusDays(320));
        c.setLastInspectionDate(LocalDate.now().minusDays(40));
        c.setHealthScore(health(opH, lifeH, opC, lifeC));
        return components.save(c);
    }

    private double health(double h, Double lifeH, long c, Long lifeC) {
        Double ph = lifeH != null && lifeH > 0 ? (1 - h / lifeH) * 100 : null;
        Double pc = lifeC != null && lifeC > 0 ? (1 - c / (double) lifeC) * 100 : null;
        double v = ph == null ? 100 : pc == null ? ph : Math.min(ph, pc);
        return Math.max(0, Math.min(100, round(v)));
    }

    private MaintenanceSchedule schedule(Organization org, Aircraft ac, String title, String desc, MaintenanceType type,
                                         Double intervalH, Long intervalC, Integer intervalD, LocalDate due, String status,
                                         List<String> taskDescriptions) {
        MaintenanceSchedule s = new MaintenanceSchedule();
        s.setOrganization(org);
        s.setAircraft(ac);
        s.setTitle(title);
        s.setDescription(desc);
        s.setMaintenanceType(type);
        s.setIntervalHours(intervalH);
        s.setIntervalCycles(intervalC);
        s.setIntervalDays(intervalD);
        s.setNextDueDate(due);
        s.setNextDueHours(intervalH == null ? null : ac.getFlightHours() + intervalH);
        s.setNextDueCycles(intervalC == null ? null : ac.getFlightCycles() + intervalC);
        s.setStatus(MaintenanceScheduleStatus.valueOf(status));
        schedules.save(s);
        int seq = 0;
        for (String d : taskDescriptions) {
            MaintenanceTask t = new MaintenanceTask();
            t.setSchedule(s);
            t.setDescription(d);
            t.setSequence(seq++);
            t.setEstimatedHours(1.5);
            t.setRequiredCertification("A&P");
            maintenanceTasks.save(t);
        }
        return s;
    }

    private WorkOrder workOrder(Organization org, Aircraft ac, String prefix, WorkOrderType type, WorkOrderPriority priority,
                                WorkOrderStatus status, String title, String instructions, Technician assigned, User createdBy,
                                User approvedBy, LocalDate due, Double estHours, Double actualHours, String labor, String parts,
                                List<String> tasks, int completedTasks) {
        WorkOrder wo = new WorkOrder();
        wo.setOrganization(org);
        wo.setAircraft(ac);
        String year = String.valueOf(LocalDate.now().getYear());
        long seqNo = workOrders.findAll().size() + 1;
        wo.setWorkOrderNumber(String.format("WO-%s-%04d", year, seqNo));
        wo.setType(type);
        wo.setPriority(priority);
        wo.setStatus(status);
        wo.setTitle(title);
        wo.setInstructions(instructions);
        wo.setAssignedTechnician(assigned);
        wo.setCreatedBy(createdBy);
        wo.setApprovedBy(approvedBy);
        wo.setDueDate(due);
        wo.setEstimatedHours(estHours);
        wo.setActualHours(actualHours);
        wo.setLaborCost(labor == null ? null : new BigDecimal(labor));
        wo.setPartsCost(parts == null ? null : new BigDecimal(parts));
        workOrders.save(wo);
        int seq = 0;
        for (String d : tasks) {
            WorkOrderTask t = new WorkOrderTask();
            t.setWorkOrder(wo);
            t.setDescription(d);
            t.setSequence(seq);
            boolean done = seq < completedTasks;
            t.setCompleted(done);
            if (done) {
                t.setCompletedAt(LocalDateTime.now().minusDays(1));
                t.setCompletedBy(assigned == null ? "system" : assigned.getFullName());
            }
            workOrderTasks.save(t);
            seq++;
        }
        return wo;
    }

    private void inspection(Organization org, Aircraft ac, String type, InspectionStatus status, LocalDate scheduled,
                            LocalDate completed, User inspector, String findings) {
        Inspection i = new Inspection();
        i.setOrganization(org);
        i.setAircraft(ac);
        i.setInspectionType(type);
        i.setScheduledDate(scheduled);
        i.setCompletedDate(completed);
        i.setStatus(status);
        i.setInspector(inspector);
        i.setFindings(findings);
        i.setResult(status == InspectionStatus.PASSED ? "PASS" : null);
        inspections.save(i);
    }

    private Supplier supplier(Organization org, String name, String contact, String email, String phone, String country) {
        Supplier s = new Supplier();
        s.setOrganization(org);
        s.setName(name);
        s.setContactName(contact);
        s.setEmail(email);
        s.setPhone(phone);
        s.setCountry(country);
        s.setActive(true);
        return suppliers.save(s);
    }

    private SparePart part(Organization org, String pn, String name, ComponentCategory cat, String compatible,
                           Supplier supplier, int onHand, int reserved, int min, String cost, String location) {
        SparePart p = new SparePart();
        p.setOrganization(org);
        p.setPartNumber(pn);
        p.setName(name);
        p.setCategory(cat);
        p.setCompatibleModel(compatible);
        p.setSupplier(supplier);
        p.setQuantityOnHand(onHand);
        p.setQuantityReserved(reserved);
        p.setMinimumStock(min);
        p.setUnitCost(new BigDecimal(cost));
        p.setLocation(location);
        p.setStatus(PartStatus.ACTIVE);
        return parts.save(p);
    }

    private void inventory(Organization org, SparePart part, InventoryTransactionType type, int qty, User by) {
        InventoryTransaction t = new InventoryTransaction();
        t.setOrganization(org);
        t.setPart(part);
        t.setType(type);
        t.setQuantity(qty);
        t.setUnitCost(part.getUnitCost());
        t.setReference("SEED");
        t.setPerformedBy(by);
        t.setNotes("Synthetic development inventory movement");
        inventoryTx.save(t);
    }

    private void purchase(Organization org, SparePart part, int qty, String reason, User requested) {
        PurchaseRequest pr = new PurchaseRequest();
        pr.setOrganization(org);
        pr.setPart(part);
        pr.setQuantity(qty);
        pr.setReason(reason);
        pr.setRequestedBy(requested);
        pr.setStatus(PurchaseRequestStatus.REQUESTED);
        purchaseRequests.save(pr);
    }

    private Alert alert(Organization org, Aircraft ac, AircraftComponent component, WorkOrder wo,
                        String type, AlertSeverity severity, String message) {
        Alert a = new Alert();
        a.setOrganization(org);
        a.setAircraft(ac);
        a.setComponent(component);
        a.setWorkOrder(wo);
        a.setType(type);
        a.setSeverity(severity);
        a.setMessage(message);
        a.setStatus(AlertStatus.OPEN);
        return alerts.save(a);
    }

    private void prediction(Organization org, Aircraft ac, AircraftComponent component, PredictiveMaintenanceModel model,
                            double rul, double failureProbability, double anomaly, PredictionSeverity severity, String action) {
        MaintenancePrediction p = new MaintenancePrediction();
        p.setOrganization(org);
        p.setAircraft(ac);
        p.setComponent(component);
        p.setModel(model);
        p.setRulHours(rul);
        p.setFailureProbability(failureProbability);
        p.setAnomalyScore(anomaly);
        p.setSeverity(severity);
        p.setRecommendedAction(action);
        p.setModelVersion(model.getVersion());
        p.setSource("SEED_SYNTHETIC");
        p.setExplanationJson("{\"note\":\"Synthetic SHAP-style explanation for development only\",\"topFeatures\":[" +
                "{\"feature\":\"operatingHours\",\"impact\":0.31},{\"feature\":\"vibrationMmS\",\"impact\":0.24}]}");
        predictions.save(p);
    }

    private double round(double v) { return Math.round(v * 100) / 100.0; }
}
