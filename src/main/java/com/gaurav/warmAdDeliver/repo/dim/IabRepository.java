package com.gaurav.warmAdDeliver.repo.dim;

import com.gaurav.warmAdDeliver.entity.dim.Iab;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IabRepository extends JpaRepository<Iab,Integer> {
    Optional<Iab> findByCode(String code);
}
