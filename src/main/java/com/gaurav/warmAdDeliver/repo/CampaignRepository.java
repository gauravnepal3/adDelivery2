package com.gaurav.warmAdDeliver.repo;

import com.gaurav.warmAdDeliver.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignRepository extends JpaRepository<Campaign,Integer> {
}
