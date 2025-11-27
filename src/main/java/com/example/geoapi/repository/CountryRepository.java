package com.example.geoapi.repository;

import com.example.geoapi.domain.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CountryRepository extends JpaRepository<Country, Long> {
    Optional<Country> findByIso2IgnoreCase(String iso2);
    Optional<Country> findByIso3IgnoreCase(String iso3);

    @Query("select c from Country c where lower(c.name) like lower(concat('%', :q, '%'))")
    Page<Country> searchByName(String q, Pageable pageable);
}