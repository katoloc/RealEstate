package com.example.LANDMAP.config;

import com.example.LANDMAP.entity.Property;
import com.example.LANDMAP.entity.PropertyImage;
import com.example.LANDMAP.entity.User;
import com.example.LANDMAP.service.PropertyService;
import com.example.LANDMAP.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    
    private final UserService userService;
    private final PropertyService propertyService;

    @Bean
    CommandLineRunner initDatabase() {
        return args -> {
            // Create admin user if not exists
            if (!userService.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@landmap.com");
                admin.setPassword("admin123");
                admin.setFullName("Administrator");
                admin.setRole(User.Role.ADMIN);
                userService.registerUser(admin);
            }

            // Create agent user if not exists
            if (!userService.existsByUsername("agent1")) {
                User agent = new User();
                agent.setUsername("agent1");
                agent.setEmail("agent@landmap.com");
                agent.setPassword("agent123");
                agent.setFullName("John Smith");
                agent.setPhoneNumber("+1-555-0123");
                agent.setRole(User.Role.AGENT);
                userService.registerUser(agent);
            }

            // Check if we already have properties
            if (propertyService.getAllProperties(0, 1).getTotalElements() == 0) {
                createSampleProperties();
            }
        };
    }

    private void createSampleProperties() {
        User agent = userService.findByUsername("agent1").orElse(null);
        if (agent == null) return;

        // Sample properties
        List<Property> sampleProperties = Arrays.asList(
            createProperty(
                "Luxury Oceanfront Villa",
                "This stunning oceanfront villa offers breathtaking views and modern amenities. Features include a private pool, gourmet kitchen, and spacious living areas perfect for entertaining.",
                new BigDecimal("25000"),
                Property.ListingType.FOR_SALE,
                Property.PropertyType.VILLA,
                "123 Ocean Drive, Malibu, CA 90265",
                "Malibu", "California", "90265",
                5, 4, 2, 4500, "0.5 acres", 2020,
                "Swimming Pool,Ocean View,Gourmet Kitchen,Fireplace,Private Beach Access,Garage,Garden",
                true, agent,
                34.0259, -118.7798 // Malibu coordinates
            ),
            createProperty(
                "Modern Downtown Apartment",
                "Stylish 2-bedroom apartment in the heart of downtown. Walking distance to restaurants, shopping, and public transportation.",
                new BigDecimal("3500"),
                Property.ListingType.FOR_RENT,
                Property.PropertyType.APARTMENT,
                "456 City Center Blvd, Los Angeles, CA 90013",
                "Los Angeles", "California", "90013",
                2, 2, 1, 1200, null, 2018,
                "City View,Balcony,Gym,Concierge,Parking,Pet Friendly",
                false, agent,
                34.0522, -118.2437 // Downtown LA coordinates
            ),
            createProperty(
                "Charming Family Home",
                "Beautiful family home in quiet neighborhood. Perfect for families with children. Features a large backyard and updated kitchen.",
                new BigDecimal("7500"),
                Property.ListingType.FOR_SALE,
                Property.PropertyType.HOUSE,
                "789 Maple Street, Austin, TX 78704",
                "Austin", "Texas", "78704",
                4, 3, 2, 2200, "0.25 acres", 2015,
                "Updated Kitchen,Large Backyard,Fireplace,Hardwood Floors,Garage,Storage",
                false, agent,
                30.2672, -97.7431 // Austin coordinates
            ),
            createProperty(
                "Executive Condo",
                "Luxury condominium with panoramic city views. High-end finishes throughout and access to building amenities.",
                new BigDecimal("4200"),
                Property.ListingType.FOR_RENT,
                Property.PropertyType.CONDO,
                "321 High Rise Ave, Miami, FL 33131",
                "Miami", "Florida", "33131",
                3, 2, 1, 1800, null, 2019,
                "City View,Balcony,Pool,Gym,Concierge,Valet Parking",
                true, agent,
                25.7617, -80.1918 // Miami coordinates
            ),
            createProperty(
                "Cozy Townhouse",
                "Recently renovated townhouse with modern amenities. Great location near schools and parks.",
                new BigDecimal("2800"),
                Property.ListingType.FOR_RENT,
                Property.PropertyType.TOWNHOUSE,
                "654 Park Lane, Seattle, WA 98102",
                "Seattle", "Washington", "98102",
                3, 2, 1, 1500, null, 2017,
                "Renovated,Near Parks,Parking,Storage,Patio",
                false, agent,
                47.6062, -122.3321 // Seattle coordinates
            ),
            createProperty(
                "Prime Commercial Land",
                "Excellent commercial development opportunity in growing business district. Zoned for mixed-use development.",
                new BigDecimal("12000"),
                Property.ListingType.FOR_SALE,
                Property.PropertyType.LAND,
                "999 Business Pkwy, Phoenix, AZ 85001",
                "Phoenix", "Arizona", "85001",
                null, null, null, null, "2.5 acres", null,
                "Commercial Zoning,Prime Location,Development Ready",
                false, agent,
                33.4484, -112.0740 // Phoenix coordinates
            )
        );

        for (Property property : sampleProperties) {
            Property savedProperty = propertyService.saveProperty(property);
            
            // Add specific images for each property
            addSpecificImages(savedProperty);
        }
    }

    private Property createProperty(String title, String description, BigDecimal price,
                                  Property.ListingType listingType, Property.PropertyType propertyType,
                                  String address, String city, String state, String zipCode,
                                  Integer bedrooms, Integer bathrooms, Integer garages,
                                  Integer squareFeet, String lotSize, Integer yearBuilt,
                                  String amenities, boolean featured, User owner,
                                  Double latitude, Double longitude) {
        Property property = new Property();
        property.setTitle(title);
        property.setDescription(description);
        property.setPrice(price);
        property.setListingType(listingType);
        property.setPropertyType(propertyType);
        property.setAddress(address);
        property.setCity(city);
        property.setState(state);
        property.setZipCode(zipCode);
        property.setBedrooms(bedrooms);
        property.setBathrooms(bathrooms);
        property.setGarages(garages);
        property.setSquareFeet(squareFeet);
        property.setLotSize(lotSize);
        property.setYearBuilt(yearBuilt);
        property.setAmenities(amenities);
        property.setFeatured(featured);
        property.setOwner(owner);
        property.setAvailable(true);
        property.setLatitude(latitude);
        property.setLongitude(longitude);
        return property;
    }

    private void addSpecificImages(Property property) {
        List<String> imageUrls = null;
        
        // Assign specific images based on property title
        switch (property.getTitle()) {
            case "Luxury Oceanfront Villa":
                imageUrls = Arrays.asList(
                    "/assets/images/home/home-9.jpg",
                    "/assets/images/home/home-9.1.jpg",
                    "/assets/images/home/home-9.2.jpg"
                );
                break;
            case "Modern Downtown Apartment":
                imageUrls = Arrays.asList(
                    "/assets/images/home/home-4.jpg",
                    "/assets/images/home/home-4.1.jpg",
                    "/assets/images/home/home-4.2.jpg"
                );
                break;
            case "Charming Family Home":
                imageUrls = Arrays.asList(
                    "/assets/images/home/home-2.jpg",
                    "/assets/images/home/home-2.1.jpg",
                    "/assets/images/home/home-2.2.jpg"
                );
                break;
            case "Executive Condo":
                imageUrls = Arrays.asList(
                    "/assets/images/home/home-7.jpg",
                    "/assets/images/home/home-7.1.jpg",
                    "/assets/images/home/home-7.2.jpg"
                );
                break;
            case "Cozy Townhouse":
                imageUrls = Arrays.asList(
                    "/assets/images/home/home-6.jpg",
                    "/assets/images/home/home-6.1.jpg",
                    "/assets/images/home/home-6.2.jpg"
                );
                break;
            case "Prime Commercial Land":
                imageUrls = Arrays.asList(
                    "/assets/images/home/home-10.jpg",
                    "/assets/images/home/home-10.1.jpg",
                    "/assets/images/home/home-10.2.jpg"
                );
                break;
            default:
                // Fallback images
                imageUrls = Arrays.asList(
                    "/assets/images/home/home-1.jpg",
                    "/assets/images/home/home-1.jpg",
                    "/assets/images/home/home-1.jpg"
                );
        }

        for (int i = 0; i < imageUrls.size(); i++) {
            PropertyImage image = new PropertyImage();
            image.setImageUrl(imageUrls.get(i));
            image.setAltText(property.getTitle() + " - Image " + (i + 1));
            image.setMain(i == 0); // First image is main
            image.setDisplayOrder(i);
            image.setProperty(property);
            propertyService.savePropertyImage(image);
        }
    }
}
