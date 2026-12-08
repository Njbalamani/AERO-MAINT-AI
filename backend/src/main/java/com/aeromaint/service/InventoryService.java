package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.*;
import com.aeromaint.dto.InventoryDtos.*;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InventoryService {
    private final SupplierRepository supplierRepository;
    private final SparePartRepository partRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final WorkOrderRepository workOrderRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final AlertService alertService;
    private final AuditService auditService;

    public InventoryService(SupplierRepository supplierRepository, SparePartRepository partRepository,
                            InventoryTransactionRepository transactionRepository,
                            PurchaseRequestRepository purchaseRequestRepository, WorkOrderRepository workOrderRepository,
                            OrganizationRepository organizationRepository, UserRepository userRepository,
                            AlertService alertService, AuditService auditService) {
        this.supplierRepository = supplierRepository;
        this.partRepository = partRepository;
        this.transactionRepository = transactionRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.workOrderRepository = workOrderRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.alertService = alertService;
        this.auditService = auditService;
    }

    // ---------- Suppliers ----------
    @Transactional(readOnly = true)
    public List<SupplierDto> listSuppliers() {
        return supplierRepository.findByOrganizationIdOrderByNameAsc(SecurityUtils.orgId()).stream().map(this::mapSupplier).toList();
    }

    @Transactional
    public SupplierDto createSupplier(SupplierRequest request) {
        Organization org = organization();
        Supplier supplier = new Supplier();
        supplier.setOrganization(org);
        supplier.setName(request.name());
        supplier.setContactName(request.contactName());
        supplier.setEmail(request.email());
        supplier.setPhone(request.phone());
        supplier.setCountry(request.country());
        supplierRepository.save(supplier);
        auditService.record("SUPPLIER_CREATE", "Supplier", supplier.getId(), supplier.getName());
        return mapSupplier(supplier);
    }

    @Transactional
    public SupplierDto updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = supplierRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Supplier not found"));
        supplier.setName(request.name());
        supplier.setContactName(request.contactName());
        supplier.setEmail(request.email());
        supplier.setPhone(request.phone());
        supplier.setCountry(request.country());
        supplierRepository.save(supplier);
        auditService.record("SUPPLIER_UPDATE", "Supplier", id, supplier.getName());
        return mapSupplier(supplier);
    }

    // ---------- Spare parts ----------
    @Transactional(readOnly = true)
    public List<SparePartDto> listParts(String search, String category, boolean lowStockOnly) {
        Long orgId = SecurityUtils.orgId();
        ComponentCategory cat = category != null && !category.isBlank() ? ComponentCategory.valueOf(category) : null;
        String term = search == null ? "" : search.trim().toLowerCase();
        return partRepository.findByOrganizationIdOrderByPartNumberAsc(orgId).stream()
                .filter(p -> cat == null || p.getCategory() == cat)
                .filter(p -> !lowStockOnly || available(p) <= p.getMinimumStock())
                .filter(p -> term.isEmpty() || p.getPartNumber().toLowerCase().contains(term)
                        || p.getName().toLowerCase().contains(term))
                .map(this::mapPart).toList();
    }

    @Transactional
    public SparePartDto createPart(SparePartRequest request) {
        Long orgId = SecurityUtils.orgId();
        if (partRepository.existsByOrganizationIdAndPartNumber(orgId, request.partNumber())) {
            throw new IllegalArgumentException("A part with this part number already exists");
        }
        SparePart part = new SparePart();
        part.setOrganization(organization());
        part.setPartNumber(request.partNumber());
        part.setName(request.name());
        part.setDescription(request.description());
        part.setCategory(ComponentCategory.valueOf(request.category()));
        part.setCompatibleModel(request.compatibleModel());
        if (request.supplierId() != null) part.setSupplier(loadSupplier(request.supplierId()));
        part.setMinimumStock(request.minimumStock() == null ? 0 : request.minimumStock());
        part.setUnitCost(request.unitCost());
        part.setLocation(request.location());
        partRepository.save(part);
        auditService.record("PART_CREATE", "SparePart", part.getId(), part.getPartNumber());
        return mapPart(part);
    }

    @Transactional
    public SparePartDto updatePart(Long id, SparePartRequest request) {
        SparePart part = loadPart(id);
        part.setName(request.name());
        part.setDescription(request.description());
        part.setCategory(ComponentCategory.valueOf(request.category()));
        part.setCompatibleModel(request.compatibleModel());
        if (request.supplierId() != null) part.setSupplier(loadSupplier(request.supplierId()));
        if (request.minimumStock() != null) part.setMinimumStock(request.minimumStock());
        if (request.unitCost() != null) part.setUnitCost(request.unitCost());
        if (request.location() != null) part.setLocation(request.location());
        partRepository.save(part);
        auditService.record("PART_UPDATE", "SparePart", id, part.getPartNumber());
        return mapPart(part);
    }

    @Transactional
    public SparePartDto setPartStatus(Long id, String status) {
        SparePart part = loadPart(id);
        part.setStatus(PartStatus.valueOf(status));
        partRepository.save(part);
        auditService.record("PART_STATUS", "SparePart", id, part.getPartNumber() + " -> " + status);
        return mapPart(part);
    }

    // ---------- Inventory transactions ----------
    @Transactional(readOnly = true)
    public List<InventoryTransactionDto> listTransactions(Long partId) {
        Long orgId = SecurityUtils.orgId();
        List<InventoryTransaction> transactions = partId != null
                ? transactionRepository.findByOrganizationIdAndPartIdOrderByCreatedAtDesc(orgId, partId)
                : transactionRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        return transactions.stream().map(this::mapTransaction).toList();
    }

    @Transactional
    public InventoryTransactionDto transact(InventoryTransactionRequest request) {
        SparePart part = loadPart(request.partId());
        InventoryTransactionType type = InventoryTransactionType.valueOf(request.type());
        int q = request.quantity();
        int onHand = part.getQuantityOnHand();
        int reserved = part.getQuantityReserved();
        switch (type) {
            case RECEIPT -> onHand += q;
            case ISSUE -> {
                if (onHand < q) throw new IllegalStateException("Insufficient stock on hand for issue");
                onHand -= q;
            }
            case RESERVATION -> {
                if (available(part) < q) throw new IllegalStateException("Insufficient available stock to reserve");
                reserved += q;
            }
            case RELEASE -> reserved = Math.max(0, reserved - q);
            case ADJUSTMENT -> onHand = q;
            case SCRAP -> {
                if (onHand < q) throw new IllegalStateException("Cannot scrap more than on-hand quantity");
                onHand -= q;
            }
        }
        part.setQuantityOnHand(onHand);
        part.setQuantityReserved(reserved);
        partRepository.save(part);

        InventoryTransaction tx = new InventoryTransaction();
        tx.setOrganization(part.getOrganization());
        tx.setPart(part);
        tx.setType(type);
        tx.setQuantity(q);
        tx.setUnitCost(request.unitCost() != null ? request.unitCost() : part.getUnitCost());
        tx.setReference(request.reference());
        tx.setNotes(request.notes());
        tx.setPerformedBy(userRepository.findByUsername(SecurityUtils.username()).orElse(null));
        if (request.workOrderId() != null) {
            tx.setWorkOrder(workOrderRepository.findByIdAndOrganizationId(request.workOrderId(), SecurityUtils.orgId())
                    .orElseThrow(() -> new NoSuchElementException("Work order not found")));
        }
        transactionRepository.save(tx);

        if (available(part) <= part.getMinimumStock()) {
            alertService.create(part.getOrganization(), null, null, null, "LOW_STOCK", AlertSeverity.WARNING,
                    "Spare part " + part.getPartNumber() + " (" + part.getName() + ") is at or below minimum stock");
        }
        auditService.record("INVENTORY_TRANSACTION", "SparePart", part.getId(), type + " " + q + " of " + part.getPartNumber());
        return mapTransaction(tx);
    }

    // ---------- Purchase requests ----------
    @Transactional(readOnly = true)
    public List<PurchaseRequestDto> listPurchaseRequests() {
        return purchaseRequestRepository.findByOrganizationIdOrderByCreatedAtDesc(SecurityUtils.orgId())
                .stream().map(this::mapPurchase).toList();
    }

    @Transactional
    public PurchaseRequestDto createPurchaseRequest(PurchaseRequestCreate request) {
        SparePart part = loadPart(request.partId());
        PurchaseRequest pr = new PurchaseRequest();
        pr.setOrganization(part.getOrganization());
        pr.setPart(part);
        pr.setQuantity(request.quantity());
        pr.setReason(request.reason());
        pr.setRequestedBy(userRepository.findByUsername(SecurityUtils.username()).orElse(null));
        purchaseRequestRepository.save(pr);
        auditService.record("PURCHASE_REQUEST_CREATE", "PurchaseRequest", pr.getId(), part.getPartNumber() + " x" + request.quantity());
        return mapPurchase(pr);
    }

    @Transactional
    public PurchaseRequestDto decidePurchaseRequest(Long id, String status) {
        PurchaseRequest pr = purchaseRequestRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Purchase request not found"));
        PurchaseRequestStatus decision = PurchaseRequestStatus.valueOf(status);
        if (pr.getStatus() == PurchaseRequestStatus.RECEIVED || pr.getStatus() == PurchaseRequestStatus.CANCELLED) {
            throw new IllegalStateException("This purchase request is already closed");
        }
        pr.setStatus(decision);
        if (decision == PurchaseRequestStatus.APPROVED) {
            pr.setApprovedBy(userRepository.findByUsername(SecurityUtils.username()).orElse(null));
            pr.setApprovedAt(LocalDateTime.now());
        }
        if (decision == PurchaseRequestStatus.RECEIVED) {
            SparePart part = pr.getPart();
            part.setQuantityOnHand(part.getQuantityOnHand() + pr.getQuantity());
            partRepository.save(part);
            InventoryTransaction tx = new InventoryTransaction();
            tx.setOrganization(part.getOrganization());
            tx.setPart(part);
            tx.setType(InventoryTransactionType.RECEIPT);
            tx.setQuantity(pr.getQuantity());
            tx.setUnitCost(part.getUnitCost());
            tx.setReference("PR-" + pr.getId());
            tx.setPerformedBy(userRepository.findByUsername(SecurityUtils.username()).orElse(null));
            transactionRepository.save(tx);
        }
        purchaseRequestRepository.save(pr);
        auditService.record("PURCHASE_REQUEST_DECISION", "PurchaseRequest", id, pr.getStatus().name());
        return mapPurchase(pr);
    }

    private Organization organization() {
        return organizationRepository.findById(SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
    }

    private SparePart loadPart(Long id) {
        return partRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Spare part not found"));
    }

    private Supplier loadSupplier(Long id) {
        return supplierRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Supplier not found"));
    }

    private int available(SparePart p) { return p.getQuantityOnHand() - p.getQuantityReserved(); }

    private SupplierDto mapSupplier(Supplier s) {
        return new SupplierDto(s.getId(), s.getName(), s.getContactName(), s.getEmail(), s.getPhone(), s.getCountry(), s.isActive());
    }

    private SparePartDto mapPart(SparePart p) {
        return new SparePartDto(p.getId(), p.getPartNumber(), p.getName(), p.getDescription(), p.getCategory().name(),
                p.getCompatibleModel(), p.getSupplier() == null ? null : p.getSupplier().getId(),
                p.getSupplier() == null ? null : p.getSupplier().getName(),
                p.getQuantityOnHand(), p.getQuantityReserved(), available(p), p.getMinimumStock(),
                p.getUnitCost(), p.getLocation(), p.getStatus().name(), available(p) <= p.getMinimumStock());
    }

    private InventoryTransactionDto mapTransaction(InventoryTransaction t) {
        return new InventoryTransactionDto(t.getId(), t.getPart().getId(), t.getPart().getPartNumber(),
                t.getType().name(), t.getQuantity(), t.getUnitCost(), t.getReference(),
                t.getWorkOrder() == null ? null : t.getWorkOrder().getId(),
                t.getPerformedBy() == null ? null : t.getPerformedBy().getFullName(),
                t.getNotes(), t.getCreatedAt());
    }

    private PurchaseRequestDto mapPurchase(PurchaseRequest p) {
        return new PurchaseRequestDto(p.getId(), p.getPart().getId(), p.getPart().getPartNumber(), p.getPart().getName(),
                p.getQuantity(), p.getStatus().name(), p.getReason(),
                p.getRequestedBy() == null ? null : p.getRequestedBy().getFullName(),
                p.getApprovedBy() == null ? null : p.getApprovedBy().getFullName(),
                p.getCreatedAt(), p.getApprovedAt());
    }
}
