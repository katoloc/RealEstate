package com.example.LANDMAP.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PropertySearchDto {
    private String keyword;
    private String city;
    private String listingType;
    private String propertyType;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer minSquareFeet;
    private Integer maxSquareFeet;
}
