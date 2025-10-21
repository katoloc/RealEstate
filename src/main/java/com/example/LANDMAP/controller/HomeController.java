package com.example.LANDMAP.controller;

import com.example.LANDMAP.entity.Property;
import com.example.LANDMAP.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {
    
    private final PropertyService propertyService;

    @GetMapping("/")
    public String home(Model model) {
        // Get featured properties for homepage
        Page<Property> featuredProperties = propertyService.getFeaturedProperties(0, 6);
        
        // Get recent properties
        List<Property> recentProperties = propertyService.getRecentProperties(8);
        
        // Get properties for rent (first 4)
        Page<Property> forRentProperties = propertyService.getPropertiesByListingType(
                Property.ListingType.FOR_RENT, 0, 4);
        
        // Get properties for sale (first 4)  
        Page<Property> forSaleProperties = propertyService.getPropertiesByListingType(
                Property.ListingType.FOR_SALE, 0, 4);

        model.addAttribute("featuredProperties", featuredProperties.getContent());
        model.addAttribute("recentProperties", recentProperties);
        model.addAttribute("forRentProperties", forRentProperties.getContent());
        model.addAttribute("forSaleProperties", forSaleProperties.getContent());
        
        // Add lists for dropdowns
        model.addAttribute("cities", propertyService.getAllCities());
        model.addAttribute("states", propertyService.getAllStates());
        model.addAttribute("propertyTypes", Property.PropertyType.values());
        model.addAttribute("listingTypes", Property.ListingType.values());

        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about-us";
    }


    @GetMapping("/blog")
    public String blog() {
        return "blog-grid";
    }

    @GetMapping("/pricing")
    public String pricing() {
        return "our-pricing";
    }

    @GetMapping("/faq")
    public String faq() {
        return "FAQs";
    }

    @GetMapping("/privacy")
    public String privacy() {
        return "privacy-policy";
    }
}
