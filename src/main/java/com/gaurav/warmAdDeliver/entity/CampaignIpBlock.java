package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "campaign_ip_block")
@Data
@NoArgsConstructor
public class CampaignIpBlock {

    @EmbeddedId
    private CampaignIpBlockId id;

    @MapsId("campaignId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    public CampaignIpBlock(Campaign campaign, String ip) {
        this.campaign = campaign;
        this.id = new CampaignIpBlockId(campaign.getId(), ip);
    }
}