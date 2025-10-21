package com.example.LANDMAP.repository;

import com.example.LANDMAP.entity.PropertyImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {
    List<PropertyImage> findByPropertyIdOrderByDisplayOrder(Long propertyId);
    Optional<PropertyImage> findByPropertyIdAndMainTrue(Long propertyId);
}
