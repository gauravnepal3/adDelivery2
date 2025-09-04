package com.gaurav.warmAdDeliver.entity.dim;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "dim_iab", indexes = @Index(name="ux_dim_iab_code", columnList="code", unique=true))
@org.hibernate.annotations.Immutable   // optional, if you don’t modify at runtime
public class Iab {
    @Id
    @Column(columnDefinition = "integer") // PK is int
    private Integer id;

    @Column(nullable=false, unique=true, length=32)
    private String code; // e.g., "Chrome"
}