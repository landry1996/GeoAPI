package com.example.geoapi.repository;

import com.example.geoapi.domain.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CityRepository extends JpaRepository<City, Long> {
    @Query("""
        select ci from City ci
        where lower(ci.country.iso2) = lower(:iso2)
          and (:q is null or :q = '' or lower(ci.name) like lower(concat('%', :q, '%')))
    """)
    Page<City> search(String iso2, String q, Pageable pageable);
    @Query(value = """

        SELECT * FROM cities ci

        WHERE ci.country_id = (SELECT id FROM countries WHERE lower(iso2)=lower(:iso2))

          AND ci.location IS NOT NULL

          AND ST_DWithin(ci.location::geography, ST_SetSRID(ST_Point(:lng,:lat),4326)::geography, :radiusMeters)

        ORDER BY ST_Distance(ci.location::geography, ST_SetSRID(ST_Point(:lng,:lat),4326)::geography)

        LIMIT :limit OFFSET :offset

    """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.City> findNear(String iso2, double lat, double lng, double radiusMeters, int limit, int offset);
    @Query(value = """

        SELECT * FROM cities ci
        JOIN countries c ON c.id = ci.country_id
        WHERE lower(c.iso2) = lower(:iso2)
          AND ST_DWithin(ci.location, ST_SetSRID(ST_Point(:lng,:lat),4326), :radiusKm * 1000)

        ORDER BY ST_Distance(ci.location, ST_SetSRID(ST_Point(:lng,:lat),4326)) ASC

        """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.City> searchNear(String iso2, double lat, double lng, double radiusKm);


    @Query(value = """

        SELECT * FROM cities ci

        JOIN countries c ON c.id = ci.country_id

        WHERE lower(c.iso2) = lower(:iso2)

          AND ci.fts @@ plainto_tsquery('simple', :q)

        ORDER BY ts_rank(ci.fts, plainto_tsquery('simple', :q)) DESC

        LIMIT :limit OFFSET :offset

        """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.City> fullText(String iso2, String q, int limit, int offset);

}
