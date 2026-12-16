# Minecraft-server-paper

Paper 26.3 build 277 · OpenJDK 25 · Survival Hard · 10 chỗ. Java 26.3 và Bedrock qua Geyser/Floodgate, chỉ dùng whitelist, không dùng AuthMe. Đã ghi nhận người chơi qua Floodgate. Dịch vụ không tạo firewall. Truy cập bên ngoài phụ thuộc vào VPC.

Paper chạy tại gốc repository. World đang được theo dõi sẽ thay đổi trong lúc chơi. Không checkout hoặc restore đè lên máy chủ đang chạy.

- [Khôi phục trên VM mới](docs/INSTALLATION.md)
- [Cấu hình và xác thực](docs/CONFIGURATION.md)
- [Plugin và công thức](docs/PLUGINS.md)
- [Vận hành và sao lưu](docs/OPERATIONS.md)
- [Mạng và chẩn đoán Terracotta](docs/NETWORK.md)
- [Kết quả kiểm thử](docs/TEST-REPORT.md)

**Repo công khai chứa seed, world, whitelist, UUID và dữ liệu gameplay.** Khóa Floodgate, danh tính NetherNet và bí mật quản trị được giữ riêng. Sau khi clone, chạy `ops/install-filters` trước lần chạy Paper đầu tiên để bảo vệ dữ liệu nhạy cảm. Khi khởi động bằng systemd, ops/start tự tải AnvilEnhanced và DynLight nếu thiếu, sau đó kiểm tra SHA-256. Xem [nguồn và giấy phép](docs/SOURCES.md). Các thay đổi khi chơi chưa tự động đồng bộ.
