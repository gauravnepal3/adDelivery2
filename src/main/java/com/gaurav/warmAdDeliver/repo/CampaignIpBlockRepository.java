package com.gaurav.warmAdDeliver.repo;

import com.gaurav.warmAdDeliver.entity.CampaignIpBlock;
import com.gaurav.warmAdDeliver.entity.CampaignIpBlockId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignIpBlockRepository extends JpaRepository<CampaignIpBlock, CampaignIpBlockId> {}