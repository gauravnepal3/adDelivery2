package com.gaurav.warmAdDeliver.repo.dim;

import com.gaurav.warmAdDeliver.entity.dim.Os;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OsRepository extends JpaRepository<Os,Integer> {
    Optional<Os> findByCode(String code);
}