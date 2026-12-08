package com.aeromaint.web;

import com.aeromaint.domain.MaintenanceDocument;
import com.aeromaint.dto.MaintenanceDtos.DocumentDto;
import com.aeromaint.dto.MaintenanceDtos.DocumentRequest;
import com.aeromaint.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public List<DocumentDto> list(@RequestParam(required = false) Long aircraftId) {
        return documentService.list(aircraftId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public ResponseEntity<DocumentDto> upload(@Valid @RequestPart("metadata") DocumentRequest metadata,
                                              @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentService.upload(metadata, file));
    }

    @PostMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','INSPECTOR')")
    public DocumentDto verify(@PathVariable Long id) {
        return documentService.verify(id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        MaintenanceDocument doc = documentService.loadForDownload(id);
        if (doc.getStoragePath() == null) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(Paths.get(doc.getStoragePath()));
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.getContentType() == null ? "application/octet-stream" : doc.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
