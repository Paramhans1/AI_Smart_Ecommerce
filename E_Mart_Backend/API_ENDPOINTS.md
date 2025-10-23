# Smart E-Commerce Backend - API Endpoints

## Authentication Endpoints
- `POST /api/auth/signin` - User login (Admin/Customer/Support Agent)
- `POST /api/auth/signup` - User registration (Admin/Customer self-registration)

## Admin Endpoints (Role: ADMIN)

### Product Management
- `GET /api/admin/products` - Get all products
- `GET /api/admin/products/{id}` - Get single product
- `POST /api/admin/products` - Create new product
- `PUT /api/admin/products/{id}` - Update product
- `DELETE /api/admin/products/{id}` - Delete product

### Support Agent Management
- `POST /api/admin/register-support-agent` - Register new support agent
- `GET /api/admin/support-agents` - Get all support agents

### Analytics & Statistics
- `GET /api/admin/analytics` - Get comprehensive analytics data

### Admin Chatbot
- `POST /api/admin/chat` - Send message to admin chatbot
- `GET /api/admin/chat/history` - Get admin chat history

## Customer Endpoints (Role: CUSTOMER)

### Product Browsing
- `GET /api/customer/products` - Get all products
- `GET /api/customer/products/{id}` - Get single product
- `GET /api/customer/products/search?query={query}` - Search products
- `GET /api/customer/products/category/{category}` - Get products by category

### Shopping Cart
- `GET /api/customer/cart` - Get cart items
- `POST /api/customer/cart/add` - Add item to cart
- `PUT /api/customer/cart/{cartItemId}?quantity={quantity}` - Update cart item quantity
- `DELETE /api/customer/cart/{cartItemId}` - Remove item from cart

### Order Management
- `GET /api/customer/orders` - Get order history
- `POST /api/customer/orders` - Place order from cart

### Support Tickets
- `GET /api/customer/tickets` - Get customer tickets
- `POST /api/customer/tickets` - Create new support ticket

### Customer Chatbot
- `POST /api/customer/chat` - Send message to customer chatbot
- `GET /api/customer/chat/history` - Get customer chat history

## Support Agent Endpoints (Role: SUPPORT_AGENT)

### Ticket Management
- `GET /api/support/tickets` - Get all tickets
- `GET /api/support/tickets/{id}` - Get specific ticket with customer details
- `GET /api/support/tickets/status/{status}` - Get tickets by status
- `PUT /api/support/tickets/{id}/status?status={status}` - Update ticket status

## Telegram Bot Endpoints

### Bot Management
- `POST /api/telegram/webhook` - Telegram webhook for receiving messages
- `POST /api/telegram/set-webhook?url={webhookUrl}` - Set webhook URL
- `POST /api/telegram/send-message?chatId={chatId}&message={message}` - Send message

## Request/Response Examples

### User Registration
```json
POST /api/auth/signup
{
  "username": "admin1",
  "email": "admin@example.com",
  "password": "password123",
  "role": "ADMIN"
}
```

### Product Creation
```json
POST /api/admin/products
{
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "stock": 50,
  "category": "Electronics"
}
```

### Add to Cart
```json
POST /api/customer/cart/add
{
  "productId": 1,
  "quantity": 2
}
```

### Create Ticket
```json
POST /api/customer/tickets
{
  "subject": "Product Issue",
  "description": "The product I received is damaged"
}
```

### Chat Message
```json
POST /api/admin/chat
{
  "message": "How many products do we have?",
  "isVoiceInput": false
}
```

## Authentication
All endpoints except `/api/auth/*` require JWT token in Authorization header:
```
Authorization: Bearer <jwt_token>
```

## Role-Based Access
- Admin endpoints: Require ADMIN role
- Customer endpoints: Require CUSTOMER role  
- Support endpoints: Require SUPPORT_AGENT role