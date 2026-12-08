package com.aeromaint.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "organizations")
public class Organization extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    private String country;

    @Column(nullable = false)
    private boolean active = true;
}
