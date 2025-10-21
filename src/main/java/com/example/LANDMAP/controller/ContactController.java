package com.example.LANDMAP.controller;

import com.example.LANDMAP.entity.Contact;
import com.example.LANDMAP.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {
    
    private final ContactService contactService;

    @GetMapping
    public String contactPage(Model model) {
        model.addAttribute("contact", new Contact());
        return "contacts";
    }

    @PostMapping
    public String submitContact(@ModelAttribute Contact contact, Model model) {
        try {
            contact.setType(Contact.ContactType.GENERAL);
            contactService.saveContact(contact);
            model.addAttribute("success", "Your message has been sent successfully!");
        } catch (Exception e) {
            model.addAttribute("error", "Failed to send message. Please try again.");
        }
        
        model.addAttribute("contact", new Contact()); // Reset form
        return "contacts";
    }
}
