package com.example.geoapi.domain;

import jakarta.persistence.*;
import org.locationtech.jts.geom.Point;

@Entity
@Table(name="monuments", indexes = {
        @Index(name="idx_monument_country", columnList = "country_id")
})
public class Monument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="country_id", nullable=false)
    private Country country;

    @Column(nullable=false) private String name;
    private String type; // e.g., "UNESCO", "Historic", "Museum"
    private String wikiUrl;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point location;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getWikiUrl() { return wikiUrl; }
    public void setWikiUrl(String wikiUrl) { this.wikiUrl = wikiUrl; }
    public Point getLocation() { return location; }
    public void setLocation(Point location) { this.location = location; }
}