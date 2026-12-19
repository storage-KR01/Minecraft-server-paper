# Kiểm thử nội bộ ngày 16/12/2026 UTC

## Phạm vi đã kiểm chứng

- Ubuntu 26.04.1 LTS x86_64, 4 vCPU, 9.7 GiB RAM, 8.0 GiB khả dụng ban đầu, không swap. Không thấy tiến trình Java hay dịch vụ Minecraft khác. Cổng game trống, nftables ban đầu không có rule.
- Paper 26.3 build 277 stable, OpenJDK 25.0.5.1. Hash tải về đúng manifest. 14 plugin bật, Paper và Geyser đạt Done. Chunky không có tác vụ.
- Đã thực hiện start, stop, restart, status, journal, save-all flush. World lưu ba dimension. Seed không đổi sau restart. Ngủ 80%, keep_inventory false, command_blocks_work false, pvp true. Hard, OP và whitelist trống.
- ops/verify đối chiếu properties, cấu hình mộ, Floodgate và SQLite quick_check của AuthMe và BackPacksPlus. Archive initial.tgz có level.dat và DB.
- Java loopback trả protocol 777 và 10 slot. LocalProbe bị AuthMe từ chối trước đăng ký. Sau khi tạo tài khoản tạm qua console, whitelist vẫn từ chối. Đã xóa tài khoản và kiểm tra còn 0 bản ghi. Đây là kiểm thử giao thức.
- TCP 25565, UDP và TCP 19132 lắng nghe. Hai STUN server trả cùng mapping IPv4. Thiếu quyền đọc VPC. Đã gỡ lớp cách ly trên VM lúc 10:18 UTC.
- Git fsck và git lfs fsck đạt. Đã thêm .gitattributes khi chuyển thư mục, không có pointer LFS. Không đọc được quota billing cá nhân.

## Phát hiện và xử lý

|Hiện tượng|Xử lý và kết quả|
|---|---|
|Geyser mặc định online|Đổi sang floodgate và xác minh sau restart|
|Gamerule command block vẫn true dù property false|Đặt minecraft:command_blocks_work false và đọc lại|
|Thiếu PacketEvents cho AuthMe|Cài 2.15.1, hết cảnh báo inventory|
|AuthMe thiếu MaxMind và URL mẫu|Tắt GeoIP tùy chọn, thay thông báo, kiểm tra phản hồi|
|AnvilEnhanced yêu cầu ProtocolLib cho bypass|Tắt bypass để giữ giới hạn vanilla|
|SIGTERM khiến GravesX báo crash và lỗi Kotlin lúc thoát|ExecStop gửi stop, đợi Java thoát. Không lặp lại|
|Chạm giới hạn khởi động do nhiều lần thử|Reset-failed thủ công và giữ giới hạn|
|Chặn UDP gây STUN timeout|Chỉ nhận phản hồi established từ cổng STUN, đã có hai mapping|
|Probe trước Done bị timeout|Chờ Done rồi thử lại thành công|
|Cảnh báo offline, GravesX library manager và armor stand|Giữ offline theo yêu cầu, thư viện tải thành công, armor-stands.tick true|

## Chưa nghiệm thu

Cần Java 26.3 và Bedrock Android/iOS có Xbox thật để thử đăng nhập hợp lệ, sai mật khẩu, quyền trước và sau login, giả mạo danh tính, whitelist theo UUID, cùng world và từ chối lệnh quản trị. Chưa đo tải 10 người, reboot VM, khôi phục backup hoặc độ trễ Internet.

Kiểm tra từng tính năng trong PLUGINS.md bằng Survival. Thử mộ hai người ở giây 599 và 601, unload, restart, balo đang mang. Kiểm tra thao tác chạm và chuột, kéo thả, lồng balo, mở cùng lúc, rương đôi, mất kết nối, chi phí XP, hiệu lực phù phép, ánh sáng sau khi đổi dimension và thoát. Chưa xác nhận chống dupe hay mất đồ bằng gameplay.

## Đo không tải

Paper Done lúc 09:52:52 UTC sau 44,239 giây. Lấy mẫu mỗi 30 giây từ 09:52:59 đến 09:58:00, cùng PID 16062, 0 restart tự động. Không thấy ERROR hoặc exception trong log lần cuối. Spark báo 20 TPS trong 5 phút. Phút cuối MSPT trung vị 0,2, p95 0,3, tối đa 108,6 ms. Có tick vượt ngân sách 50 ms, chưa rõ nguyên nhân. CPU tiến trình 1%, hệ thống 6% trong phút cuối. RSS 2,39 GiB. Còn 51 GiB đĩa. Không suy rộng kết quả này sang tải thực.

## Di chuyển sau sự cố điện thoại

Đã dừng sạch, lưu archive trước khi chuyển và so sánh SHA-256 của level.dat hai bên. Seed đối chiếu qua console không đổi. Đã thay GravesX bằng BetterRIP 1.5.0, kiểm tra SHA-512 Modrinth, quyền và cấu hình 10 phút, kiểm tra đường xử lý hết hạn qua mã JAR. Không có mộ đang hoạt động để thử mất đồ sau restart hoặc unload. Giữ nguyên các plugin khác.

Paper Done lần đầu ở thư mục gốc lúc 10:10:18 UTC. save-all flush phản hồi Saved the game. Script backup mới dừng server, ghi archive và khởi động lại. Done lúc 10:11:38 sau 38,168 giây. Cả 14 plugin bật, /graves help phản hồi. Cảnh báo offline mode vẫn đúng với cấu hình. AuthMe không có plugin phân nhóm quyền ngoài, nhưng đã từ chối login chưa đăng ký. Không xác nhận đăng nhập thành công bằng client.

Đã clone branch từ GitHub vào thư mục riêng và chạy ops/download. Kiểm tra đủ 12 file region trên ba dimension, tải lại Paper và JAR còn thiếu, hash manifest đạt. Không chạy server thứ hai. Khôi phục đầy đủ cần archive riêng. GitHub cảnh báo Geyser 51,35 MiB, dưới ngưỡng 100 MiB.

## Chuyển sang whitelist

Đã gỡ AuthMe khỏi thư mục nạp và manifest. Paper bật 13 plugin, nạp 4 UUID Floodgate và từ chối tài khoản ngoài danh sách. Chưa thử đăng nhập Xbox thật. Whitelist được đưa vào Git trong đợt đồng bộ sau đó.

## Đồng bộ dữ liệu công khai

Ngày 16/12/2026 lúc 12:15:11 UTC, Paper xác nhận lưu world bằng save-all flush. Commit beceefb chứa dữ liệu gameplay, whitelist và các dimension. Dữ liệu được thu khi server vẫn chạy. Đã kiểm tra 12.510 mục trong các region thay đổi bằng giải nén, kiểm tra JSON, NBT nén và SQLite quick_check. Không mô phỏng khôi phục đăng nhập hoặc đối chiếu vật phẩm trong game.

## 2026-12-17 UTC · Rương, balo và Chunky

Paper 26.3 đạt Done lúc 16:58 UTC sau khi dừng an toàn và sao lưu. 14 plugin gồm SortedChest 2.0 và GlowingOres 1.0.0 đã bật. ops/verify kiểm tra hash, whitelist, cấu hình và SQLite thành công. Geyser đăng ký bốn skin và tạo gói có đủ bốn PNG. Có người chơi vào qua Geyser và Floodgate lúc 18:51 UTC. Chưa xác minh bằng mắt texture, ánh sáng quặng hay thao tác rương trên client. Cần thử nâng cấp, chuyển đồ, đóng mở, sắp xếp, chặn phá khi còn đồ và kiểm tra tồn kho qua restart.

Chunky square Overworld tâm 0,0 hoàn tất 11/11. Mỗi mốc đã save-all flush, kiểm tra minecraft:full trong phạm vi và đối chiếu SHA GitHub. Không thiếu chunk nào. Số đếm dưới đây chỉ tính các chunk giao với hình vuông yêu cầu, có thể khác số Chunky xử lý ở biên.

|Bán kính|Chunk đã kiểm tra|Commit|
|---:|---:|---|
|3500|191844|49df402|
|4000|251001|2653f17|
|4500|318096|85bd9c1|
|5000|391876|c5c26b8|
|5500|473344|6d45c18|

Đến 20:30 UTC không có ERROR hoặc Exception. Có cảnh báo offline mode, ba cảnh báo ICE errno=101 và 15 cảnh báo chuyển động ngựa. Spark lúc 20:30 ghi nhận TPS 15 phút đạt 20, MSPT trung vị một phút 5,5 ms và p95 7,3 ms.

## Nâng balo qua Geyser · 19/12/2026

Trên Geyser 2.12.2 b1338, sáu lần ngắt kết nối ở bước giải mã kết quả crafting trong ItemStackRequestPacket. Log ghi ItemDefinition null. Chưa xác định ID gây lỗi. Giữ Geyser và texture hiện có. BackpackBridge chuyển riêng nâng cấp Bedrock sang lệnh phía Paper, không sửa bộ giải mã.

Thử trên Paper 26.3-277 cách ly, SQLite mới, bot Java Survival và plugin kiểm thử điều khiển sự kiện. Bật quyền bảo vệ trên bot để thử cùng nhánh xử lý với Bedrock. Kết quả nâng ở bàn trả PLAYER_HEAD khi không bật và AIR khi bật. Khi thiếu vàng, thiếu quyền, còn đang mở giao diện hoặc mang hai balo cùng ID, lệnh từ chối. Thử gọi liên tiếp hai lần chỉ trừ 8 trong 9 thỏi vàng, Advanced giữ 22 táo chia hai ô và cùng ID. Khởi động lại, mở lại đủ táo. Nâng Mega trừ 8 trong 9 kim cương và giữ đủ đồ. Đọc số liệu bằng log Paper và SQLite do bot có cảnh báo giải mã một số gói. Chưa thử thao tác cảm ứng hoặc bắt tay bằng máy Bedrock thật. Không cấp đồ thử trên server chính.

Trên máy chính, Paper khởi động hoàn tất lúc 08:13:09 UTC. BackPacksPlus, BackpackBridge 1.0.0, Floodgate và Geyser đã nạp. Lệnh /bpupgrade có trong trợ giúp. Cả 4 texture có trong resource pack. SQLite trước và sau khởi động lại đều qua integrity_check, đủ 6 ID cùng loại và nội dung. Không thay đổi thiết lập mạng.

## Trở lại bàn chế tạo thủ công · 19/12/2026

Phần này thay thế hướng dẫn nâng cấp bằng lệnh ở lần thử trước. Đã bỏ BackpackBridge. PackPreview chỉ thay đổi gói hiển thị ô số 0 của bàn 3×3 cho bản Bedrock, không can thiệp sự kiện chế tạo hoặc cập nhật túi đồ.

Trên Paper cách ly cùng BackPacksPlus 2.1.0, PacketEvents 2.15.1 và Floodgate, bộ thử đặt nguyên liệu vào ma trận rồi bot Java nhấc kết quả. Khi ép bật nhánh xem trước của Bedrock trên bot, gói gửi đi không còn profile ở ô kết quả, trong khi vật phẩm trên server vẫn có profile. Thử Basic → Advanced → Mega, mỗi lần nhấc đều làm trống 9 ô, trả đúng một balo, giữ ID và 22 táo. Vàng và kim cương đều từ 9 còn 1. Khi chạy đối chứng Java không bật nhánh đó, bot có cảnh báo đọc gói và bỏ qua lần nhấp đầu. Đóng bàn trả nguyên liệu. Kết nối lại để thử thành công Basic → Advanced với profile giữ nguyên. Đối chiếu bằng log Paper. Đây là thử nghiệm nhánh hiển thị trên bản sao, chưa xác nhận trực tiếp thao tác cảm ứng và quá trình giải mã ở Geyser bằng máy Bedrock thật.

Máy chính đạt Done lúc 08:27:46 UTC. Paper trả về lệnh không xác định khi kiểm tra /bpupgrade. BackPacksPlus và PackPreview đã nạp. SQLite trước và sau restart cùng 6 bản ghi, không đổi ID, loại hoặc nội dung. Bộ tài nguyên Geyser vẫn chứa cả 4 texture.
