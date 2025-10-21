package com.example.LANDMAP.service;

import com.example.LANDMAP.entity.Property;
import com.example.LANDMAP.entity.PropertyImage;
import com.example.LANDMAP.repository.PropertyRepository;
import com.example.LANDMAP.repository.PropertyImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PropertyService {
    
    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;

    public Property saveProperty(Property property) {
        property.setCreatedAt(LocalDateTime.now());
        property.setUpdatedAt(LocalDateTime.now());
        return propertyRepository.save(property);
    }

    public Property updateProperty(Property property) {
        property.setUpdatedAt(LocalDateTime.now());
        return propertyRepository.save(property);
    }

    public Optional<Property> findById(Long id) {
        return propertyRepository.findById(id);
    }

    public Page<Property> getAllProperties(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return propertyRepository.findAll(pageable);
    }

    public Page<Property> getPropertiesByListingType(Property.ListingType listingType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return propertyRepository.findByListingTypeAndAvailableTrue(listingType, pageable);
    }

    public Page<Property> getFeaturedProperties(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return propertyRepository.findByFeaturedTrueAndAvailableTrue(pageable);
    }

    public List<Property> getRecentProperties(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return propertyRepository.findRecentProperties(pageable);
    }

    public Page<Property> searchProperties(
            String keyword,
            String city,
            Property.ListingType listingType,
            Property.PropertyType propertyType,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer bedrooms,
            Integer bathrooms,
            Integer minSquareFeet,
            Integer maxSquareFeet,
            int page,
            int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        return propertyRepository.searchProperties(
                keyword, city, listingType, propertyType,
                minPrice, maxPrice, bedrooms, bathrooms,
                minSquareFeet, maxSquareFeet, pageable
        );
    }

    public void deleteProperty(Long id) {
        propertyRepository.deleteById(id);
    }

    public List<PropertyImage> getPropertyImages(Long propertyId) {
        return propertyImageRepository.findByPropertyIdOrderByDisplayOrder(propertyId);
    }

    public Optional<PropertyImage> getMainPropertyImage(Long propertyId) {
        return propertyImageRepository.findByPropertyIdAndMainTrue(propertyId);
    }

    public PropertyImage savePropertyImage(PropertyImage image) {
        return propertyImageRepository.save(image);
    }

    public void deletePropertyImage(Long imageId) {
        propertyImageRepository.deleteById(imageId);
    }

    // Utility methods for form data
    public List<String> getAllCities() {
        return propertyRepository.findAll()
                .stream()
                .map(Property::getCity)
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> getAllStates() {
        return propertyRepository.findAll()
                .stream()
                .map(Property::getState)
                .distinct()
                .sorted()
                .toList();
    }
}
