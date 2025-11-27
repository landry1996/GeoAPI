package com.example.geoapi.domain;

import jakarta.persistence.*;
import org.locationtech.jts.geom.MultiPolygon;

@Entity
@Table(name="countries", indexes = {
        @Index(name="uk_country_iso2", columnList = "iso2", unique = true),
        @Index(name="uk_country_iso3", columnList = "iso3", unique = true)
})
public class Country {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=2) private String iso2;
    @Column(nullable=false, length=3) private String iso3;
    @Column(nullable=false) private String name;
    private String officialName;
    private String capital;

    // demographics & area
    private Long population;
    private Double areaSqKm;

    // economy
    private String currencyCode;
    private String currencyName;
    private String currencySymbol;
    private String callingCode;

    // world region
    private String regionGlobal;
    private String subRegionGlobal;

    private String flagSvgUrl;

    // geometric boundary (simplified MultiPolygon)
    @Column(columnDefinition = "geometry(MultiPolygon,4326)")
    private MultiPolygon boundary;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIso2() { return iso2; }
    public void setIso2(String iso2) { this.iso2 = iso2; }
    public String getIso3() { return iso3; }
    public void setIso3(String iso3) { this.iso3 = iso3; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOfficialName() { return officialName; }
    public void setOfficialName(String officialName) { this.officialName = officialName; }
    public String getCapital() { return capital; }
    public void setCapital(String capital) { this.capital = capital; }
    public Long getPopulation() { return population; }
    public void setPopulation(Long population) { this.population = population; }
    public Double getAreaSqKm() { return areaSqKm; }
    public void setAreaSqKm(Double areaSqKm) { this.areaSqKm = areaSqKm; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public String getCurrencyName() { return currencyName; }
    public void setCurrencyName(String currencyName) { this.currencyName = currencyName; }
    public String getCurrencySymbol() { return currencySymbol; }
    public void setCurrencySymbol(String currencySymbol) { this.currencySymbol = currencySymbol; }
    public String getCallingCode() { return callingCode; }
    public void setCallingCode(String callingCode) { this.callingCode = callingCode; }
    public String getRegionGlobal() { return regionGlobal; }
    public void setRegionGlobal(String regionGlobal) { this.regionGlobal = regionGlobal; }
    public String getSubRegionGlobal() { return subRegionGlobal; }
    public void setSubRegionGlobal(String subRegionGlobal) { this.subRegionGlobal = subRegionGlobal; }
    public String getFlagSvgUrl() { return flagSvgUrl; }
    public void setFlagSvgUrl(String flagSvgUrl) { this.flagSvgUrl = flagSvgUrl; }
    public MultiPolygon getBoundary() { return boundary; }
    public void setBoundary(MultiPolygon boundary) { this.boundary = boundary; }
}