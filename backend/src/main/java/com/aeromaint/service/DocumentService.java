package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.DocumentType;
import com.aeromaint.dto.MaintenanceDtos.DocumentDto;
import com.aeromaint.dto.MaintenanceDtos.DocumentRequest;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "image/png", "image/jpeg", "image/jpg", "text/plain");
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpg", "jpeg", "txt");

    private final MaintenanceDocumentRepository documentRepository;
    private final AircraftRepository aircraftRepository;
    private final WorkOrderRepository workOrderRepository;
    private final InspectionRepository inspectionRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final Path uploadRoot;
    private final long maxBytes;

    public DocumentService(MaintenanceDocumentRepository documentRepository, AircraftRepository aircraftRepository,
                           WorkOrderRepository workOrderRepository, InspectionRepository inspectionRepository,
                           OrganizationRepository organizationRepository, UserRepository userRepository,
                           AuditService auditService,
                           @Value("${app.uploads.dir}") String uploadDir,
                           @Value("${app.uploads.max-bytes}") long maxBytes) {
        this.documentRepository = documentRepository;
        this.aircraftRepository = aircraftRepository;
        this.workOrderRepository = workOrderRepository;
        this.inspectionRepository = inspectionRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxBytes = maxBytes;
    }

    @Transactional(readOnly = true)
    public List<DocumentDto> list(Long aircraftId) {
        Long orgId = SecurityUtils.orgId();
        List<MaintenanceDocument> docs = aircraftId != null
                ? documentRepository.findByOrganizationIdAndAircraftIdOrderByCreatedAtDesc(orgId, aircraftId)
                : documentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        return docs.stream().map(this::map).toList();
    }

    @Transactional
    public DocumentDto upload(DocumentRequest request, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("A document file is required");
        if (file.getSize() > maxBytes) throw new IllegalArgumentException("File exceeds maximum allowed size of " + maxBytes + " bytes");
        String original = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename();
        String safeName = Paths.get(original).getFileName().toString().replaceAll("[^A-Za-z0-9._-]", "_");
        String extension = safeName.contains(".") ? safeName.substring(safeName.lastIndexOf('.') + 1).toLowerCase() : "";
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension) || (!contentType.isEmpty() && !ALLOWED_CONTENT_TYPES.contains(contentType))) {
            throw new IllegalArgumentException("Unsupported file type. Allowed: PDF, PNG, JPG, JPEG, TXT");
        }
        Long orgId = SecurityUtils.orgId();
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        MaintenanceDocument doc = new MaintenanceDocument();
        doc.setOrganization(org);
        if (request.aircraftId() != null) {
            doc.setAircraft(aircraftRepository.findByIdAndOrganizationId(request.aircraftId(), orgId)
                    .orElseThrow(() -> new NoSuchElementException("Aircraft not found")));
        }
        if (request.workOrderId() != null) {
            doc.setWorkOrder(workOrderRepository.findByIdAndOrganizationId(request.workOrderId(), orgId)
                    .orElseThrow(() -> new NoSuchElementException("Work order not found")));
        }
        if (request.inspectionId() != null) {
            doc.setInspection(inspectionRepository.findByIdAndOrganizationId(request.inspectionId(), orgId)
                    .orElseThrow(() -> new NoSuchElementException("Inspection not found")));
        }
        doc.setDocumentType(DocumentType.valueOf(request.documentType()));
        doc.setTitle(request.title());
        doc.setExpiryDate(request.expiryDate());
        doc.setFileName(safeName);
        doc.setContentType(contentType.isEmpty() ? "application/octet-stream" : contentType);
        doc.setUploadedBy(userRepository.findByUsername(SecurityUtils.username()).orElse(null));
        doc.setUploadedAt(LocalDateTime.now());

        Path orgDir = uploadRoot.resolve(String.valueOf(orgId));
        try {
            Files.createDirectories(orgDir);
            Path target = orgDir.resolve(UUID.randomUUID() + "-" + safeName).normalize();
            if (!target.startsWith(uploadRoot)) throw new IllegalArgumentException("Invalid file path");
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            doc.setStoragePath(target.toString());
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to store uploaded document", ex);
        }
        documentRepository.save(doc);
        auditService.record("DOCUMENT_UPLOAD", "MaintenanceDocument", doc.getId(), doc.getTitle());
        return map(doc);
    }

    @Transactional
    public DocumentDto verify(Long id) {
        MaintenanceDocument doc = load(id);
        doc.setVerified(true);
        documentRepository.save(doc);
        auditService.record("DOCUMENT_VERIFY", "MaintenanceDocument", id, doc.getTitle());
        return map(doc);
    }

    @Transactional
    public void delete(Long id) {
        MaintenanceDocument doc = load(id);
        if (doc.getStoragePath() != null) {
            try {
                Path path = Paths.get(doc.getStoragePath()).toAbsolutePath().normalize();
                if (path.startsWith(uploadRoot)) Files.deleteIfExists(path);
            } catch (IOException ignored) {
                // metadata removal still proceeds
            }
        }
        documentRepository.delete(doc);
        auditService.record("DOCUMENT_DELETE", "MaintenanceDocument", id, doc.getTitle());
    }

    @Transactional(readOnly = true)
    public MaintenanceDocument loadForDownload(Long id) {
        return load(id);
    }

    private MaintenanceDocument load(Long id) {
        return documentRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Document not found"));
    }

    private DocumentDto map(MaintenanceDocument d) {
        return new DocumentDto(d.getId(), d.getAircraft() == null ? null : d.getAircraft().getId(),
                d.getAircraft() == null ? null : d.getAircraft().getRegistration(),
                d.getWorkOrder() == null ? null : d.getWorkOrder().getId(),
                d.getInspection() == null ? null : d.getInspection().getId(),
                d.getDocumentType().name(), d.getTitle(), d.getFileName(), d.getContentType(),
                d.getExpiryDate(), d.getUploadedBy() == null ? null : d.getUploadedBy().getFullName(),
                d.getUploadedAt(), d.isVerified());
    }
}
