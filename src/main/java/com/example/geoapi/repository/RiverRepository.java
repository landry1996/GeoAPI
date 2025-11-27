package com.example.geoapi.repository;

import com.example.geoapi.domain.River;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface RiverRepository extends JpaRepository<River, Long> {
    @Query("""
        select r from River r where lower(r.country.iso2) = lower(:iso2)
    """)
    List<River> findByCountry(String iso2);
    @Query(value = """

        SELECT * FROM rivers r

        WHERE r.country_id = (SELECT id FROM countries WHERE lower(iso2)=lower(:iso2))

          AND r.path IS NOT NULL

          AND ST_Intersects(r.path, ST_MakeEnvelope(:minLng, :minLat, :maxLng, :maxLat, 4326))

    """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.River> findInBBox(String iso2, double minLng, double minLat, double maxLng, double maxLat);
    @Query(value = """

        SELECT r.* FROM rivers r

        JOIN countries c ON c.id = r.country_id

        WHERE lower(c.iso2) = lower(:iso2)

          AND ST_Intersects(r.path, ST_MakeEnvelope(:minLng,:minLat,:maxLng,:maxLat,4326))

        """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.River> findInBbox(String iso2, double minLng, double minLat, double maxLng, double maxLat);

}
