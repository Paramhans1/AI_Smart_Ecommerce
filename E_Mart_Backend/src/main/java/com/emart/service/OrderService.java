package com.emart.service;

import com.emart.model.*;
import com.emart.repository.OrderRepository;
import com.emart.repository.OrderItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional
    public Order createOrderFromCart(User user) {
        System.out.println("Creating order for user: " + user.getUsername());
        
        List<CartItem> cartItems = cartService.getCartItems(user);
        System.out.println("Cart items count: " + cartItems.size());
        
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // Validate stock and calculate total
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }
            
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        System.out.println("Order total amount: " + totalAmount);

        // Create order
        Order order = new Order(user, totalAmount);
        order = orderRepository.save(order);
        System.out.println("Order created with ID: " + order.getId());

        // Create order items and update stock
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            
            // Update stock
            productService.updateStock(product.getId(), cartItem.getQuantity());
            
            // Create order item
            OrderItem orderItem = new OrderItem(order, product, cartItem.getQuantity(), product.getPrice());
            orderItems.add(orderItem);
        }

        orderItemRepository.saveAll(orderItems);
        System.out.println("Order items saved: " + orderItems.size());
        
        // Clear cart
        cartService.clearCart(user);
        System.out.println("Cart cleared for user: " + user.getUsername());

        return order;
    }

    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
}