package com.gaurav.warmAdDeliver.repo.dim;

import com.gaurav.warmAdDeliver.entity.dim.Language;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LanguageRepository extends JpaRepository<Language,Integer> {
    Optional<Language> findByCode(String code);
}
