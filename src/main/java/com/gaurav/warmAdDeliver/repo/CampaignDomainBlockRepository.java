package com.gaurav.warmAdDeliver.repo;

import com.gaurav.warmAdDeliver.entity.CampaignDomainBlock;
import com.gaurav.warmAdDeliver.entity.CampaignDomainBlockId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignDomainBlockRepository extends JpaRepository<CampaignDomainBlock, CampaignDomainBlockId> {}
