package com.gaurav.warmAdDeliver.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "campaign_domain_block")
@Data
@NoArgsConstructor
public class CampaignDomainBlock {

    @EmbeddedId
    private CampaignDomainBlockId id;

    @MapsId("campaignId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    public CampaignDomainBlock(Campaign campaign, String domain) {
        this.campaign = campaign;
        this.id = new CampaignDomainBlockId(campaign.getId(), domain.toLowerCase());
    }
}
