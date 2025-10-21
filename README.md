# LandMap - Real Estate Platform

## 🏠 Giới thiệu
LandMap là một sàn thương mại điện tử chuyên về mua bán bất động sản, được xây dựng bằng Spring Boot và Thymeleaf. Hệ thống cung cấp một nền tảng hiện đại để kết nối người mua, người thuê với các chủ sở hữu bất động sản.

## ✨ Tính năng chính

### 🔐 Quản lý người dùng
- Đăng ký/Đăng nhập người dùng
- Phân quyền: User, Agent, Admin
- Bảo mật với Spring Security

### 🏘️ Quản lý bất động sản
- Hiển thị danh sách bất động sản
- Tìm kiếm nâng cao với nhiều tiêu chí
- Chi tiết bất động sản với hình ảnh
- Phân loại: Bán/Cho thuê
- Các loại: Nhà, Căn hộ, Villa, Đất...

### 📞 Liên hệ & Tư vấn
- Form liên hệ cho từng bất động sản
- Quản lý yêu cầu tư vấn
- Hệ thống thông báo

### 🎨 Giao diện người dùng
- Responsive design
- Giao diện hiện đại với Thymeleaf
- Tích hợp Bootstrap
- Slider hình ảnh

## 🛠️ Công nghệ sử dụng

### Backend
- **Spring Boot 3.5.5** - Framework chính
- **Spring Security** - Bảo mật và phân quyền
- **Spring Data JPA** - Truy xuất dữ liệu
- **Hibernate** - ORM
- **MySQL** - Cơ sở dữ liệu
- **Lombok** - Giảm boilerplate code

### Frontend
- **Thymeleaf** - Template engine
- **Bootstrap** - CSS framework
- **HTML5/CSS3** - Markup và styling
- **JavaScript** - Tương tác client-side

## 📋 Yêu cầu hệ thống
- Java 23+
- Maven 3.6+
- MySQL 8.0+
- IDE: IntelliJ IDEA/Eclipse/VS Code

## 🚀 Cài đặt và chạy

### 1. Clone project
```bash
git clone <repository-url>
cd LANDMAP
```

### 2. Cấu hình database
Tạo database MySQL:
```sql
CREATE DATABASE landmap;
```

Cập nhật thông tin database trong `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/landmap
spring.datasource.username=root
spring.datasource.password=Admin123
```

### 3. Chạy ứng dụng
#### Sử dụng Maven:
```bash
./mvnw spring-boot:run
```

#### Hoặc sử dụng file batch (Windows):
```bash
run.bat
```

### 4. Truy cập ứng dụng
- URL: http://localhost:7878
- Admin login: admin/admin123
- Agent login: agent1/agent123

## 📁 Cấu trúc project

```
src/
├── main/
│   ├── java/com/example/LANDMAP/
│   │   ├── entity/          # Các entity
│   │   │   ├── User.java
│   │   │   ├── Property.java
│   │   │   ├── PropertyImage.java
│   │   │   └── Contact.java
│   │   ├── repository/      # Data access layer
│   │   ├── service/         # Business logic
│   │   ├── controller/      # Web controllers
│   │   ├── config/          # Configuration
│   │   └── dto/             # Data transfer objects
│   └── resources/
│       ├── templates/       # Thymeleaf templates
│       ├── static/          # CSS, JS, images
│       └── application.properties
```

## 🎯 Chức năng chính

### Trang chủ (/)
- Hiển thị bất động sản nổi bật
- Form tìm kiếm nhanh
- Bất động sản mới nhất

### Danh sách bất động sản (/properties)
- Tìm kiếm với nhiều tiêu chí
- Phân trang
- Lọc theo giá, vị trí, loại nhà

### Chi tiết bất động sản (/properties/{id})
- Thông tin chi tiết
- Thư viện hình ảnh
- Form liên hệ
- Bất động sản tương tự

### Đăng nhập/Đăng ký (/login, /register)
- Xác thực người dùng
- Phân quyền theo role

## 🔧 API Endpoints

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | / | Trang chủ |
| GET | /properties | Danh sách bất động sản |
| GET | /properties/{id} | Chi tiết bất động sản |
| GET | /properties/for-rent | BĐS cho thuê |
| GET | /properties/for-sale | BĐS bán |
| POST | /properties/{id}/contact | Gửi liên hệ |
| GET | /login | Trang đăng nhập |
| POST | /register | Đăng ký tài khoản |

## 🗄️ Database Schema

### Bảng users
- id, username, email, password
- full_name, phone_number, address
- role (USER, AGENT, ADMIN)
- created_at, updated_at

### Bảng properties
- id, title, description, price
- listing_type (FOR_SALE, FOR_RENT)
- property_type (HOUSE, APARTMENT, VILLA...)
- address, city, state, zip_code
- bedrooms, bathrooms, garages
- square_feet, lot_size, year_built
- amenities, featured, available
- owner_id (FK to users)

### Bảng property_images
- id, image_url, alt_text
- is_main, display_order
- property_id (FK to properties)

### Bảng contacts
- id, full_name, email, phone_number
- message, type, created_at, is_read
- property_id, user_id (FK)

## 🎨 Tùy chỉnh giao diện

### CSS Framework
- Bootstrap 5 cho responsive
- Custom CSS trong `/assets/css/styles.css`
- Icon font từ Icomoon

### Template Structure
- Header: Navigation và logo
- Hero Section: Banner với form tìm kiếm
- Content: Hiển thị bất động sản
- Footer: Thông tin liên hệ

## 🔒 Bảo mật

### Spring Security Configuration
- Authentication với username/password
- Authorization theo role
- CSRF protection
- Session management

### Password Encoding
- BCrypt password encoder
- Secure password hashing

## 📱 Responsive Design
- Mobile-first approach
- Tablet và desktop optimization
- Touch-friendly interface

## 🚀 Deployment

### Local Development
```bash
./mvnw spring-boot:run
```

### Production Build
```bash
./mvnw clean package
java -jar target/LANDMAP-0.0.1-SNAPSHOT.jar
```

## 🤝 Đóng góp
1. Fork project
2. Tạo feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## 📞 Hỗ trợ
- Email: support@landmap.com
- Documentation: /docs
- Issues: GitHub Issues

## 📄 License
MIT License - xem file LICENSE để biết thêm chi tiết.

---
**LandMap Team** - Xây dựng tương lai bất động sản số 🏠✨
