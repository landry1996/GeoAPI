package com.example.geoapi.domain;

import jakarta.persistence.*;
import org.locationtech.jts.geom.MultiPolygon;

@Entity
@Table(name="regions", indexes = {
        @Index(name="idx_region_country", columnList = "country_id")
})
public class Region {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="country_id", nullable=false)
    private Country country;

    @Column(nullable=false) private String code;
    @Column(nullable=false) private String name;

    @Column(columnDefinition = "geometry(MultiPolygon,4326)")
    private MultiPolygon boundary;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public MultiPolygon getBoundary() { return boundary; }
    public void setBoundary(MultiPolygon boundary) { this.boundary = boundary; }
}