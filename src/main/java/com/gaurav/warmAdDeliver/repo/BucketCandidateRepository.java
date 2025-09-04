package com.gaurav.warmAdDeliver.repo;

import com.gaurav.warmAdDeliver.entity.BucketCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BucketCandidateRepository extends JpaRepository<BucketCandidate, Integer> {
    List<BucketCandidate> findTop32ByIdOrderByRankAsc(Integer id);
}