# Cấu hình

Mẫu [server.properties](../ops/server.properties) khớp với các giá trị cần thiết trong thư mục gốc. World normal với seed cố định `-712425823741568675`, không có preset thử nghiệm. Seed riêng của world đọc bằng `ops/console seed`, seed có thể được đọc từ world công khai. Hard, Survival bắt buộc, PvP bật, 10 người, spawn protection 0, không hardcore, không flight. Kiểm tra riêng gamerule players_sleeping_percentage 80, command_blocks_work false, keep_inventory false và pvp true. Paper 26.3 có thể giữ khóa cũ trong properties mà gamerule vẫn khác.

## Danh tính

Java offline không xác minh tên qua Mojang. Chỉ dùng whitelist, không có AuthMe. Bedrock dùng Floodgate theo UUID Xbox, tên có tiền tố dấu chấm và khoảng trắng đổi thành gạch dưới. Không thêm tên Java offline tương ứng. Nên giới hạn nguồn truy cập trong VPC.

## Tài nguyên

4 vCPU, 9.7 GiB RAM, không swap. G1GC với heap khởi tạo 4 GiB và tối đa 6 GiB (`-Xms4G -Xmx6G`) để dành RAM cho backend. View 8, simulation 6, nén 256. Theo dõi MemAvailable và RSS vì Java còn dùng bộ nhớ ngoài heap và VM không có swap. Giữ mặc định Paper cho lập lịch chunk, mob caps, redstone và autosave (tối đa 24 chunk/tick). Activation động vật/quái/villager 32, tracking người 128 và động vật/quái 96. Hopper chuyển 1 vật phẩm mỗi 8 tick, kiểm tra mỗi tick. Giữ armor-stands.tick để dọn hologram. Giới hạn 128 log/cây, 24 block/cụm quặng. DynLight cập nhật mỗi 4 tick, bán kính 32, chỉ theo đồ cầm. Đo lại bằng Spark khi có người chơi trước khi chỉnh thêm.
