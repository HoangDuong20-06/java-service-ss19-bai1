## 1. Phân tích logic

### Mô tả vấn đề

Hệ thống thương mại điện tử sử dụng JWT (JSON Web Token) để xác thực người dùng khi truy cập các tài nguyên được bảo vệ như thông tin cá nhân, giỏ hàng và đơn hàng.

Sau khi triển khai, người dùng phản ánh rằng họ thường xuyên bị đăng xuất và phải đăng nhập lại chỉ sau một khoảng thời gian rất ngắn. Điều này làm gián đoạn quá trình sử dụng và ảnh hưởng tiêu cực đến trải nghiệm người dùng.

---

### Nguyên nhân

Trong lớp `TokenService`, thời gian sống của Access Token được cấu hình như sau:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS =
        TimeUnit.SECONDS.toMillis(30);
```

Dòng lệnh trên chuyển đổi 30 giây sang mili giây:

```text
30 × 1000 = 30000 ms
```

Điều này có nghĩa là Access Token chỉ có hiệu lực trong vòng 30 giây kể từ thời điểm được tạo.

Khi phương thức `generateAccessToken()` được gọi, hệ thống thiết lập thời gian hết hạn của token bằng cách cộng thời gian hiện tại với giá trị `ACCESS_TOKEN_EXPIRATION_MS`:

```java
Date now = new Date();
Date expiryDate =
        new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);
```

Do giá trị `ACCESS_TOKEN_EXPIRATION_MS` chỉ tương đương 30 giây nên token sẽ hết hạn sau 30 giây kể từ lúc đăng nhập thành công.

---

### Tại sao người dùng phải đăng nhập lại?

Mỗi khi người dùng gửi yêu cầu tới API, hệ thống sẽ kiểm tra tính hợp lệ của token thông qua phương thức `validateToken()`:

```java
public boolean validateToken(String token) {
    try {
        Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token);

        return true;
    } catch (Exception e) {
        return false;
    }
}
```

Khi token đã hết hạn, thư viện JWT sẽ phát sinh ngoại lệ.

Ngoại lệ này bị bắt bởi khối `catch`, khiến phương thức trả về:

```java
false
```

Hệ thống sẽ từ chối yêu cầu và yêu cầu người dùng đăng nhập lại để nhận token mới.

Do token chỉ có hiệu lực 30 giây nên người dùng liên tục phải đăng nhập lại.

---

### So sánh với yêu cầu nghiệp vụ

Theo yêu cầu nghiệp vụ:

- Access Token phải có thời hạn 15 phút.
- Hệ thống cần đảm bảo tính bảo mật.
- Người dùng phải có trải nghiệm sử dụng liền mạch.

Tuy nhiên cấu hình hiện tại:

| Yêu cầu nghiệp vụ | Cấu hình thực tế |
|------------------|------------------|
| 15 phút | 30 giây |

Ta có:

```text
15 phút = 900 giây
```

Trong khi hệ thống chỉ cho token tồn tại:

```text
30 giây
```

Như vậy thời gian sống của token đang thấp hơn yêu cầu nghiệp vụ tới:

```text
900 / 30 = 30 lần
```

Đây chính là nguyên nhân khiến người dùng phải đăng nhập lại liên tục.

---

### Giải pháp

Thay đổi cấu hình thời gian hết hạn từ 30 giây sang 15 phút:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS =
        TimeUnit.MINUTES.toMillis(15);
```

Giá trị mới:

```text
15 × 60 × 1000 = 900000 ms
```

Sau khi sửa đổi:

- Access Token có hiệu lực đúng 15 phút.
- Đáp ứng yêu cầu nghiệp vụ.
- Giảm số lần người dùng phải đăng nhập lại.
- Đảm bảo cân bằng giữa bảo mật và trải nghiệm người dùng.