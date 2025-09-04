package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter; import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "campaign_targeting")
@Immutable
@Getter @Setter @NoArgsConstructor
public class CampaignTargeting {

    @Id
    @Column(name = "campaign_id", nullable = false)
    private Integer campaignId;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "country_ids",  columnDefinition = "integer[]", nullable = false)
    private Integer[] countryIds;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "language_ids", columnDefinition = "integer[]", nullable = false)
    private Integer[] languageIds;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "device_ids",   columnDefinition = "integer[]", nullable = false)
    private Integer[] deviceIds;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "os_ids",       columnDefinition = "integer[]", nullable = false)
    private Integer[] osIds;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "browser_ids",  columnDefinition = "integer[]")
    private Integer[] browserIds;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "iab_ids",      columnDefinition = "integer[]")
    private Integer[] iabIds;
}