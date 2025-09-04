package com.gaurav.warmAdDeliver.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class CampaignDomainBlockId implements Serializable {
    private Integer campaignId;
    private String domain;
}