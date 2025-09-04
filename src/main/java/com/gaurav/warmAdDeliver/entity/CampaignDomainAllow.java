package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "campaign_domain_allow")
@Data
@NoArgsConstructor
public class CampaignDomainAllow {

    @EmbeddedId
    private CampaignDomainAllowId id;

    @MapsId("campaignId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    public CampaignDomainAllow(Campaign campaign, String domain) {
        this.campaign = campaign;
        this.id = new CampaignDomainAllowId(campaign.getId(), domain.toLowerCase());
    }
}