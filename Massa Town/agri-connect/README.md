# Agri-Connect: Digital Marketplace and Supply Chain Platform for Local Farmers

## Project Overview

Agri-Connect is a comprehensive full-stack web application designed to bridge the digital divide in agriculture, specifically targeting smallholder farmers in Sierra Leone. The platform serves as a digital marketplace connecting farmers directly with buyers while providing integrated supply chain management capabilities.

Documentation has been reorganized under `docs/`. See `docs/INDEX.md` for a map of all guides, including `docs/QUICKSTART.md`, `docs/IMPLEMENTATION.md`, and API references.

### Key Features

#### For Farmers
- **User Registration & Profile Management**: Simple registration using phone number
- **Product Listing**: Easily list agricultural products with pricing and inventory
- **Order Management**: Track incoming orders and manage fulfillment
- **SMS Notifications**: Receive alerts about new orders and order status updates
- **Market Access**: Direct access to broader markets without intermediaries
- **Analytics Dashboard**: View sales performance and farmer ratings

#### For Buyers
- **Product Discovery**: Browse, search, and filter products by category, price, and location
- **Shopping Cart**: Manage purchases before checkout
- **Order Placement**: Simple checkout process
- **Order Tracking**: Real-time updates on order status
- **Farmer Profiles**: View farmer information and product ratings
- **Payment Ledger**: Track payment status

#### For Administrators
- **User Management**: Manage farmer and buyer accounts
- **Order Oversight**: Monitor all transactions
- **Payment Management**: Update payment statuses in the ledger
- **System Monitoring**: View platform analytics and SMS logs
- **Content Management**: Manage categories and platform content

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.1.5
- **Language**: Java 17
- **Database**: MySQL 8.0
- **Authentication**: JWT (JSON Web Tokens)
- **SMS Integration**: Twilio
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Build Tool**: Maven

### Frontend
- **Framework**: Angular 16
- **Styling**: Bootstrap 5, SCSS
- **HTTP Client**: Angular HttpClient
- **State Management**: RxJS
- **PWA Support**: Service Worker for offline functionality

### DevOps
- **Containerization**: Docker (optional)
- **Deployment**: AWS, DigitalOcean, or local server
- **Database**: MySQL with automated schema generation

## Project Structure

```
agri-connect/
├── backend/
│   ├── src/main/java/com/agriconnect/
│   │   ├── entity/               # JPA entities
│   │   ├── repository/           # Spring Data repositories
│   │   ├── service/              # Business logic
│   │   ├── controller/           # REST endpoints
│   │   ├── dto/                  # Data Transfer Objects
│   │   ├── config/               # Spring configurations
│   │   ├── security/             # JWT and security
│   │   └── AgriConnectApplication.java
│   ├── src/main/resources/
│   │   ├── application.yml       # Configuration
│   │   └── db/                   # Database scripts
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/       # Reusable UI components
│   │   │   ├── pages/            # Page components
│   │   │   ├── services/         # HTTP and business logic
│   │   │   ├── guards/           # Route guards
│   │   │   ├── interceptors/     # HTTP interceptors
│   │   │   ├── app.component.*
│   │   │   └── app.module.ts
│   │   ├── assets/               # Images, icons
│   │   ├── styles.scss           # Global styles
│   │   ├── index.html
│   │   └── main.ts
│   ├── angular.json
│   ├── package.json
│   └── tsconfig.json
└── README.md
```

## Setup Instructions

### Prerequisites
- Java 17+
- Node.js 16+
- npm 8+
- MySQL 8.0+
- Git

### Backend Setup

1. **Install Java and Maven**
   ```bash
   # Verify Java installation
   java -version
   # Should show version 17 or higher
   ```

2. **Clone and Navigate to Backend**
   ```bash
   cd agri-connect/backend
   ```

3. **Configure Database**
   ```bash
   # Create MySQL database
   CREATE DATABASE agri_connect;
   CREATE USER 'agri_user'@'localhost' IDENTIFIED BY 'secure_password';
   GRANT ALL PRIVILEGES ON agri_connect.* TO 'agri_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

4. **Update Configuration**
   Edit `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/agri_connect
       username: agri_user
       password: secure_password
   ```

5. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
   Backend will be available at: `http://localhost:8080/api`

### Frontend Setup

1. **Install Dependencies**
   ```bash
   cd agri-connect/frontend
   npm install
   ```

2. **Start Development Server**
   ```bash
   ng serve
   # or
   npm start
   ```
   Frontend will be available at: `http://localhost:4200`

3. **Build for Production**
   ```bash
   ng build --configuration production
   ```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout
- `GET /api/auth/validate` - Validate token

### Products
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product details
- `GET /api/products/available` - Get available products
- `GET /api/products/search?keyword=` - Search products
- `GET /api/products/category/{category}` - Filter by category
- `POST /api/products` - Create product (Farmer)
- `PUT /api/products/{id}` - Update product (Farmer)
- `DELETE /api/products/{id}` - Delete product (Farmer)

### Orders
- `POST /api/orders` - Create order
- `GET /api/orders/{id}` - Get order details
- `GET /api/orders/my-orders` - Get buyer's orders
- `GET /api/orders/seller-orders` - Get farmer's incoming orders
- `PATCH /api/orders/{id}/status` - Update order status
- `PATCH /api/orders/{id}/cancel` - Cancel order

### SMS Logs
- `GET /api/sms/logs` - Get SMS history
- `GET /api/sms/logs/{orderId}` - Get SMS for specific order

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    user_type ENUM('FARMER', 'BUYER', 'ADMIN') NOT NULL,
    location VARCHAR(500),
    bio TEXT,
    active BOOLEAN DEFAULT true,
    verified BOOLEAN DEFAULT false,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    profile_image_url VARCHAR(500)
);
```

### Products Table
```sql
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    minimum_order INT DEFAULT 1,
    farmer_id BIGINT NOT NULL,
    image_url VARCHAR(500),
    available BOOLEAN DEFAULT true,
    harvest_date TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    rating INT DEFAULT 0,
    total_reviews INT DEFAULT 0,
    FOREIGN KEY (farmer_id) REFERENCES users(id)
);
```

### Orders Table
```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number VARCHAR(50) UNIQUE NOT NULL,
    buyer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED') DEFAULT 'PENDING',
    delivery_address VARCHAR(1000),
    notes VARCHAR(500),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    delivered_at TIMESTAMP,
    FOREIGN KEY (buyer_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);
```

### SMS Logs Table
```sql
CREATE TABLE sms_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recipient_number VARCHAR(20) NOT NULL,
    message_body TEXT NOT NULL,
    message_type VARCHAR(50) NOT NULL,
    status ENUM('SENT', 'FAILED', 'PENDING', 'DELIVERED') NOT NULL,
    error_message VARCHAR(500),
    twilio_message_sid VARCHAR(100),
    order_id BIGINT,
    sent_at TIMESTAMP,
    created_at TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);
```

## Twilio SMS Configuration

1. **Create Twilio Account**
   - Sign up at https://www.twilio.com
   - Get Account SID and Auth Token

2. **Configure Environment Variables**
   ```bash
   export TWILIO_ACCOUNT_SID=your_account_sid
   export TWILIO_AUTH_TOKEN=your_auth_token
   export TWILIO_PHONE_NUMBER=your_twilio_number
   ```

3. **Update application.yml**
   ```yaml
   twilio:
     account-sid: ${TWILIO_ACCOUNT_SID}
     auth-token: ${TWILIO_AUTH_TOKEN}
     phone-number: ${TWILIO_PHONE_NUMBER}
   ```

## Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

## Security Features

- **JWT Authentication**: Secure token-based authentication
- **Role-Based Access Control**: Different permissions for Farmers, Buyers, and Admins
- **Password Encryption**: BCrypt hashing for passwords
- **CORS Configuration**: Restricted cross-origin requests
- **Input Validation**: Server-side validation of all inputs
- **SQL Injection Prevention**: Using parameterized queries

## PWA Features

The Angular frontend includes Progressive Web App capabilities:
- **Service Worker**: Caches essential assets for offline access
- **Responsive Design**: Works on all devices (mobile, tablet, desktop)
- **Offline Functionality**: Core features available without internet
- **Installation**: Can be installed as native app

## Performance Optimization

- **Database Indexing**: Optimized query performance
- **Lazy Loading**: Angular components loaded on demand
- **Caching**: Service Worker for static assets
- **API Pagination**: Large datasets paginated for efficiency
- **Image Optimization**: Compressed and optimized images

## Deployment

### Docker Deployment

1. **Build Docker Images**
   ```bash
   # Backend
   docker build -t agri-connect-backend:1.0 ./backend

   # Frontend
   docker build -t agri-connect-frontend:1.0 ./frontend
   ```

2. **Run Containers**
   ```bash
   docker run -d -p 8080:8080 --name backend agri-connect-backend:1.0
   docker run -d -p 4200:4200 --name frontend agri-connect-frontend:1.0
   ```

### AWS Deployment

1. **Backend**: Deploy Spring Boot app on AWS Elastic Beanstalk
2. **Frontend**: Deploy Angular app on AWS S3 with CloudFront
3. **Database**: Use AWS RDS for MySQL

### Local Server Deployment

1. **Install on Linux Server**
   - Install Java, Node.js, MySQL
   - Clone repository
   - Run backend and frontend as services

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   ```
   Solution: Verify MySQL is running and credentials are correct
   ```

2. **CORS Error in Frontend**
   ```
   Solution: Check backend CORS configuration in application.yml
   ```

3. **SMS Not Sending**
   ```
   Solution: Verify Twilio credentials and API configuration
   ```

4. **Port Already in Use**
   ```bash
   # Change port in application.yml or use different port
   lsof -i :8080  # Find process using port
   kill -9 <PID>   # Kill process
   ```

## Future Enhancements

- [ ] Payment Gateway Integration (Stripe, PayPal)
- [ ] Advanced Analytics Dashboard
- [ ] Route Optimization for Logistics
- [ ] AI-based Price Prediction
- [ ] Mobile App (iOS & Android)
- [ ] Video Product Listings
- [ ] Farmer Training Portal
- [ ] Supply Chain Tracking with GPS
- [ ] Multi-language Support (Krio)
- [ ] Voice-based Ordering (USSD)

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

## License

This project is licensed under the MIT License - see LICENSE file for details.

## Support

For support, email support@agriconnect.sl or open an issue on GitHub.

## Acknowledgments

- Spring Boot Framework
- Angular Team
- Twilio for SMS Integration
- Bootstrap for UI Components
- Sierra Leone Agriculture Ministry

---

**Developed to empower local farmers in Sierra Leone through digital innovation**
