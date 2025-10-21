package com.example.LANDMAP.repository;

import com.example.LANDMAP.entity.Property;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    
    // Find properties by listing type
    Page<Property> findByListingTypeAndAvailableTrue(Property.ListingType listingType, Pageable pageable);
    
    // Find featured properties
    Page<Property> findByFeaturedTrueAndAvailableTrue(Pageable pageable);
    
    // Find properties by city
    Page<Property> findByCityContainingIgnoreCaseAndAvailableTrue(String city, Pageable pageable);
    
    // Find properties by price range
    Page<Property> findByPriceBetweenAndAvailableTrue(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    
    // Find properties by bedrooms
    Page<Property> findByBedroomsAndAvailableTrue(Integer bedrooms, Pageable pageable);
    
    // Complex search query
    @Query("SELECT p FROM Property p WHERE " +
           "(:keyword IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:city IS NULL OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:listingType IS NULL OR p.listingType = :listingType) AND " +
           "(:propertyType IS NULL OR p.propertyType = :propertyType) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:bedrooms IS NULL OR p.bedrooms >= :bedrooms) AND " +
           "(:bathrooms IS NULL OR p.bathrooms >= :bathrooms) AND " +
           "(:minSquareFeet IS NULL OR p.squareFeet >= :minSquareFeet) AND " +
           "(:maxSquareFeet IS NULL OR p.squareFeet <= :maxSquareFeet) AND " +
           "p.available = true")
    Page<Property> searchProperties(
        @Param("keyword") String keyword,
        @Param("city") String city,
        @Param("listingType") Property.ListingType listingType,
        @Param("propertyType") Property.PropertyType propertyType,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("bedrooms") Integer bedrooms,
        @Param("bathrooms") Integer bathrooms,
        @Param("minSquareFeet") Integer minSquareFeet,
        @Param("maxSquareFeet") Integer maxSquareFeet,
        Pageable pageable
    );
    
    // Find recent properties
    @Query("SELECT p FROM Property p WHERE p.available = true ORDER BY p.createdAt DESC")
    List<Property> findRecentProperties(Pageable pageable);
    
    // Find by listing type and property type
    Page<Property> findByListingTypeAndPropertyTypeAndAvailableTrue(
        Property.ListingType listingType, 
        Property.PropertyType propertyType, 
        Pageable pageable
    );
    
    // Find by property type
    Page<Property> findByPropertyTypeAndAvailableTrue(Property.PropertyType propertyType, Pageable pageable);
    
    // Find all available
    Page<Property> findByAvailableTrue(Pageable pageable);
}
