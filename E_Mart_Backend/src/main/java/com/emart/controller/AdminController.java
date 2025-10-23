package com.emart.controller;

import com.emart.dto.ChatRequest;
import com.emart.dto.RegisterRequest;
import com.emart.model.Product;
import com.emart.model.User;
import com.emart.service.AuthService;
import com.emart.service.GeminiService;
import com.emart.service.ProductService;
import com.emart.service.AnalyticsService;
import com.emart.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
@RestController
@RequestMapping("/api/admin")
// @PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private ProductService productService;

    @Autowired
    private AuthService authService;

    @Autowired
    private GeminiService geminiService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private AnalyticsService analyticsService;

    // Product Management
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        return ResponseEntity.ok(productService.saveProduct(product));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    // Support Agent Management
    @PostMapping("/register-support-agent")
    public ResponseEntity<Map<String, String>> registerSupportAgent(@Valid @RequestBody RegisterRequest request) {
        try {
            request.setRole(User.Role.SUPPORT_AGENT);
            User user = authService.registerUser(request);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Support agent registered successfully!");
            response.put("username", user.getUsername());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/support-agents")
    public ResponseEntity<List<User>> getAllSupportAgents() {
        return ResponseEntity.ok(authService.getSupportAgents());
    }

    // Analytics
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getAdminAnalytics());
    }

    // Admin Chatbot
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> adminChat(@Valid @RequestBody ChatRequest chatRequest) {
        User user = authService.getCurrentUser();
        String response = geminiService.processMessage(chatRequest.getMessage(), "ADMIN");
        
        // Save chat message and analytics
        chatService.saveChatMessage(user, chatRequest.getMessage(), response);
        chatService.saveBotAnalytics("ADMIN_QUERY", "ADMIN");
        
        Map<String, String> result = new HashMap<>();
        result.put("response", response);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/chat/history")
    public ResponseEntity<List<com.emart.model.ChatMessage>> getChatHistory() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(chatService.getChatHistory(user));
    }
    
    // Debug endpoint to check current user
    @GetMapping("/debug/current-user")
    public ResponseEntity<Map<String, Object>> getCurrentUserDebug() {
        try {
            User user = authService.getCurrentUser();
            Map<String, Object> debug = new HashMap<>();
            debug.put("username", user.getUsername());
            debug.put("role", user.getRole().name());
            debug.put("id", user.getId());
            debug.put("authorities", SecurityContextHolder.getContext().getAuthentication().getAuthorities());
            return ResponseEntity.ok(debug);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("authenticated", SecurityContextHolder.getContext().getAuthentication() != null);
            return ResponseEntity.status(500).body(error);
        }
    }
    
    // Simple test endpoint
    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("Admin endpoint accessible!");
    }
    
    // Check all users and their roles
    @GetMapping("/debug/all-users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsersDebug() {
        List<User> users = authService.getAllUsers();
        List<Map<String, Object>> userList = users.stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("role", user.getRole().name());
            return userMap;
        }).toList();
        return ResponseEntity.ok(userList);
    }
    
    // Bot Management
    @GetMapping("/bot/status")
    public ResponseEntity<Map<String, String>> getBotStatus() {
        try {
            Map<String, String> status = new HashMap<>();
            status.put("status", "Active");
            status.put("token", "8452658262:AAF***");
            System.out.println("Bot status requested - returning Active");
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            System.err.println("Error in bot status: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("status", "Error");
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}