# Smart E-Commerce Backend

A comprehensive e-commerce platform backend with AI-powered chatbots, multi-channel support, and role-based access control.

## Features

- **User Management**: Admin, Customer, and Support Agent roles
- **Product Management**: CRUD operations for products with stock management
- **Shopping Cart**: Add, update, remove items from cart
- **Order Processing**: Place orders with automatic stock deduction
- **Support Tickets**: Customer support ticket system
- **AI Chatbots**: Gemini AI-powered chatbots for different user roles
- **Telegram Bot**: Multi-channel bot support
- **Voice Integration**: Voice-to-text support for chatbots
- **Analytics**: Admin dashboard with statistics

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Database**: MySQL 8.0
- **Security**: Spring Security with JWT
- **AI Integration**: Google Gemini API
- **Bot Platform**: Telegram Bot API

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+

## Setup Instructions

### 1. Database Setup

Create a MySQL database:
```sql
CREATE DATABASE smart_ecommerce;
```

### 2. Configuration

Update `src/main/resources/application.properties`:
- Set your MySQL credentials
- Configure API keys (already set in the file)

### 3. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/signin` - User login
- `POST /api/auth/signup` - User registration

### Admin Endpoints
- `GET /api/admin/products` - Get all products
- `POST /api/admin/products` - Create product
- `PUT /api/admin/products/{id}` - Update product
- `DELETE /api/admin/products/{id}` - Delete product
- `POST /api/admin/register-support-agent` - Register support agent
- `GET /api/admin/analytics` - Get analytics data
- `POST /api/admin/chat` - Admin chatbot

### Customer Endpoints
- `GET /api/customer/products` - Browse products
- `GET /api/customer/cart` - Get cart items
- `POST /api/customer/cart/add` - Add to cart
- `POST /api/customer/orders` - Place order
- `GET /api/customer/orders` - Get order history
- `POST /api/customer/tickets` - Create support ticket
- `POST /api/customer/chat` - Customer chatbot

### Support Agent Endpoints
- `GET /api/support/tickets` - Get all tickets
- `PUT /api/support/tickets/{id}/status` - Update ticket status

### Telegram Bot
- `POST /api/telegram/webhook` - Telegram webhook
- `POST /api/telegram/set-webhook` - Set webhook URL

## User Roles

### Admin
- Manage products (CRUD operations)
- Register support agents
- View analytics and statistics
- Access admin chatbot with voice support

### Customer
- Browse and search products
- Manage shopping cart
- Place orders
- Create support tickets
- Access customer chatbot with voice support

### Support Agent
- View and manage customer tickets
- Update ticket status
- Access customer contact details

## AI Features

### Admin Chatbot
- Natural language processing for analytics queries
- Voice-to-text conversion
- Commands: product statistics, order analytics, ticket metrics

### Customer Chatbot
- Product inquiries and recommendations
- Order status tracking
- Support ticket creation
- Voice-to-text support

## Telegram Bot Commands

- `/start` - Welcome message
- `/help` - Show available commands
- `/products` - View products
- `/orders` - Check orders

## API Keys Configuration

The following API keys are pre-configured:
- **Gemini API Key**: `AIzaSyAtmQpbRu7NVJh2qH2ykpSCF8uJOFFh8E8`
- **Telegram Bot Token**: `8452658262:AAFFejS73PQ80WCY2jbgkCL5_s3IeKcfTv8`

## Database Schema

The application automatically creates the following tables:
- `users` - User accounts with roles
- `products` - Product catalog
- `orders` - Customer orders
- `order_items` - Order line items
- `cart_items` - Shopping cart items
- `tickets` - Support tickets

## Security

- JWT-based authentication
- Role-based access control
- Password encryption with BCrypt
- CORS configuration for frontend integration

## Development

To extend the application:
1. Add new entities in `model` package
2. Create repositories in `repository` package
3. Implement business logic in `service` package
4. Add REST endpoints in `controller` package

## Testing

Run tests with:
```bash
mvn test
```

## Deployment

For production deployment:
1. Update database configuration
2. Set secure JWT secret
3. Configure proper CORS origins
4. Set up SSL/HTTPS
5. Deploy to cloud platform (AWS, Azure, etc.)