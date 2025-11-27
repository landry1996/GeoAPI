package com.example.geoapi.domain;

import jakarta.persistence.*;
import org.locationtech.jts.geom.LineString;

@Entity
@Table(name="rivers", indexes = {
        @Index(name="idx_river_country", columnList = "country_id")
})
public class River {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="country_id", nullable=false)
    private Country country;

    @Column(nullable=false) private String name;
    private Double lengthKm;

    @Column(columnDefinition = "geometry(LineString,4326)")
    private LineString path;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getLengthKm() { return lengthKm; }
    public void setLengthKm(Double lengthKm) { this.lengthKm = lengthKm; }
    public LineString getPath() { return path; }
    public void setPath(LineString path) { this.path = path; }
}