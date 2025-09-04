// src/main/java/com/gaurav/warmAdDeliver/model/BucketCandidate.java
package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bucket_candidate")
@Data @NoArgsConstructor @AllArgsConstructor
public class BucketCandidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private int campaignId;
    private long bidCents;
    private long remainingCents;

    @Column(nullable = false)
    private Integer rank;
    // add any other fields you map in JdbcTemplate extractor
}