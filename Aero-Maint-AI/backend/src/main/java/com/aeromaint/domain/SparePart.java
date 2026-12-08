package com.aeromaint.domain;

import com.aeromaint.domain.Enums.ComponentCategory;
import com.aeromaint.domain.Enums.PartStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "spare_parts", indexes = {
        @Index(name = "idx_part_org", columnList = "organization_id"),
        @Index(name = "idx_part_number", columnList = "part_number")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_part_org_number", columnNames = {"organization_id", "part_number"})
})
public class SparePart extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "part_number", nullable = false, length = 80)
    private String partNumber;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 800)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ComponentCategory category;

    @Column(name = "compatible_model", length = 120)
    private String compatibleModel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "quantity_on_hand", nullable = false)
    private Integer quantityOnHand = 0;

    @Column(name = "quantity_reserved", nullable = false)
    private Integer quantityReserved = 0;

    @Column(name = "minimum_stock", nullable = false)
    private Integer minimumStock = 0;

    @Column(name = "unit_cost", precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(length = 80)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PartStatus status = PartStatus.ACTIVE;
}
