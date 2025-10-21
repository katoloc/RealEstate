package com.example.LANDMAP.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "listing_type")
    private ListingType listingType = ListingType.FOR_SALE;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type")
    private PropertyType propertyType;

    private String address;
    private String city;
    private String state;
    private String zipCode;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    private Integer bedrooms;
    private Integer bathrooms;
    private Integer garages;

    @Column(name = "square_feet")
    private Integer squareFeet;

    @Column(name = "lot_size")
    private String lotSize;

    @Column(name = "year_built")
    private Integer yearBuilt;

    // Amenities as comma-separated values or JSON
    @Column(columnDefinition = "TEXT")
    private String amenities;

    @Column(name = "is_featured")
    private boolean featured = false;

    @Column(name = "is_available")
    private boolean available = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PropertyImage> images;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Contact> contacts;

    public enum ListingType {
        FOR_SALE, FOR_RENT
    }

    public enum PropertyType {
        HOUSE, APARTMENT, CONDO, TOWNHOUSE, VILLA, LAND, COMMERCIAL
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper method to get main image URL
    public String getMainImageUrl() {
        if (images != null && !images.isEmpty()) {
            // Try to find main image first
            PropertyImage mainImage = images.stream()
                    .filter(PropertyImage::isMain)
                    .findFirst()
                    .orElse(images.get(0)); // fallback to first image
            return mainImage.getImageUrl();
        }
        return "home-1.jpg"; // default image
    }

}
