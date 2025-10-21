package com.example.LANDMAP.controller;

import com.example.LANDMAP.entity.Property;
import com.example.LANDMAP.entity.User;
import com.example.LANDMAP.service.PropertyService;
import com.example.LANDMAP.service.UserService;
import com.example.LANDMAP.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final PropertyService propertyService;
    private final UserService userService;
    private final ContactService contactService;

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        User user = userOpt.get();
        
        // Get user's properties statistics
        // Note: You may need to add these methods to PropertyService
        model.addAttribute("user", user);
        model.addAttribute("totalProperties", 0); // TODO: implement
        model.addAttribute("activeProperties", 0); // TODO: implement
        model.addAttribute("pendingProperties", 0); // TODO: implement
        model.addAttribute("totalViews", 0); // TODO: implement
        
        return "dashboard/index";
    }

    @GetMapping("/properties")
    public String myProperties(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        User user = userOpt.get();
        
        // TODO: Add method to get properties by owner
        Page<Property> properties = propertyService.getAllProperties(page, size);
        
        model.addAttribute("user", user);
        model.addAttribute("properties", properties);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", properties.getTotalPages());
        
        return "dashboard/properties";
    }

    @GetMapping("/properties/add")
    public String addPropertyForm(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", userOpt.get());
        model.addAttribute("property", new Property());
        model.addAttribute("propertyTypes", Property.PropertyType.values());
        model.addAttribute("listingTypes", Property.ListingType.values());
        
        return "dashboard/add-property";
    }

    @PostMapping("/properties/add")
    public String addProperty(
            @ModelAttribute Property property,
            Authentication authentication,
            Model model) {
        
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        property.setOwner(userOpt.get());
        propertyService.saveProperty(property);
        
        return "redirect:/dashboard/properties?success=true";
    }

    @GetMapping("/messages")
    public String messages(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        // TODO: Get user's messages
        model.addAttribute("user", userOpt.get());
        
        return "dashboard/messages";
    }

    @GetMapping("/favorites")
    public String favorites(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        // TODO: Get user's favorite properties
        model.addAttribute("user", userOpt.get());
        
        return "dashboard/favorites";
    }

    @GetMapping("/reviews")
    public String reviews(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        // TODO: Get user's reviews
        model.addAttribute("user", userOpt.get());
        
        return "dashboard/reviews";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", userOpt.get());
        
        return "dashboard/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            @ModelAttribute User userUpdate,
            Authentication authentication,
            Model model) {
        
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }
        
        User user = userOpt.get();
        
        // Update user information (except password and username)
        user.setFullName(userUpdate.getFullName());
        user.setEmail(userUpdate.getEmail());
        user.setPhoneNumber(userUpdate.getPhoneNumber());
        user.setAddress(userUpdate.getAddress());
        
        userService.updateUser(user);
        
        model.addAttribute("user", user);
        model.addAttribute("success", "Profile updated successfully!");
        
        return "dashboard/profile";
    }
}
