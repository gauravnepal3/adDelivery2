package com.gaurav.warmAdDeliver.repo;

import com.gaurav.warmAdDeliver.entity.CampaignDomainAllow;
import com.gaurav.warmAdDeliver.entity.CampaignDomainAllowId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignDomainAllowRepository extends JpaRepository<CampaignDomainAllow, CampaignDomainAllowId> {}