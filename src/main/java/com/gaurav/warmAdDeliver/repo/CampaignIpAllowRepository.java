package com.gaurav.warmAdDeliver.repo;


import com.gaurav.warmAdDeliver.entity.CampaignIpAllow;
import com.gaurav.warmAdDeliver.entity.CampaignIpAllowId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignIpAllowRepository extends JpaRepository<CampaignIpAllow, CampaignIpAllowId> {}
