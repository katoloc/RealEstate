package com.example.LANDMAP.service;

import com.example.LANDMAP.entity.ChatMessage;
import com.example.LANDMAP.entity.GeminiRequest;
import com.example.LANDMAP.entity.GeminiResponse;
import com.example.LANDMAP.entity.Property;
import com.example.LANDMAP.repository.PropertyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GeminiChatService {

    @Value("${gemini.api.key:}")
    private String apiKey;

    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
    private final RestTemplate restTemplate;
    private final PropertyRepository propertyRepository;
    private List<ChatMessage> conversationHistory;

    public GeminiChatService(PropertyRepository propertyRepository) {
        this.restTemplate = new RestTemplate();
        this.propertyRepository = propertyRepository;
        this.conversationHistory = new ArrayList<>();
        
        // Thêm system message với context về database
        this.conversationHistory.add(new ChatMessage("system", 
            "Trợ lý AI bất động sản quốc tế. " +
            "Tư vấn chuyên nghiệp, trả lời tiếng Việt, giá USD."));
    }

    public String sendMessage(String userMessage) {
        try {
            // Thêm tin nhắn người dùng vào lịch sử
            conversationHistory.add(new ChatMessage("user", userMessage));

            // Tìm kiếm bất động sản liên quan từ database
            String propertyContext = searchPropertiesBasedOnMessage(userMessage);
            
            // Xây dựng prompt với context từ database
            String enrichedPrompt = buildPromptWithPropertyContext(userMessage, propertyContext);

            // Kiểm tra API key
            if (apiKey == null || apiKey.isEmpty()) {
                System.err.println("API Key không tồn tại!");
                return "Xin lỗi, hệ thống đang gặp sự cố cấu hình. Vui lòng liên hệ quản trị viên.";
            }

            // Tạo URL với API key
            String url = API_URL + "?key=" + apiKey;

            // Tạo request body
            GeminiRequest request = new GeminiRequest();
            request.getContents().add(new GeminiRequest.Content(enrichedPrompt));

            // Tạo headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<GeminiRequest> entity = new HttpEntity<>(request, headers);

            // Log request để debug
            System.out.println("=== Gemini API Request ===");
            System.out.println("URL: " + url);
            System.out.println("Property Context: " + propertyContext);
            System.out.println("User Message: " + userMessage);

            // Gọi API
            ResponseEntity<GeminiResponse> response = restTemplate.exchange(
                url, 
                HttpMethod.POST, 
                entity, 
                GeminiResponse.class
            );

            System.out.println("Response Status: " + response.getStatusCode());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                GeminiResponse geminiResponse = response.getBody();
                
                if (geminiResponse.getCandidates() != null && !geminiResponse.getCandidates().isEmpty()) {
                    
                    if (geminiResponse.getCandidates().get(0).getContent() != null) {
                        
                        if (geminiResponse.getCandidates().get(0).getContent().getParts() != null &&
                            !geminiResponse.getCandidates().get(0).getContent().getParts().isEmpty()) {
                            
                            String botResponse = geminiResponse.getCandidates().get(0).getContent().getParts().get(0).getText();
                            
                            System.out.println("✓ Bot response received");
                            
                            // Thêm phản hồi bot vào lịch sử
                            conversationHistory.add(new ChatMessage("assistant", botResponse));
                            
                            return botResponse;
                        } else {
                            System.err.println("Parts is null or empty");
                        }
                    } else {
                        System.err.println("Content is null");
                    }
                }
                
                // Nếu không có dữ liệu hợp lệ, trả về fallback response
                System.err.println("Invalid response structure - using fallback");
                String fallbackResponse = generateFallbackResponse(propertyContext);
                conversationHistory.add(new ChatMessage("assistant", fallbackResponse));
                return fallbackResponse;
            } else {
                System.err.println("API returned non-OK status: " + response.getStatusCode());
                throw new RuntimeException("Lỗi API: " + response.getStatusCode());
            }

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            System.err.println("HTTP Client Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            e.printStackTrace();
            
            // Trả về response dựa trên context nếu API fail
            String propertyContext = searchPropertiesBasedOnMessage(userMessage);
            String fallbackResponse = generateFallbackResponse(propertyContext);
            conversationHistory.add(new ChatMessage("assistant", fallbackResponse));
            return fallbackResponse;
            
        } catch (Exception e) {
            System.err.println("Lỗi khi gọi Gemini API: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            
            // Trả về response dựa trên context nếu API fail
            try {
                String propertyContext = searchPropertiesBasedOnMessage(userMessage);
                String fallbackResponse = generateFallbackResponse(propertyContext);
                conversationHistory.add(new ChatMessage("assistant", fallbackResponse));
                return fallbackResponse;
            } catch (Exception ex) {
                return "Xin lỗi, tôi đang gặp sự cố kỹ thuật. Vui lòng thử lại sau hoặc liên hệ trực tiếp với chúng tôi qua số hotline.";
            }
        }
    }
    
    /**
     * Tạo response dự phòng khi API fail
     */
    private String generateFallbackResponse(String propertyContext) {
        if (propertyContext.contains("Hiện tại chưa có bất động sản")) {
            return "Hiện tại chưa có bất động sản phù hợp với yêu cầu của bạn trong hệ thống. " +
                   "Vui lòng thử tìm kiếm với tiêu chí khác hoặc liên hệ với chúng tôi để được tư vấn chi tiết hơn.";
        }
        
        return "Tôi đã tìm thấy một số bất động sản phù hợp:\n\n" + propertyContext + 
               "\n\nVui lòng click vào link 'Xem chi tiết' để xem thông tin đầy đủ. " +
               "Nếu cần tư vấn thêm, hãy liên hệ với chúng tôi!";
    }
    
    /**
     * Tìm kiếm bất động sản dựa trên nội dung tin nhắn
     */
    private String searchPropertiesBasedOnMessage(String message) {
        try {
            String lowerMessage = message.toLowerCase();
            List<Property> properties = new ArrayList<>();
            
            // Phân tích loại giao dịch
            Property.ListingType listingType = null;
            if (lowerMessage.contains("thuê") || lowerMessage.contains("cho thuê")) {
                listingType = Property.ListingType.FOR_RENT;
            } else if (lowerMessage.contains("mua") || lowerMessage.contains("bán")) {
                listingType = Property.ListingType.FOR_SALE;
            }
            
            // Phân tích location (city)
            String city = extractCityFromMessage(lowerMessage);
            
            // Phân tích loại bất động sản
            Property.PropertyType propertyType = null;
            if (lowerMessage.contains("nhà") || lowerMessage.contains("house")) {
                propertyType = Property.PropertyType.HOUSE;
            } else if (lowerMessage.contains("căn hộ") || lowerMessage.contains("chung cư") || lowerMessage.contains("apartment")) {
                propertyType = Property.PropertyType.APARTMENT;
            } else if (lowerMessage.contains("villa") || lowerMessage.contains("biệt thự")) {
                propertyType = Property.PropertyType.VILLA;
            } else if (lowerMessage.contains("đất") || lowerMessage.contains("land")) {
                propertyType = Property.PropertyType.LAND;
            }
            
            // Phân tích giá
            BigDecimal maxPrice = extractPriceFromMessage(lowerMessage);
            
            // Phân tích số phòng ngủ
            Integer bedrooms = extractBedroomsFromMessage(lowerMessage);
            
            // Tìm kiếm bất động sản - sử dụng searchProperties để combine nhiều filters
            if (city != null || maxPrice != null || bedrooms != null) {
                // Nếu có ít nhất 1 filter phức tạp, dùng searchProperties
                properties = propertyRepository.searchProperties(
                    null, city, listingType, propertyType, null, maxPrice, bedrooms, null, null, null,
                    PageRequest.of(0, 5)).getContent();
            } else if (listingType != null && propertyType != null) {
                properties = propertyRepository.findByListingTypeAndPropertyTypeAndAvailableTrue(
                    listingType, propertyType, PageRequest.of(0, 5)).getContent();
            } else if (listingType != null) {
                properties = propertyRepository.findByListingTypeAndAvailableTrue(
                    listingType, PageRequest.of(0, 5)).getContent();
            } else if (propertyType != null) {
                properties = propertyRepository.findByPropertyTypeAndAvailableTrue(
                    propertyType, PageRequest.of(0, 5)).getContent();
            } else {
                // Lấy các bất động sản mới nhất
                properties = propertyRepository.findByAvailableTrue(PageRequest.of(0, 5)).getContent();
            }
            
            // Xây dựng context từ properties tìm được
            if (properties.isEmpty()) {
                return "Hiện tại chưa có bất động sản phù hợp trong database.";
            }
            
            StringBuilder context = new StringBuilder();
            context.append("Danh sách bất động sản hiện có:\n\n");
            
            for (Property property : properties) {
                context.append(String.format(
                    "- ID: %d\n" +
                    "  Tiêu đề: %s\n" +
                    "  Loại: %s (%s)\n" +
                    "  Địa chỉ: %s, %s\n" +
                    "  Giá: $%,.2f%s\n" +
                    "  Diện tích: %s sqft\n" +
                    "  Phòng ngủ: %d | Phòng tắm: %d\n" +
                    "  Link: http://localhost:7878/properties/%d\n\n",
                    property.getId(),
                    property.getTitle(),
                    property.getPropertyType().name(),
                    property.getListingType().name(),
                    property.getAddress(),
                    property.getCity(),
                    property.getPrice(),
                    property.getListingType() == Property.ListingType.FOR_RENT ? "/month" : "",
                    property.getSquareFeet() != null ? property.getSquareFeet().toString() : "N/A",
                    property.getBedrooms() != null ? property.getBedrooms() : 0,
                    property.getBathrooms() != null ? property.getBathrooms() : 0,
                    property.getId()
                ));
            }
            
            return context.toString();
            
        } catch (Exception e) {
            System.err.println("Lỗi khi tìm kiếm property: " + e.getMessage());
            return "Không thể tìm kiếm bất động sản từ database.";
        }
    }
    
    /**
     * Trích xuất giá từ tin nhắn
     */
    private BigDecimal extractPriceFromMessage(String message) {
        try {
            // Tìm số và đơn vị USD/dollar/k (nghìn)
            if (message.contains("$") || message.contains("usd") || message.contains("dollar") || 
                message.contains("đô") || message.contains("đola")) {
                
                // Tìm số trước hoặc sau ký hiệu $
                String[] parts = message.split("\\s+");
                for (int i = 0; i < parts.length; i++) {
                    String part = parts[i].replaceAll("[^0-9.]", "");
                    try {
                        if (!part.isEmpty()) {
                            double value = Double.parseDouble(part);
                            
                            // Kiểm tra có "k" (nghìn) không
                            if (i + 1 < parts.length && parts[i + 1].toLowerCase().contains("k")) {
                                return BigDecimal.valueOf(value * 1000);
                            } else if (message.toLowerCase().contains("nghìn") || message.toLowerCase().contains("thousand")) {
                                return BigDecimal.valueOf(value * 1000);
                            } else if (message.toLowerCase().contains("triệu") || message.toLowerCase().contains("million")) {
                                return BigDecimal.valueOf(value * 1_000_000);
                            }
                            
                            // Giá trị mặc định
                            return BigDecimal.valueOf(value);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            
            // Tìm số và đơn vị (triệu VND - để tương thích ngược)
            if (message.contains("triệu") || message.contains("tr")) {
                String[] parts = message.split("\\s+");
                for (int i = 0; i < parts.length - 1; i++) {
                    try {
                        double value = Double.parseDouble(parts[i]);
                        if (parts[i + 1].contains("triệu") || parts[i + 1].contains("tr")) {
                            // Chuyển đổi VNĐ sang USD (giả sử tỷ giá ~25,000)
                            return BigDecimal.valueOf((value * 1_000_000) / 25000);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            } else if (message.contains("tỷ") || message.contains("ty")) {
                String[] parts = message.split("\\s+");
                for (int i = 0; i < parts.length - 1; i++) {
                    try {
                        double value = Double.parseDouble(parts[i]);
                        if (parts[i + 1].contains("tỷ") || parts[i + 1].contains("ty")) {
                            // Chuyển đổi VNĐ sang USD
                            return BigDecimal.valueOf((value * 1_000_000_000) / 25000);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi trích xuất giá: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Trích xuất số phòng ngủ từ tin nhắn
     */
    private Integer extractBedroomsFromMessage(String message) {
        try {
            if (message.contains("phòng ngủ") || message.contains("bedroom")) {
                String[] parts = message.split("\\s+");
                for (int i = 0; i < parts.length; i++) {
                    try {
                        int value = Integer.parseInt(parts[i]);
                        if (i + 1 < parts.length && 
                            (parts[i + 1].contains("phòng") || parts[i + 1].contains("bedroom"))) {
                            return value;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi trích xuất số phòng: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Trích xuất tên thành phố từ tin nhắn
     */
    private String extractCityFromMessage(String message) {
        // Danh sách các thành phố phổ biến (US cities)
        String[] cities = {
            "phoenix", "austin", "miami", "seattle", "los angeles", "la", 
            "malibu", "houston", "dallas", "new york", "chicago", "boston",
            "san francisco", "portland", "denver", "atlanta"
        };
        
        String lowerMessage = message.toLowerCase();
        for (String city : cities) {
            if (lowerMessage.contains(city)) {
                // Capitalize first letter
                return city.substring(0, 1).toUpperCase() + city.substring(1);
            }
        }
        return null;
    }
    
    /**
     * Xây dựng prompt với context từ database
     */
    private String buildPromptWithPropertyContext(String userMessage, String propertyContext) {
        return String.format(
            "BĐS hiện có (giá USD):\n%s\n\n" +
            "Khách hỏi: %s\n\n" +
            "Yêu cầu:\n" +
            "- Giới thiệu BĐS phù hợp\n" +
            "- Giá USD, kèm link xem chi tiết\n" +
            "- Trả lời tiếng Việt, ngắn gọn, có bullet points",
            propertyContext,
            userMessage
        );
    }

    private String buildPromptFromHistory() {
        StringBuilder prompt = new StringBuilder();
        
        for (ChatMessage message : conversationHistory) {
            if ("system".equals(message.getRole())) {
                prompt.append("System: ").append(message.getContent()).append("\n\n");
            } else if ("user".equals(message.getRole())) {
                prompt.append("User: ").append(message.getContent()).append("\n");
            } else if ("assistant".equals(message.getRole())) {
                prompt.append("Assistant: ").append(message.getContent()).append("\n");
            }
        }
        
        prompt.append("Assistant: ");
        return prompt.toString();
    }

    public void clearConversation() {
        conversationHistory.clear();
        // Giữ lại system message
        this.conversationHistory.add(new ChatMessage("system", 
            "Bạn là một trợ lý AI chuyên về bất động sản quốc tế. " +
            "Nhiệm vụ của bạn là giúp khách hàng tìm kiếm và tư vấn bất động sản phù hợp. " +
            "Hãy trả lời bằng tiếng Việt một cách thân thiện, chuyên nghiệp và chi tiết. " +
            "Khi được hỏi về bất động sản, hãy phân tích nhu cầu của khách hàng và đưa ra gợi ý cụ thể. " +
            "LƯU Ý: Tất cả giá cả đều tính bằng USD (đô la Mỹ), không phải VNĐ."));
    }

    public List<ChatMessage> getConversationHistory() {
        return new ArrayList<>(conversationHistory);
    }
}