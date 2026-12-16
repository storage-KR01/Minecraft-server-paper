# Minecraft-server-paper

Paper 26.3 build 277 · OpenJDK 25 · Survival Hard · 10 chỗ. Java 26.3 và Bedrock qua Geyser/Floodgate, chỉ dùng whitelist, không dùng AuthMe. Chưa nghiệm thu đăng nhập bằng điện thoại. Dịch vụ không tạo firewall. Truy cập bên ngoài phụ thuộc vào VPC.

Paper chạy tại gốc repository. World đang được theo dõi sẽ thay đổi trong lúc chơi. Không checkout hoặc restore đè lên máy chủ đang chạy.

- [Khôi phục trên VM mới](docs/INSTALLATION.md)
- [Cấu hình và xác thực](docs/CONFIGURATION.md)
- [Plugin và công thức](docs/PLUGINS.md)
- [Vận hành và sao lưu](docs/OPERATIONS.md)
- [Mạng và chẩn đoán Terracotta](docs/NETWORK.md)
- [Kết quả kiểm thử](docs/TEST-REPORT.md)

**Repo công khai chứa bản chụp world và có thể tiết lộ seed.** Chỉ lưu dữ liệu đã kiểm tra, JAR có giấy phép phù hợp và cấu hình đã loại bí mật. Cần bản sao lưu riêng để khôi phục tài khoản, khóa và dữ liệu cá nhân. Không tự động push từ máy đang chạy.
