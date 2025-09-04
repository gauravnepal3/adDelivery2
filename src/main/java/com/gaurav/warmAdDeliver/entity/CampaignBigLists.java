package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.*;

@Entity @Table(name="campaign_biglists")
public class CampaignBigLists {
    @Id private Integer campaignId;
    private Long allowIpListId;
    private Long blockIpListId;
    private Long allowDomainListId;
    private Long blockDomainListId;
}