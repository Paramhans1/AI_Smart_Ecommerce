package com.emart.controller;

import com.emart.dto.ChatRequest;
import com.emart.dto.AddToCartRequest;
import com.emart.dto.TicketRequest;
import com.emart.model.*;
import com.emart.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private AuthService authService;

    @Autowired
    private GeminiService geminiService;

    @Autowired
    private ChatService chatService;

    // Product browsing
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

    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String query) {
        return ResponseEntity.ok(productService.searchProducts(query));
    }

    @GetMapping("/products/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }

    // Cart management
    @GetMapping("/cart")
    public ResponseEntity<List<CartItem>> getCart() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(cartService.getCartItems(user));
    }

    @PostMapping("/cart/add")
    public ResponseEntity<CartItem> addToCart(@Valid @RequestBody AddToCartRequest request) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(cartService.addToCart(user, request.getProductId(), request.getQuantity()));
    }

    @PutMapping("/cart/{cartItemId}")
    public ResponseEntity<CartItem> updateCartItem(@PathVariable Long cartItemId, @RequestParam Integer quantity) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(cartService.updateCartItem(user, cartItemId, quantity));
    }

    @DeleteMapping("/cart/{cartItemId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long cartItemId) {
        User user = authService.getCurrentUser();
        cartService.removeFromCart(user, cartItemId);
        return ResponseEntity.ok("Item removed from cart");
    }

    // Order management
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getOrders() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(orderService.getUserOrders(user));
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(orderService.createOrderFromCart(user));
    }

    // Ticket management
    @GetMapping("/tickets")
    public ResponseEntity<List<Ticket>> getTickets() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(ticketService.getCustomerTickets(user));
    }

    @PostMapping("/tickets")
    public ResponseEntity<Ticket> createTicket(@Valid @RequestBody TicketRequest ticketRequest) {
        User user = authService.getCurrentUser();
        Ticket ticket = new Ticket(user, ticketRequest.getSubject(), ticketRequest.getDescription());
        return ResponseEntity.ok(ticketService.createTicket(ticket));
    }

    // Customer Chatbot
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> customerChat(@Valid @RequestBody ChatRequest chatRequest) {
        User user = authService.getCurrentUser();
        String response = geminiService.processMessage(chatRequest.getMessage(), "CUSTOMER");
        
        // Save chat message and analytics
        chatService.saveChatMessage(user, chatRequest.getMessage(), response);
        chatService.saveBotAnalytics("CUSTOMER_QUERY", "CUSTOMER");
        
        Map<String, String> result = new HashMap<>();
        result.put("response", response);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/chat/history")
    public ResponseEntity<List<com.emart.model.ChatMessage>> getChatHistory() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(chatService.getChatHistory(user));
    }
}