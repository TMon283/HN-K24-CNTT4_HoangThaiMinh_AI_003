# Báo Cáo Rikkei Cinema

Tài liệu đã được chuẩn hóa định dạng Markdown để thuận tiện cho việc nộp bài, chia sẻ và quản lý phiên bản.

---

Phần 1:
- Prompt 1:
  You are a programmer with many years of experience. Currently, the ticket booking system tightly couples fare calculation logic, promotion combos, and point accumulation into a single function, which seriously violates software design principles. Please refactor the calculation and payment system based on the source code I send below and save the new source code into the 'refactoring' folder. The new source code must ensure that adding a new seat type, creating a new promotion strategy, or changing the notification/points mechanism won’t require touching or modifying the core calculation functions. Only modify the old function, separating the logic that is currently all in one function into flexible structures, without adding other files.

public class TicketingService {
public Ticket bookTicket(User user, ShowTime show, List<Seat> seats, String discountCode) {
double total = 0;
for (Seat s : seats) {
if (s.getType().equals("VIP")) total += show.getBasePrice() + 20000;
else if (s.getType().equals("SWEETBOX")) total += show.getBasePrice() + 50000;
else total += show.getBasePrice();
}

        if (discountCode != null) {
            if (discountCode.equals("STUDENT")) total = total * 0.9;
            else if (discountCode.equals("FESTIVAL")) total = total - 40000;
        }
        
        int loyaltyPoints = (int) (total / 10000);
        user.addPoints(loyaltyPoints);
        
        System.out.println("Push notification to user device: Ticket booked!");
        return new Ticket(user, show, seats, total);
    }
}

- Prompt 2:
  split the static final classes in the TicketingService file into separate classes

Phần 2:
- Prompt 1:
package com.rikkei.security;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";

    @Overrideprotected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)throws ServletException, IOException {
            
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            String username = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
                    
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Logic set Authentication vào SecurityContext (đã rút gọn)
            }
        }
        
        filterChain.doFilter(request, response);
    }
}

You are a backend expert. The system is having issues. Instead of returning an HTTP 401 Unauthorized error with a standard JSON message when the token has a wrong signature, the server crashes and throws an HTTP 500 Internal Server Error. Below is a portion of the log extracted from the server.

io.jsonwebtoken.security.SignatureException: JWT signature does not match locally computed signature.
at io.jsonwebtoken.impl.DefaultJwtParser.parse(DefaultJwtParser.java:381)
at com.rikkei.security.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:45)
at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:119)

Find a solution to centrally handle this error at the highest layer of the application, ensuring that all authentication-related errors return a consistent JSON format (e.g., '{"error": "Unauthorized", "message": "..."}'). Provide code snippets for the solution and explain why using a simple try-catch inside the Filter function is not recommended.Only modify the code in JwtAuthenticationFilter

Phần 3:
Prompt: A cinema chain has just approached your company to order the development of a comprehensive technology platform called "Rikkei Cinema." The customer outlined the following core operations:
- User management: customers, ticket check staff, cinema managers
- Dynamic pricing operations: base price depends on the movie format (2D/3D/IMAX)
- Time-based surcharge: Peak hours (7 PM-9 PM) increase 15%. On Tuesdays, fixed price 50,000 VND for 2D tickets
- Food combo: If purchased with a Family Combo, 10% off total ticket value
- Real-time seat booking: When a customer selects a seat, that seat must immediately display a "Held" status on all other customers' screens

As a system analyst, please do the following tasks for me:
1. Propose a suitable Tech Stack (pay attention to real-time processing technology) for the customer requirements above and provide a convincing rationale for the customer
2. Break down the business operations and identify the core entities of the database along with their important attributes
3. Create PlantUml format ERD diagram code based on the entities finalized in the previous task

- Nhiệm vụ 1:
# 1. Tóm tắt giải pháp công nghệ cho Rikkei Cinema

| Thành phần              | Công nghệ đề xuất     |
| ----------------------- | --------------------- |
| Frontend Web            | ReactJS + TypeScript  |
| Mobile App              | Flutter               |
| Backend                 | Java Spring Boot      |
| Database                | PostgreSQL            |
| Cache / Locking         | Redis                 |
| Real-time               | WebSocket (STOMP)     |
| Authentication          | JWT + Spring Security |
| Message Queue (mở rộng) | RabbitMQ              |
| Triển khai              | Docker + Kubernetes   |

---

# Phản biện và bảo vệ đề xuất

## 1. Backend sử dụng Spring Boot

### Tôi đồng ý

### Vì sao?

* Hệ thống rạp chiếu phim có nhiều nghiệp vụ phức tạp:

    * Định giá động
    * Khuyến mãi
    * Đặt vé
    * Quản lý suất chiếu
    * Phân quyền người dùng

* Spring Boot phù hợp với các hệ thống enterprise có nhiều business rule.

* Hỗ trợ Transaction rất mạnh, tránh tình trạng bán trùng ghế.

* Dễ mở rộng thành Microservice nếu hệ thống phát triển lớn hơn.

---

## 2. Database sử dụng PostgreSQL

### Tôi đồng ý

### Vì sao?

* Đây là hệ thống giao dịch tài chính (bán vé).
* Tính chính xác dữ liệu quan trọng hơn tốc độ ghi cực nhanh.

Ví dụ:

```text
Khách A đặt ghế A1
Khách B đặt ghế A1 cùng lúc
```

PostgreSQL đảm bảo chỉ một giao dịch thành công.

Ngoài ra:

* ACID mạnh.
* Hỗ trợ khóa bản ghi (Row Locking).
* Phù hợp với nghiệp vụ đặt vé.

---

## 3. Redis cho quản lý ghế đang giữ

### Tôi đồng ý

### Vì sao?

Yêu cầu quan trọng nhất của đề bài:

> Khi khách hàng chọn ghế, tất cả người dùng khác phải thấy trạng thái "Đang giữ" ngay lập tức.

Nếu lưu trạng thái giữ ghế trong PostgreSQL:

```sql
SELECT
UPDATE
    COMMIT
```

liên tục sẽ tạo áp lực lớn lên database.

Redis giải quyết tốt hơn:

```text
Seat:A5_Show:1001
TTL = 5 phút
```

Ưu điểm:

* Truy xuất cực nhanh.
* Có cơ chế tự hết hạn (TTL).
* Không làm ảnh hưởng hiệu năng Database chính.

---

## 4. WebSocket cho nghiệp vụ Real-time

### Tôi đồng ý

### Vì sao?

Đề bài yêu cầu:

> Hiển thị trạng thái ghế cho tất cả khách hàng khác ngay lập tức.

Nếu dùng REST API:

```text
Frontend phải gọi API mỗi 1 giây
```

(Polling)

→ Lãng phí tài nguyên.

WebSocket cho phép:

```text
Khách A giữ ghế
      ↓
Server nhận sự kiện
      ↓
Broadcast ngay lập tức
      ↓
Khách B, C, D cập nhật giao diện
```

Đây là giải pháp tiêu chuẩn của:

* CGV
* Lotte Cinema
* Ticketbox
* Ticketmaster

---

## 5. ReactJS cho Web

### Tôi đồng ý

### Vì sao?

Hệ thống có nhiều màn hình động:

* Chọn ghế
* Hiển thị trạng thái ghế realtime
* Dashboard quản trị
* Quản lý suất chiếu

React hỗ trợ:

* Component-based.
* Virtual DOM.
* Kết hợp WebSocket rất tốt.

Giúp trải nghiệm đặt vé mượt mà.

---

## 6. Flutter cho Mobile

### Tôi đồng ý

### Vì sao?

Khách hàng cần:

```text
Android
iOS
```

Flutter cho phép:

* Một codebase.
* Giảm chi phí phát triển.
* Giao diện đẹp.
* Hỗ trợ WebSocket realtime.

Chi phí thấp hơn phát triển riêng:

```text
Android Native + iOS Native
```

---

## 7. JWT + Spring Security

### Tôi đồng ý

### Vì sao?

Đề bài có 3 nhóm người dùng:

```text
CUSTOMER
STAFF
MANAGER
```

JWT giúp:

* Xác thực Stateless.
* Dễ mở rộng nhiều server.
* Phân quyền theo Role.

Ví dụ:

```text
MANAGER
    -> Quản lý phim

STAFF
    -> Soát vé

CUSTOMER
    -> Đặt vé
```

---

## 8. RabbitMQ

### Tôi tạm thời chưa đồng ý triển khai ngay

### Vì sao?

Trong phạm vi đề bài hiện tại:

* Chưa có yêu cầu gửi email hàng loạt.
* Chưa có thông báo quy mô lớn.
* Chưa có xử lý nền phức tạp.

Do đó:

```text
Version 1
→ Chưa cần RabbitMQ
```

Có thể bổ sung ở giai đoạn mở rộng:

* Gửi vé điện tử
* Gửi email marketing
* Thông báo khuyến mãi
* Đồng bộ dữ liệu báo cáo

Điều này giúp tiết kiệm chi phí hạ tầng ban đầu.

---

## 9. Kubernetes

### Tôi chưa đồng ý triển khai ngay

### Vì sao?

Nếu chuỗi rạp mới vận hành:

```text
5 - 10 rạp
```

thì:

```text
Docker + Docker Compose
```

đã đáp ứng tốt.

Kubernetes phù hợp khi:

```text
50+
100+
rạp
```

hoặc hàng trăm nghìn người dùng đồng thời.

Triển khai Kubernetes từ đầu có thể:

* Tăng chi phí.
* Tăng độ phức tạp vận hành.

---

# Đề xuất cuối cùng cho khách hàng

## Giai đoạn MVP (khuyến nghị)

```text
ReactJS
Flutter
Spring Boot
PostgreSQL
Redis
WebSocket
JWT
Docker
```

## Giai đoạn Scale-up

```text
RabbitMQ
Kubernetes
Redis Cluster
Microservices
```

Giải pháp này đáp ứng đầy đủ yêu cầu hiện tại của Rikkei Cinema, đặc biệt là nghiệp vụ **đặt ghế real-time**, đồng thời tối ưu chi phí triển khai ở giai đoạn đầu nhưng vẫn sẵn sàng mở rộng trong tương lai.

- Nhiệm vụ 2: Danh sách các Entity: User, Cinema, Room, Movie, ShowTime, Seat, Ticket, Booking, Combo, Booking_Combo, Seat_Hold
- Nhiệm vụ 3: PlantUML ERD Diagram Code

@startuml
hide circle
skinparam linetype ortho

entity User {
* user_id : UUID
  --
  full_name : VARCHAR
  email : VARCHAR
  phone : VARCHAR
  password_hash : VARCHAR
  role : ENUM
  }

entity Cinema {
* cinema_id : BIGINT
  --
  cinema_name : VARCHAR
  address : VARCHAR
  }

entity Room {
* room_id : BIGINT
  --
  cinema_id : BIGINT
  room_name : VARCHAR
  capacity : INT
  }

entity Movie {
* movie_id : BIGINT
  --
  title : VARCHAR
  duration : INT
  format_type : ENUM
  description : TEXT
  }

entity Showtime {
* showtime_id : BIGINT
  --
  movie_id : BIGINT
  room_id : BIGINT
  start_time : DATETIME
  end_time : DATETIME
  base_price : DECIMAL
  }

entity Seat {
* seat_id : BIGINT
  --
  room_id : BIGINT
  seat_code : VARCHAR
  row_no : VARCHAR
  seat_type : VARCHAR
  }

entity Booking {
* booking_id : BIGINT
  --
  customer_id : UUID
  booking_time : DATETIME
  total_amount : DECIMAL
  status : VARCHAR
  }

entity Ticket {
* ticket_id : BIGINT
  --
  booking_id : BIGINT
  showtime_id : BIGINT
  seat_id : BIGINT
  original_price : DECIMAL
  final_price : DECIMAL
  }

entity Combo {
* combo_id : BIGINT
  --
  combo_name : VARCHAR
  price : DECIMAL
  }

entity Booking_Combo {
* booking_id : BIGINT
* combo_id : BIGINT
  --
  quantity : INT
  }

entity Seat_Hold {
* hold_id : BIGINT
  --
  seat_id : BIGINT
  showtime_id : BIGINT
  user_id : UUID
  hold_time : DATETIME
  expire_time : DATETIME
  status : VARCHAR
  }

Cinema ||--o{ Room

Room ||--o{ Seat

Movie ||--o{ Showtime

Room ||--o{ Showtime

User ||--o{ Booking

Booking ||--o{ Ticket

Seat ||--o{ Ticket

Showtime ||--o{ Ticket

Booking ||--o{ Booking_Combo

Combo ||--o{ Booking_Combo

User ||--o{ Seat_Hold

Seat ||--o{ Seat_Hold

Showtime ||--o{ Seat_Hold

@enduml

![img.png](img.png)#   H N - K 2 4 - C N T T 4 _ H o a n g T h a i M i n h _ A I _ 0 0 3  
 