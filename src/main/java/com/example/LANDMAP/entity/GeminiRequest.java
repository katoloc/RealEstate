package com.example.LANDMAP.entity;

import java.util.ArrayList;
import java.util.List;

public class GeminiRequest {
    private List<Content> contents;
    private GenerationConfig generationConfig;

    public GeminiRequest() {
        this.contents = new ArrayList<>();
        this.generationConfig = new GenerationConfig();
    }

    public GeminiRequest(String text) {
        this();
        this.contents.add(new Content(text));
    }

    // Inner classes
    public static class Content {
        private List<Part> parts;

        public Content(String text) {
            this.parts = new ArrayList<>();
            this.parts.add(new Part(text));
        }

        // Getters and Setters
        public List<Part> getParts() { return parts; }
        public void setParts(List<Part> parts) { this.parts = parts; }
    }

    public static class Part {
        private String text;

        public Part(String text) {
            this.text = text;
        }

        // Getters and Setters
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    public static class GenerationConfig {
        private double temperature = 0.7;
        private int topK = 40;
        private double topP = 0.95; // Sửa từ int thành double và giá trị trong range [0.0, 1.0]
        private int maxOutputTokens = 2048;

        // Getters and Setters
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        
        public int getTopK() { return topK; }
        public void setTopK(int topK) { this.topK = topK; }
        
        public double getTopP() { return topP; } // Sửa thành double
        public void setTopP(double topP) { this.topP = topP; } // Sửa thành double
        
        public int getMaxOutputTokens() { return maxOutputTokens; }
        public void setMaxOutputTokens(int maxOutputTokens) { this.maxOutputTokens = maxOutputTokens; }
    }

    // Getters and Setters
    public List<Content> getContents() { return contents; }
    public void setContents(List<Content> contents) { this.contents = contents; }
    
    public GenerationConfig getGenerationConfig() { return generationConfig; }
    public void setGenerationConfig(GenerationConfig generationConfig) { this.generationConfig = generationConfig; }
}