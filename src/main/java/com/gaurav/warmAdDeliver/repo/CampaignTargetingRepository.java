package com.gaurav.warmAdDeliver.repo;


import com.gaurav.warmAdDeliver.entity.CampaignTargeting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CampaignTargetingRepository extends JpaRepository<CampaignTargeting, Integer> {

    @Query(value = """
    SELECT c.campaign_id, (c.bidding_rate*100)::int AS bid_cents
    FROM campaign c
    JOIN campaign_targeting t ON t.campaign_id = c.campaign_id
    WHERE c.remaining_budget > 0
      AND t.country_ids  @> ARRAY[:cid]::int[]
      AND t.language_ids @> ARRAY[:lid]::int[]
      AND t.device_ids   @> ARRAY[:did]::int[]
      AND t.os_ids       @> ARRAY[:oid]::int[]
      AND (t.browser_ids IS NULL OR cardinality(t.browser_ids)=0 OR t.browser_ids @> ARRAY[:br]::int[])
      AND (t.iab_ids     IS NULL OR cardinality(t.iab_ids)=0     OR t.iab_ids     @> ARRAY[:iab]::int[])
    ORDER BY c.bidding_rate DESC, c.campaign_id ASC
    LIMIT :limit
  """, nativeQuery = true)
    List<Object[]> shortlistByArrays(@Param("cid") int cid,
                                     @Param("lid") int lid,
                                     @Param("did") int did,
                                     @Param("oid") int oid,
                                     @Param("br") Integer br,      // nullable
                                     @Param("iab") Integer iab,    // nullable
                                     @Param("limit") int limit);
}