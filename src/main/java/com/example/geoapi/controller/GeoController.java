package com.example.geoapi.controller;

import com.example.geoapi.dto.CityLiteDto;
import com.example.geoapi.dto.CountryDetailsDto;
import com.example.geoapi.dto.MonumentDto;
import com.example.geoapi.dto.RiverDto;
import com.example.geoapi.service.GeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GeoController {

    private final GeoService service;

    @GetMapping("/countries")
    public Page<CountryDetailsDto> countries(@RequestParam(required = false) String q,
                                             @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return service.listCountries(q, pageable);
    }

    @GetMapping("/countries/{code}")
    public CountryDetailsDto details(@PathVariable String code) {
        return service.getCountryDetails(code);
    }

    @GetMapping("/countries/{code}/cities/near")
    public List<CityLiteDto> citiesNear(@PathVariable String code,
                                        @RequestParam double lat,
                                        @RequestParam double lng,
                                        @RequestParam double radiusKm) {
        // GeoService.citiesNear(iso2, lat, lng, radiusKm)
        return service.citiesNear(code, lat, lng, radiusKm);
    }

    // Petit DTO pour le body: { "wkt": "POLYGON((...))" }
    public record PolygonReq(String wkt) {}

    @PostMapping("/countries/{code}/monuments/in-polygon")
    public List<MonumentDto> monumentsInPolygon(@PathVariable String code,
                                                @RequestBody PolygonReq req) {
        return service.monumentsInPolygon(code, req.wkt());
    }

    @GetMapping("/countries/{code}/rivers")
    public List<RiverDto> riversInBbox(@PathVariable String code,
                                       @RequestParam double minLng,
                                       @RequestParam double minLat,
                                       @RequestParam double maxLng,
                                       @RequestParam double maxLat) {
        return service.riversInBbox(code, minLng, minLat, maxLng, maxLat);
    }
}
