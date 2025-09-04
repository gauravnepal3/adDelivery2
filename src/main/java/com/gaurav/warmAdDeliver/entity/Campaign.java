package com.gaurav.warmAdDeliver.entity;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity @Table(name="campaign")
public class Campaign {
    @Id @Column(name="campaign_id")
    private Integer id;
    private String  deliveryLink;
    private BigDecimal totalBudget;
    private BigDecimal remainingBudget;
    private BigDecimal biddingRate;
}