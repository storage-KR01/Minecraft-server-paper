# Khôi phục sang VM mới

Dùng Ubuntu, tài khoản mcadmin, JDK 25, Git, Git LFS, curl, jq, unzip, python3-yaml và systemd. Xác minh [Minecraft EULA](https://www.minecraft.net/en-us/eula) trước khi chạy. File eula.txt phản ánh lần chấp thuận của chủ máy hiện tại. Không khởi động khi chưa đồng ý. Dùng thư mục đích trống, giữ cổng game giới hạn trong lúc kiểm tra.

```bash
umask 077
cd /home/mcadmin
git clone --depth 1 -b version26-3 https://github.com/storage-KR01/Minecraft-server-paper.git minecraft-server-paper
cd minecraft-server-paper
ops/install-filters
test -s world/level.dat && test -s server.properties && test -s paper.jar
ops/download
```

Repo gồm world cả ba dimension, dữ liệu và tiến độ người chơi, cấu hình, whitelist, OP, dữ liệu plugin, Paperclip và 12 JAR plugin. ops/download kiểm tra SHA-256 các bản tải và bổ sung AnvilEnhanced cùng DynLight theo [manifest](../ops/manifest.json). Paper tải Minecraft gốc và dựng thư viện khi khởi động. Cần kết nối Internet. Xem [nguồn và giấy phép](SOURCES.md).

Giữ riêng plugins/floodgate/key.pem và plugins/Geyser-Spigot/nethernet/identity.pem. Nếu cần giữ nguyên danh tính máy chủ, sao chép qua kênh riêng với quyền 600 trước khi chạy. Nếu không, kiểm tra khóa mới và đồng bộ với proxy liên quan. Các mật khẩu RCON, TLS, khóa quản trị và IP cấm không có trên Git. Khôi phục riêng khi cần. Không sử dụng lẫn DB và world từ các thời điểm khác nhau.

```bash
sudo install -m644 ops/mc-paper.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now mc-paper
journalctl -fu mc-paper
```

Sau Done, kiểm tra `ops/console seed`, `ops/console whitelist list`, `ops/console plugins` và `ops/verify`. Kịch bản verify giả định danh sách OP trống và whitelist có người. Không chạy đồng thời hai máy chủ công khai từ cùng một bản lưu.

## Đồng bộ lại

Cài bộ lọc Git bằng ops/install-filters trong từng bản clone trước khi chạy hoặc stage. ops/start cũng thực hiện bước này. Bộ lọc giữ server.properties ở thư mục gốc, loại mật khẩu, khóa quản trị, ID bStats và IP cấm khỏi bản commit. Nếu có thuộc tính mới, cập nhật danh sách khóa an toàn trong ops/server.properties sau khi kiểm tra. Dùng ops/commit để kiểm tra file staged trước khi push.

Không tự động push dữ liệu người chơi mới. Xem xét dữ liệu cá nhân trước mỗi lần đồng bộ. Git lưu các phiên bản đã push, không thay thế backup riêng. Khi có thể dừng dịch vụ, sao lưu ngoại tuyến để đảm bảo dữ liệu plugin và world cùng thời điểm.
