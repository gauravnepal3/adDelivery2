package com.gaurav.warmAdDeliver.entity.dim;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "dim_device", indexes = @Index(name="ux_dim_device_code", columnList="code", unique=true))
@org.hibernate.annotations.Immutable   // optional, if you don’t modify at runtime
public class Device {
    @Id
    @Column(columnDefinition = "integer") // PK is int
    private Integer id;

    @Column(nullable=false, unique=true, length=32)
    private String code; // e.g., "Chrome"
}