## 1. So sánh `@RestControllerAdvice` và `@AfterThrowing`

| Tiêu chí                  | `@RestControllerAdvice`               | `@AfterThrowing`                       |
|---------------------------|---------------------------------------|----------------------------------------|
| Phạm vi hoạt động         | Hoạt động ở tầng Controller / Web API | Hoạt động ở tầng Service theo Pointcut |
| Mục đích chính            | Xử lý và chuẩn hóa HTTP Response      | Bắt ngoại lệ để ghi log, audit         |
| Can thiệp JSON Response   | Có thể custom JSON trả về             | Không phù hợp để sửa HTTP Response     |
| Ẩn StackTrace khỏi Client | Dễ dàng kiểm soát                     | Không xử lý response trực tiếp         |
| Ghi log ngầm              | Có thể làm nhưng không tối ưu         | Rất phù hợp                            |
| Làm sạch tầng Service     | Không cần try-catch lồng nhau         | Không cần chèn log thủ công            |
| Coupling với Web Layer    | Có liên quan HTTP/API                 | Không phụ thuộc Web                    |
| Độ phù hợp nghiệp vụ      | Chuẩn hóa JSON lỗi cho Frontend       | Audit log nội bộ bí mật                |

---

# 2. Lựa chọn công cụ phù hợp

## Dùng `@RestControllerAdvice`

- Xử lý exception toàn cục
- Trả JSON chuẩn cho Frontend

Ví dụ:

```json
{
  "status": 404,
  "message": "Không tìm thấy"
}
```

---

## Dùng `@AfterThrowing`

- Ghi log nội bộ
- Theo dõi lỗi ngầm
- Không làm lộ StackTrace ra API
- Không làm “rác” tầng Service

---

# 3. Kết luận

| Nhiệm vụ                     | Công cụ phù hợp         |
|------------------------------|-------------------------|
| Chuẩn hóa HTTP Response JSON | `@RestControllerAdvice` |
| Audit log / Logging bí mật   | `@AfterThrowing`        |

---

# 4. Triển khai kết hợp hai giải pháp

## 4.1 Custom Exception

```java
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

---

## 4.2 Global Exception Handler (`@RestControllerAdvice`)

```java

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> handleNotFound(ResourceNotFoundException ex) {

        Map<String, Object> response = new HashMap<>();

        response.put("status", 404);
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(response);
    }
}
```

---

## 4.3 Logging Aspect (`@AfterThrowing`)

```java

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @AfterThrowing(
            pointcut = "execution(* com.example.service..*(..))",
            throwing = "ex"
    )
    public void logException(Exception ex) {

        log.error("Lỗi xảy ra: {}", ex.getMessage(), ex);
    }
}
```

---

## 4.4 Service

```java

@Service
public class CourseService {

    public String findCourse(Long id) {

        throw new ResourceNotFoundException("Không tìm thấy");
    }
}
```

---

# 5. Ưu điểm của cách kết hợp này

- Frontend luôn nhận JSON đồng nhất
- Không lộ StackTrace
- Log đầy đủ để debug nội bộ
- Service sạch, không try-catch dư thừa
- Đúng separation of concerns
- Dễ mở rộng toàn hệ thống