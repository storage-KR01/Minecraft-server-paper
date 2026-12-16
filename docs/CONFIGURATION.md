# Cấu hình

Mẫu [server.properties](../ops/server.properties) khớp với các giá trị cần thiết trong thư mục gốc. World normal ngẫu nhiên, không có preset thử nghiệm. Seed riêng của world đọc bằng `ops/console seed`, seed có thể được đọc từ world công khai. Hard, Survival bắt buộc, PvP bật, 10 người, spawn protection 0, không hardcore, không flight. Kiểm tra riêng gamerule players_sleeping_percentage 80, command_blocks_work false, keep_inventory false và pvp true. Paper 26.3 có thể giữ khóa cũ trong properties mà gamerule vẫn khác.

## Danh tính

Offline mode không xác minh Java qua Mojang. AuthMe dùng SQLite, BCRYPT, tối thiểu 12 ký tự, tắt phiên theo IP, chặn người chưa đăng ký. Admin tạo tài khoản trước khi thêm whitelist. Geyser dùng Floodgate và tiền tố dấu chấm, khoảng trắng đổi thành gạch dưới. Không tự miễn AuthMe cho tên bắt đầu bằng dấu chấm. Kiểm thử tên Bedrock có dấu chấm và UUID thật trước khi cho phép truy cập. Tránh truyền mật khẩu offline Java qua mạng không tin cậy, dùng VPN hoặc đường hầm mã hóa. Không tái sử dụng mật khẩu Microsoft.

## Tài nguyên

4 vCPU, 9.7 GiB RAM, không swap. G1GC 2–5 GiB, view 8, simulation 6, nén 256. Giữ mặc định Paper cho lập lịch chunk, mob caps, redstone và autosave (tối đa 24 chunk/tick). Activation động vật/quái/villager 32, tracking người 128 và động vật/quái 96. Hopper chuyển 1 vật phẩm mỗi 8 tick, kiểm tra mỗi tick. Giữ armor-stands.tick để dọn hologram. Giới hạn 128 log/cây, 24 block/cụm quặng. DynLight cập nhật mỗi 4 tick, bán kính 32, chỉ theo đồ cầm. Đo lại bằng Spark khi có người chơi trước khi chỉnh thêm.
