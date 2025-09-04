package com.gaurav.warmAdDeliver.repo.dim;

import com.gaurav.warmAdDeliver.entity.dim.Browser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BrowserRepository extends JpaRepository<Browser,Integer> {
    Optional<Browser> findByCode(String code);
}
