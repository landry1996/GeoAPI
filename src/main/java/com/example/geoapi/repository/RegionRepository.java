package com.example.geoapi.repository;

import com.example.geoapi.domain.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegionRepository extends JpaRepository<Region, Long> {
    List<Region> findByCountryIso2IgnoreCase(String iso2);
}