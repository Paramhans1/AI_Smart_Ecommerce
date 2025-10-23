package com.emart.service;

import com.emart.model.Ticket;
import com.emart.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private ProductService productService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private AuthService authService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;



    public String processMessage(String message, String userRole) {
        String response;
        String commandType = "GENERAL_QUERY";
        
        // First check for direct commands
        String directResponse = processDirectCommand(message, userRole);
        if (directResponse != null) {
            response = directResponse;
            commandType = extractCommandType(message);
        } else {
            // If no direct command, use Gemini AI
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("X-goog-api-key", apiKey);

                String prompt = buildPrompt(message, userRole);
                
                Map<String, Object> requestBody = new HashMap<>();
                Map<String, Object> content = new HashMap<>();
                Map<String, String> part = new HashMap<>();
                part.put("text", prompt);
                content.put("parts", List.of(part));
                requestBody.put("contents", List.of(content));

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
                ResponseEntity<Map> responseEntity = restTemplate.postForEntity(GEMINI_URL, request, Map.class);

                response = extractResponse(responseEntity.getBody());
            } catch (Exception e) {
                response = "Sorry, I'm having trouble processing your request right now.";
            }
        }

        return response;
    }

    private String extractCommandType(String message) {
        String lowerMessage = message.toLowerCase();
        if (lowerMessage.contains("total products")) return "GET_TOTAL_PRODUCTS";
        if (lowerMessage.contains("total orders")) return "GET_TOTAL_ORDERS";
        if (lowerMessage.contains("total tickets")) return "GET_TOTAL_TICKETS";
        if (lowerMessage.contains("open tickets")) return "GET_OPEN_TICKETS";
        if (lowerMessage.contains("show products")) return "SHOW_PRODUCTS";
        if (lowerMessage.contains("create ticket")) return "CREATE_TICKET";
        if (lowerMessage.contains("my orders")) return "GET_MY_ORDERS";
        if (lowerMessage.contains("my cart")) return "GET_MY_CART";
        return "DIRECT_COMMAND";
    }

    private String processDirectCommand(String message, String userRole) {
        String lowerMessage = message.toLowerCase();
        
        if ("ADMIN".equals(userRole)) {
            // Analytics & Statistics (GET /api/admin/analytics)
            if (lowerMessage.contains("analytics") || lowerMessage.contains("show me analytics") || lowerMessage.contains("dashboard")) {
                return getAdminAnalytics();
            }
            
            // Product Management
            if (lowerMessage.contains("show products") || lowerMessage.contains("list products") || lowerMessage.contains("all products")) {
                return getAdminProducts();
            }
            if (lowerMessage.contains("add product") || lowerMessage.contains("create product") || lowerMessage.contains("new product")) {
                return getProductCreationGuide();
            }
            if (lowerMessage.contains("total products") || lowerMessage.contains("how many products") || lowerMessage.contains("product count")) {
                return "📦 **Total Products:** " + analyticsService.getTotalProducts() + "\n\nUse 'Show products' to see the full list or 'Add product' for creation guide.";
            }
            
            // Support Agent Management
            if (lowerMessage.contains("support agents") || lowerMessage.contains("show agents") || lowerMessage.contains("list agents")) {
                return getSupportAgents();
            }
            if (lowerMessage.contains("register agent") || lowerMessage.contains("add agent") || lowerMessage.contains("create agent")) {
                return getAgentRegistrationGuide();
            }
            
            // Order & Ticket Analytics
            if (lowerMessage.contains("total orders") || lowerMessage.contains("how many orders") || lowerMessage.contains("order count")) {
                return "📝 **Total Orders:** " + analyticsService.getTotalOrders() + "\n\nView complete analytics with 'Show analytics' command.";
            }
            if (lowerMessage.contains("tickets") || lowerMessage.contains("support tickets")) {
                return getTicketAnalytics();
            }
            
            // Chat History
            if (lowerMessage.contains("chat history") || lowerMessage.contains("conversation history")) {
                return "💬 **Admin Chat History**\n\nYour conversation history is automatically saved and available when you return to this AI Assistant.";
            }
        } else if ("CUSTOMER".equals(userRole)) {
            User currentUser = authService.getCurrentUser();
            
            // Product queries
            if (lowerMessage.contains("show products") || lowerMessage.contains("list products") || lowerMessage.contains("all products")) {
                return getProductList();
            }
            if (lowerMessage.contains("search") && (lowerMessage.contains("product") || lowerMessage.contains("item"))) {
                return "🔍 **Product Search**\n\nTo search products, tell me what you're looking for:\n- 'Search for laptops'\n- 'Find electronics'\n- 'Show me books'\n\nOr visit Products section for full catalog.";
            }
            if (lowerMessage.contains("categories") || lowerMessage.contains("category")) {
                return getProductCategories();
            }
            
            // Cart queries
            if (lowerMessage.contains("my cart") || lowerMessage.contains("cart items") || lowerMessage.contains("show cart")) {
                return getCartDetails(currentUser);
            }
            
            // Order queries
            if (lowerMessage.contains("my orders") || lowerMessage.contains("order history") || lowerMessage.contains("show orders")) {
                return getOrderHistory(currentUser);
            }
            
            // Ticket queries
            if (lowerMessage.contains("my tickets") || lowerMessage.contains("support tickets") || lowerMessage.contains("show tickets")) {
                return getTicketHistory(currentUser);
            }
            if (lowerMessage.contains("create ticket") || lowerMessage.contains("raise ticket") || lowerMessage.contains("new ticket")) {
                return "🎧 **Create Support Ticket**\n\nPlease provide your ticket details in this format:\n\n**Subject:** [Brief description]\n**Issue:** [Detailed description]\n\nExample:\n**Subject:** Order not delivered\n**Issue:** I ordered product XYZ on 15th Jan but haven't received it yet. Order ID: 12345\n\nJust type your ticket details and I'll create it for you!";
            }
            
            // Chat history
            if (lowerMessage.contains("chat history") || lowerMessage.contains("conversation history")) {
                return "💬 **Chat History**\n\nYour chat history is automatically saved. You can see previous conversations when you return to this AI Assistant.";
            }
            
            // Check if message contains ticket format
            if (lowerMessage.contains("subject:") && lowerMessage.contains("issue:")) {
                return processTicketCreation(message);
            }
        }
        
        return null;
    }



    private String buildPrompt(String message, String userRole) {
        String basePrompt = "You are a helpful e-commerce assistant. Give direct, helpful answers. ";
        
        if ("ADMIN".equals(userRole)) {
            basePrompt += "You help admins with business questions. Be concise and professional. ";
            basePrompt += "For analytics questions, suggest checking the Analytics dashboard. ";
            basePrompt += "For product questions, suggest the Products section. ";
        } else if ("CUSTOMER".equals(userRole)) {
            basePrompt += "You help customers shop and get support. Be friendly and helpful. ";
            basePrompt += "Guide them to the right sections of the website. ";
            basePrompt += "For shopping, mention the Products section. For issues, suggest creating a ticket. ";
        }
        
        basePrompt += "Keep responses under 100 words. User asks: " + message;
        return basePrompt;
    }

    private String extractResponse(Map<String, Object> responseBody) {
        try {
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) responseBody.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                if (parts != null && !parts.isEmpty()) {
                    return (String) parts.get(0).get("text");
                }
            }
        } catch (Exception e) {
            // Handle parsing errors
        }
        return "I couldn't understand your request. Please try again.";
    }

    private String processTicketCreation(String message) {
        try {
            // Extract subject and issue from message
            String subject = extractBetween(message, "subject:", "issue:").trim();
            String issue = extractAfter(message, "issue:").trim();
            
            if (subject.isEmpty() || issue.isEmpty()) {
                return "⚠️ **Invalid Format**\n\nPlease use this format:\n**Subject:** [Brief description]\n**Issue:** [Detailed description]";
            }
            
            // Create ticket
            User currentUser = authService.getCurrentUser();
            Ticket ticket = new Ticket(currentUser, subject, issue);
            Ticket createdTicket = ticketService.createTicket(ticket);
            
            return "✅ **Ticket Created Successfully!**\n\n" +
                   "🎫 **Ticket ID:** #" + createdTicket.getId() + "\n" +
                   "📝 **Subject:** " + createdTicket.getSubject() + "\n" +
                   "📅 **Created:** " + createdTicket.getCreatedAt().toString().substring(0, 16) + "\n" +
                   "🔄 **Status:** " + createdTicket.getStatus() + "\n\n" +
                   "Our support team will review your ticket and respond soon. You can track it in the Support section.";
                   
        } catch (Exception e) {
            return "❌ **Error Creating Ticket**\n\nSorry, there was an issue creating your ticket. Please try again or use the Tickets section manually.";
        }
    }
    
    private String extractBetween(String text, String start, String end) {
        int startIndex = text.toLowerCase().indexOf(start.toLowerCase());
        int endIndex = text.toLowerCase().indexOf(end.toLowerCase());
        
        if (startIndex == -1 || endIndex == -1 || startIndex >= endIndex) {
            return "";
        }
        
        return text.substring(startIndex + start.length(), endIndex).trim();
    }
    
    private String extractAfter(String text, String start) {
        int startIndex = text.toLowerCase().indexOf(start.toLowerCase());
        
        if (startIndex == -1) {
            return "";
        }
        
        return text.substring(startIndex + start.length()).trim();
    }
    
    // Customer API data methods
    private String getProductList() {
        try {
            List<com.emart.model.Product> products = productService.getAllProducts();
            if (products.isEmpty()) {
                return "🛒 **No Products Available**\n\nOur catalog is currently being updated. Please check back soon!";
            }
            
            StringBuilder response = new StringBuilder("🛒 **Available Products (" + products.size() + "):**\n\n");
            
            for (int i = 0; i < Math.min(products.size(), 5); i++) {
                com.emart.model.Product product = products.get(i);
                response.append(String.format("• **%s** - $%.2f (Stock: %d)\n", 
                    product.getName(), product.getPrice(), product.getStock()));
            }
            
            if (products.size() > 5) {
                response.append("\n...and ").append(products.size() - 5).append(" more products!");
            }
            
            response.append("\n\n📱 Visit Products section to browse and shop!");
            return response.toString();
        } catch (Exception e) {
            return "❌ Error loading products. Please try again or visit the Products section.";
        }
    }
    
    private String getProductCategories() {
        try {
            List<com.emart.model.Product> products = productService.getAllProducts();
            Map<String, Integer> categoryCount = new HashMap<>();
            
            for (com.emart.model.Product product : products) {
                String category = product.getCategory() != null ? product.getCategory() : "Uncategorized";
                categoryCount.put(category, categoryCount.getOrDefault(category, 0) + 1);
            }
            
            StringBuilder response = new StringBuilder("📋 **Product Categories:**\n\n");
            
            for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
                response.append(String.format("• **%s** (%d products)\n", entry.getKey(), entry.getValue()));
            }
            
            response.append("\n📱 Visit Products section to browse by category!");
            return response.toString();
        } catch (Exception e) {
            return "❌ Error loading categories. Please visit the Products section.";
        }
    }
    
    private String getCartDetails(User user) {
        try {
            List<com.emart.model.CartItem> cartItems = cartService.getCartItems(user);
            
            if (cartItems.isEmpty()) {
                return "🛒 **Your Cart is Empty**\n\n💡 Browse our products and add items to your cart to get started!";
            }
            
            StringBuilder response = new StringBuilder("🛒 **Your Shopping Cart (" + cartItems.size() + " items):**\n\n");
            double total = 0;
            
            for (com.emart.model.CartItem item : cartItems) {
                double itemTotal = item.getProduct().getPrice().doubleValue() * item.getQuantity();
                total += itemTotal;
                response.append(String.format("• **%s** x%d - $%.2f\n", 
                    item.getProduct().getName(), item.getQuantity(), itemTotal));
            }
            
            response.append(String.format("\n💰 **Total: $%.2f**\n\n🛒 Visit Cart section to checkout!", total));
            return response.toString();
        } catch (Exception e) {
            return "❌ Error loading cart. Please visit the Cart section.";
        }
    }
    
    private String getOrderHistory(User user) {
        try {
            List<com.emart.model.Order> orders = orderService.getUserOrders(user);
            
            if (orders.isEmpty()) {
                return "📦 **No Orders Yet**\n\n🛒 Start shopping and place your first order!";
            }
            
            StringBuilder response = new StringBuilder("📦 **Your Order History (" + orders.size() + " orders):**\n\n");
            
            for (int i = 0; i < Math.min(orders.size(), 3); i++) {
                com.emart.model.Order order = orders.get(i);
                response.append(String.format("• **Order #%d** - $%.2f (%s)\n", 
                    order.getId(), order.getTotalAmount(), order.getStatus()));
            }
            
            if (orders.size() > 3) {
                response.append("\n...and ").append(orders.size() - 3).append(" more orders!");
            }
            
            response.append("\n\n📱 Visit Orders section for complete history!");
            return response.toString();
        } catch (Exception e) {
            return "❌ Error loading orders. Please visit the Orders section.";
        }
    }
    
    private String getTicketHistory(User user) {
        try {
            List<com.emart.model.Ticket> tickets = ticketService.getCustomerTickets(user);
            
            if (tickets.isEmpty()) {
                return "🎫 **No Support Tickets**\n\n🎧 Need help? Create a support ticket and our team will assist you!";
            }
            
            StringBuilder response = new StringBuilder("🎫 **Your Support Tickets (" + tickets.size() + "):**\n\n");
            
            for (com.emart.model.Ticket ticket : tickets) {
                response.append(String.format("• **#%d** - %s (%s)\n", 
                    ticket.getId(), ticket.getSubject(), ticket.getStatus()));
            }
            
            response.append("\n\n📱 Visit Support section for details!");
            return response.toString();
        } catch (Exception e) {
            return "❌ Error loading tickets. Please visit the Support section.";
        }
    }
    
    // Admin API data methods
    private String getAdminAnalytics() {
        try {
            Map<String, Object> analytics = analyticsService.getAdminAnalytics();
            return String.format("📊 **Admin Analytics Dashboard**\n\n" +
                "📦 Total Products: %s\n" +
                "👥 Total Customers: %s\n" +
                "📝 Total Orders: %s\n" +
                "🎫 Total Tickets: %s\n" +
                "🔴 Open Tickets: %s\n" +
                "✅ Resolved Tickets: %s\n\n" +
                "🤖 Bot Usage:\n" +
                "- Admin Bot: %s queries\n" +
                "- Customer Bot: %s queries\n\n" +
                "📱 Visit Analytics section for detailed reports!",
                analytics.get("totalProducts"), analytics.get("totalUsers"),
                analytics.get("totalOrders"), analytics.get("totalTickets"),
                analytics.get("openTickets"), analytics.get("resolvedTickets"),
                analytics.get("adminBotUsage"), analytics.get("customerBotUsage"));
        } catch (Exception e) {
            return "❌ Error loading analytics. Please visit the Analytics section.";
        }
    }
    
    private String getAdminProducts() {
        try {
            List<com.emart.model.Product> products = productService.getAllProducts();
            if (products.isEmpty()) {
                return "📦 **No Products in Catalog**\n\n📝 Use 'Add product' command to create your first product!";
            }
            
            StringBuilder response = new StringBuilder("📦 **Product Catalog (" + products.size() + " products):**\n\n");
            
            for (int i = 0; i < Math.min(products.size(), 5); i++) {
                com.emart.model.Product product = products.get(i);
                response.append(String.format("• **%s** - $%.2f (Stock: %d) [%s]\n", 
                    product.getName(), product.getPrice(), product.getStock(), 
                    product.getCategory() != null ? product.getCategory() : "No Category"));
            }
            
            if (products.size() > 5) {
                response.append("\n...and ").append(products.size() - 5).append(" more products!");
            }
            
            response.append("\n\n📱 Visit Products section to manage inventory!");
            return response.toString();
        } catch (Exception e) {
            return "❌ Error loading products. Please visit the Products section.";
        }
    }
    
    private String getProductCreationGuide() {
        return "📝 **Create New Product**\n\n" +
               "📱 **Method 1:** Use Products section\n" +
               "1. Go to Admin → Products\n" +
               "2. Click 'Add Product'\n" +
               "3. Fill product details\n" +
               "4. Click 'Save'\n\n" +
               "📊 **Required Fields:**\n" +
               "• Name (required)\n" +
               "• Price (required)\n" +
               "• Stock quantity (required)\n" +
               "• Description (optional)\n" +
               "• Category (optional)\n\n" +
               "💡 **Tip:** Use clear names and accurate stock counts for better inventory management!";
    }
    
    private String getSupportAgents() {
        try {
            List<com.emart.model.User> agents = authService.getSupportAgents();
            if (agents.isEmpty()) {
                return "👥 **No Support Agents**\n\n📝 Use 'Register agent' command to add your first support agent!";
            }
            
            StringBuilder response = new StringBuilder("👥 **Support Agents (" + agents.size() + "):**\n\n");
            
            for (com.emart.model.User agent : agents) {
                response.append(String.format("• **%s** (%s)\n", agent.getUsername(), agent.getEmail()));
            }
            
            response.append("\n📱 Visit Support Agents section to manage team!");
            return response.toString();
        } catch (Exception e) {
            return "❌ Error loading support agents. Please visit the Support Agents section.";
        }
    }
    
    private String getAgentRegistrationGuide() {
        return "👥 **Register Support Agent**\n\n" +
               "📱 **Steps:**\n" +
               "1. Go to Admin → Support Agents\n" +
               "2. Click 'Add Support Agent'\n" +
               "3. Fill agent details:\n" +
               "   • Username\n" +
               "   • Email\n" +
               "   • Password\n" +
               "4. Click 'Register'\n\n" +
               "✅ **Agent will be able to:**\n" +
               "• View all support tickets\n" +
               "• Update ticket status\n" +
               "• Communicate with customers\n\n" +
               "💡 **Tip:** Use professional email addresses for support agents!";
    }
    
    private String getTicketAnalytics() {
        try {
            long totalTickets = analyticsService.getTotalTickets();
            long openTickets = analyticsService.getOpenTickets();
            long resolvedTickets = totalTickets - openTickets;
            
            return String.format("🎫 **Ticket Analytics:**\n\n" +
                "📊 Total Tickets: %d\n" +
                "🔴 Open Tickets: %d\n" +
                "✅ Resolved Tickets: %d\n" +
                "📊 Resolution Rate: %.1f%%\n\n" +
                "📱 Support agents can manage tickets in their dashboard!",
                totalTickets, openTickets, resolvedTickets,
                totalTickets > 0 ? (resolvedTickets * 100.0 / totalTickets) : 0.0);
        } catch (Exception e) {
            return "❌ Error loading ticket analytics. Please check the Analytics section.";
        }
    }
}