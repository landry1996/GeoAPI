package com.example.geoapi.repository;

import com.example.geoapi.domain.Monument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MonumentRepository extends JpaRepository<Monument, Long> {
    @Query("""
        select m from Monument m where lower(m.country.iso2) = lower(:iso2)
    """)
    List<Monument> findByCountry(String iso2);
    @Query(value = """

        SELECT * FROM monuments m

        WHERE m.country_id = (SELECT id FROM countries WHERE lower(iso2)=lower(:iso2))

          AND m.location IS NOT NULL

          AND ST_Intersects(m.location, ST_GeomFromText(:wktPolygon, 4326))

    """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.Monument> findInPolygon(String iso2, String wktPolygon);
    @Query(value = """

        SELECT m.* FROM monuments m

        JOIN countries c ON c.id = m.country_id

        WHERE lower(c.iso2) = lower(:iso2)

          AND ST_Intersects(m.location, ST_GeomFromText(:wktPolygon, 4326))

        """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.Monument> searchInPolygon(String iso2, String wktPolygon);


    @Query(value = """

        SELECT m.* FROM monuments m

        JOIN countries c ON c.id = m.country_id

        WHERE lower(c.iso2) = lower(:iso2)

          AND m.fts @@ plainto_tsquery('simple', :q)

        ORDER BY ts_rank(m.fts, plainto_tsquery('simple', :q)) DESC

        LIMIT :limit OFFSET :offset

        """, nativeQuery = true)

    java.util.List<com.example.geoapi.domain.Monument> fullText(String iso2, String q, int limit, int offset);

}
