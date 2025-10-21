package com.example.LANDMAP.controller;

import com.example.LANDMAP.entity.Property;
import com.example.LANDMAP.entity.PropertyImage;
import com.example.LANDMAP.entity.Contact;
import com.example.LANDMAP.service.PropertyService;
import com.example.LANDMAP.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/properties")
@RequiredArgsConstructor
public class PropertyController {
    
    private final PropertyService propertyService;
    private final ContactService contactService;

    @GetMapping
    public String listProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Property.ListingType listingType,
            @RequestParam(required = false) Property.PropertyType propertyType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer bedrooms,
            @RequestParam(required = false) Integer bathrooms,
            @RequestParam(required = false) Integer minSquareFeet,
            @RequestParam(required = false) Integer maxSquareFeet,
            Model model) {
        
        Page<Property> properties;
        
        // If any search parameters are provided, use search
        if (keyword != null || city != null || listingType != null || propertyType != null ||
            minPrice != null || maxPrice != null || bedrooms != null || bathrooms != null ||
            minSquareFeet != null || maxSquareFeet != null) {
            
            properties = propertyService.searchProperties(
                    keyword, city, listingType, propertyType,
                    minPrice, maxPrice, bedrooms, bathrooms,
                    minSquareFeet, maxSquareFeet, page, size);
        } else {
            properties = propertyService.getAllProperties(page, size);
        }
        
        model.addAttribute("properties", properties.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", properties.getTotalPages());
        model.addAttribute("totalElements", properties.getTotalElements());
        
        // Add search parameters back to model for form state
        model.addAttribute("keyword", keyword);
        model.addAttribute("city", city);
        model.addAttribute("listingType", listingType);
        model.addAttribute("propertyType", propertyType);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("bedrooms", bedrooms);
        model.addAttribute("bathrooms", bathrooms);
        model.addAttribute("minSquareFeet", minSquareFeet);
        model.addAttribute("maxSquareFeet", maxSquareFeet);
        
        return "listing-half-map-grid";
    }

    @GetMapping("/half-map")
    public String listPropertiesHalfMap(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Property.ListingType listingType,
            @RequestParam(required = false) Property.PropertyType propertyType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer bedrooms,
            @RequestParam(required = false) Integer bathrooms,
            @RequestParam(required = false) Integer minSquareFeet,
            @RequestParam(required = false) Integer maxSquareFeet,
            Model model) {
        
        Page<Property> properties;
        
        // If any search parameters are provided, use search
        if (keyword != null || city != null || listingType != null || propertyType != null ||
            minPrice != null || maxPrice != null || bedrooms != null || bathrooms != null ||
            minSquareFeet != null || maxSquareFeet != null) {
            
            properties = propertyService.searchProperties(
                    keyword, city, listingType, propertyType,
                    minPrice, maxPrice, bedrooms, bathrooms,
                    minSquareFeet, maxSquareFeet, page, size);
        } else {
            properties = propertyService.getAllProperties(page, size);
        }
        
        model.addAttribute("properties", properties.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", properties.getTotalPages());
        model.addAttribute("totalElements", properties.getTotalElements());
        
        // Add search parameters back to model for form state
        model.addAttribute("keyword", keyword);
        model.addAttribute("city", city);
        model.addAttribute("listingType", listingType);
        model.addAttribute("propertyType", propertyType);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("bedrooms", bedrooms);
        model.addAttribute("bathrooms", bathrooms);
        model.addAttribute("minSquareFeet", minSquareFeet);
        model.addAttribute("maxSquareFeet", maxSquareFeet);
        
        // Add dropdown options for filters
        model.addAttribute("cities", propertyService.getAllCities());
        model.addAttribute("states", propertyService.getAllStates());
        model.addAttribute("propertyTypes", Property.PropertyType.values());
        model.addAttribute("listingTypes", Property.ListingType.values());
        
        return "listing-half-map-grid";
    }

    @GetMapping("/for-rent")
    public String forRentProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        
        Page<Property> properties = propertyService.getPropertiesByListingType(
                Property.ListingType.FOR_RENT, page, size);
        
        model.addAttribute("properties", properties);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", properties.getTotalPages());
        model.addAttribute("listingType", Property.ListingType.FOR_RENT);
        model.addAttribute("pageTitle", "Properties for Rent");
        
        return "listing-half-map-grid";
    }

    @GetMapping("/for-sale")
    public String forSaleProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        
        Page<Property> properties = propertyService.getPropertiesByListingType(
                Property.ListingType.FOR_SALE, page, size);
        
        model.addAttribute("properties", properties);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", properties.getTotalPages());
        model.addAttribute("listingType", Property.ListingType.FOR_SALE);
        model.addAttribute("pageTitle", "Properties for Sale");
        
        return "listing-half-map-grid";
    }

    @GetMapping("/{id}")
    public String propertyDetails(@PathVariable Long id, Model model) {
        Optional<Property> propertyOpt = propertyService.findById(id);
        
        if (propertyOpt.isEmpty()) {
            return "redirect:/properties";
        }
        
        Property property = propertyOpt.get();
        List<PropertyImage> images = propertyService.getPropertyImages(id);
        
        model.addAttribute("property", property);
        model.addAttribute("images", images);
        model.addAttribute("contact", new Contact()); // For contact form
        
        // Get similar properties (same type and city, excluding current property)
        Page<Property> similarProperties = propertyService.searchProperties(
                null, property.getCity(), property.getListingType(), property.getPropertyType(),
                null, null, null, null, null, null, 0, 4);
        
        List<Property> similar = similarProperties.getContent().stream()
                .filter(p -> !p.getId().equals(id))
                .limit(3)
                .toList();
        
        model.addAttribute("similarProperties", similar);
        
        return "property-details";
    }

    @PostMapping("/{id}/contact")
    public String submitContact(
            @PathVariable Long id,
            @ModelAttribute Contact contact,
            Model model) {
        
        Optional<Property> propertyOpt = propertyService.findById(id);
        if (propertyOpt.isEmpty()) {
            return "redirect:/properties";
        }
        
        contact.setProperty(propertyOpt.get());
        contact.setType(Contact.ContactType.INQUIRY);
        contactService.saveContact(contact);
        
        model.addAttribute("message", "Your inquiry has been sent successfully!");
        return "redirect:/properties/" + id + "?success=true";
    }
}
