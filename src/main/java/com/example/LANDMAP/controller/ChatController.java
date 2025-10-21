package com.example.LANDMAP.controller;

import com.example.LANDMAP.entity.ChatMessage;
import com.example.LANDMAP.service.GeminiChatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/chat")
public class ChatController {

    private final GeminiChatService geminiChatService;

    public ChatController(GeminiChatService geminiChatService) {
        this.geminiChatService = geminiChatService;
    }

    @GetMapping
    public String home(Model model) {
        model.addAttribute("message", new ChatMessage());
        model.addAttribute("conversation", geminiChatService.getConversationHistory());
        return "chat";
    }

    @PostMapping("/send")
    @ResponseBody
    public Map<String, String> sendMessage(@RequestParam String message) {
        Map<String, String> response = new HashMap<>();
        
        try {
            String botResponse = geminiChatService.sendMessage(message);
            response.put("status", "success");
            response.put("message", botResponse);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Lỗi: " + e.getMessage());
        }
        
        return response;
    }

    @PostMapping("/clear")
    @ResponseBody
    public Map<String, String> clearChat() {
        geminiChatService.clearConversation();
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Đã xóa lịch sử chat");
        return response;
    }
}