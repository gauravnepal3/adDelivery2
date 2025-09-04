package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "campaign_ip_allow")
@Data
@NoArgsConstructor
public class CampaignIpAllow {

    @EmbeddedId
    private CampaignIpAllowId id;

    @MapsId("campaignId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    public CampaignIpAllow(Campaign campaign, String ip) {
        this.campaign = campaign;
        this.id = new CampaignIpAllowId(campaign.getId(), ip);
    }
}