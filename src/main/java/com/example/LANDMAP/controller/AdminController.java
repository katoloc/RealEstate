package com.example.LANDMAP.controller;

import com.example.LANDMAP.entity.Property;
import com.example.LANDMAP.entity.Contact;
import com.example.LANDMAP.service.PropertyService;
import com.example.LANDMAP.service.UserService;
import com.example.LANDMAP.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    private final PropertyService propertyService;
    private final UserService userService;
    private final ContactService contactService;

    @GetMapping
    public String adminDashboard(Model model) {
        // Get statistics
        Page<Property> allProperties = propertyService.getAllProperties(0, 10);
        Page<Contact> unreadContacts = contactService.getUnreadContacts(0, 5);
        
        model.addAttribute("totalProperties", allProperties.getTotalElements());
        model.addAttribute("recentProperties", allProperties.getContent());
        model.addAttribute("unreadContacts", unreadContacts.getContent());
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        
        return "admin/dashboard";
    }

    @GetMapping("/properties")
    public String manageProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        Page<Property> properties = propertyService.getAllProperties(page, size);
        model.addAttribute("properties", properties);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", properties.getTotalPages());
        
        return "admin/properties";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @GetMapping("/contacts")
    public String manageContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        Page<Contact> contacts = contactService.getAllContacts(page, size);
        model.addAttribute("contacts", contacts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", contacts.getTotalPages());
        
        return "admin/contacts";
    }

    @PostMapping("/contacts/{id}/mark-read")
    public String markContactAsRead(@PathVariable Long id) {
        contactService.markAsRead(id);
        return "redirect:/admin/contacts";
    }

    @PostMapping("/properties/{id}/toggle-featured")
    public String toggleFeatured(@PathVariable Long id) {
        propertyService.findById(id).ifPresent(property -> {
            property.setFeatured(!property.isFeatured());
            propertyService.updateProperty(property);
        });
        return "redirect:/admin/properties";
    }

    @PostMapping("/properties/{id}/delete")
    public String deleteProperty(@PathVariable Long id) {
        propertyService.deleteProperty(id);
        return "redirect:/admin/properties";
    }
}
