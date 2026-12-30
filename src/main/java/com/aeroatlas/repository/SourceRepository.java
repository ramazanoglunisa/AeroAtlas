package com.aeroatlas.repository;

import com.aeroatlas.entity.Source;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SourceRepository extends JpaRepository<Source, Integer> {

    Optional<Source> findBySourceUrl(String sourceUrl);

    boolean existsBySourceUrl(String sourceUrl);
}