package com.example.geoapi.domain;

import jakarta.persistence.*;
import org.locationtech.jts.geom.Point;

@Entity
@Table(name="cities", indexes = {
        @Index(name="idx_city_country", columnList = "country_id"),
        @Index(name="idx_city_name_country", columnList = "name,country_id")
})
public class City {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="country_id", nullable=false)
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="region_id")
    private Region region;

    @Column(nullable=false) private String name;
    private Long population;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point location;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }
    public Region getRegion() { return region; }
    public void setRegion(Region region) { this.region = region; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getPopulation() { return population; }
    public void setPopulation(Long population) { this.population = population; }
    public Point getLocation() { return location; }
    public void setLocation(Point location) { this.location = location; }
}