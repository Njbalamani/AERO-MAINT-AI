package com.aeromaint.web;

import com.aeromaint.dto.InventoryDtos.*;
import com.aeromaint.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/suppliers")
    public List<SupplierDto> suppliers() {
        return inventoryService.listSuppliers();
    }

    @PostMapping("/suppliers")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public ResponseEntity<SupplierDto> createSupplier(@Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createSupplier(request));
    }

    @PutMapping("/suppliers/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public SupplierDto updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        return inventoryService.updateSupplier(id, request);
    }

    @GetMapping("/parts")
    public List<SparePartDto> parts(@RequestParam(required = false) String search,
                                    @RequestParam(required = false) String category,
                                    @RequestParam(defaultValue = "false") boolean lowStockOnly) {
        return inventoryService.listParts(search, category, lowStockOnly);
    }

    @PostMapping("/parts")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ResponseEntity<SparePartDto> createPart(@Valid @RequestBody SparePartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createPart(request));
    }

    @PutMapping("/parts/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public SparePartDto updatePart(@PathVariable Long id, @Valid @RequestBody SparePartRequest request) {
        return inventoryService.updatePart(id, request);
    }

    @PatchMapping("/parts/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public SparePartDto partStatus(@PathVariable Long id, @RequestParam String status) {
        return inventoryService.setPartStatus(id, status);
    }

    @GetMapping("/transactions")
    public List<InventoryTransactionDto> transactions(@RequestParam(required = false) Long partId) {
        return inventoryService.listTransactions(partId);
    }

    @PostMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ResponseEntity<InventoryTransactionDto> transact(@Valid @RequestBody InventoryTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.transact(request));
    }

    @GetMapping("/purchase-requests")
    public List<PurchaseRequestDto> purchaseRequests() {
        return inventoryService.listPurchaseRequests();
    }

    @PostMapping("/purchase-requests")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ResponseEntity<PurchaseRequestDto> createPurchaseRequest(@Valid @RequestBody PurchaseRequestCreate request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createPurchaseRequest(request));
    }

    @PatchMapping("/purchase-requests/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public PurchaseRequestDto decidePurchaseRequest(@PathVariable Long id, @Valid @RequestBody PurchaseRequestDecision request) {
        return inventoryService.decidePurchaseRequest(id, request.status());
    }
}
