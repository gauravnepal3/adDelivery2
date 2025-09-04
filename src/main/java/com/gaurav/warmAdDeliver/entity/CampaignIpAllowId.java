package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class CampaignIpAllowId implements Serializable {
    private Integer campaignId;
    private String ip;
}
