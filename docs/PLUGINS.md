# Plugin

Tất cả 14 plugin được Paper 26.3 nhận và bật trên OpenJDK 25. Các bản Modrinth có khai báo 26.3 và không yêu cầu plugin ngoài danh sách. Thư viện Maven do Paper hoặc plugin tải khi khởi động. [Manifest](../ops/manifest.json) lưu URL chính xác và SHA-256. Xem [nguồn và giấy phép](SOURCES.md) cho từng JAR. Không có yêu cầu mod client để dùng cấu hình này.

Trong bảng, J là Java 26.3, B là Bedrock qua Geyser. “Chờ” là đã nạp phía server, chưa kiểm tra tương tác trên thiết bị. Đường dẫn tính từ plugins. Quyền admin chỉ dành cho console trong triển khai này.

|Plugin và nguồn|Bản|Chức năng, lệnh và quyền|Cấu hình|Kết quả J / B|
|---|---|---|---|---|
|[Geyser-Spigot](https://geysermc.org/download/)|2.12.2 b1338|Cầu nối, cần Floodgate theo cấu hình này. Console geyser version, geyser list|Geyser-Spigot/config.yml|J 26.3 / B 26.40–26.70 theo console, chờ đăng nhập|
|[Floodgate](https://geysermc.org/download/)|2.2.5 b141|Danh tính Xbox qua Geyser, console fwhitelist add/remove|floodgate/config.yml|J không áp dụng / B chờ xác thực|
|[PacketEvents](https://modrinth.com/plugin/packetevents)|2.15.1|API gói tin, không cấp lệnh người chơi|Mặc định|J / B chờ kiểm tra inventory|
|[Chunky](https://modrinth.com/plugin/chunky)|1.5.120|Console chunky progress, chunky radius, chunky start|Chunky/config.yml|Lệnh progress đạt, dùng chung world|
|[BetterTimber](https://modrinth.com/plugin/bettertimber)|4.12.0|Dùng rìu, bettertimber.use mặc định. Cúi để bỏ qua|BetterTimber/config.yml|J / B chờ|
|[Veinminer](https://modrinth.com/plugin/veinminer)|2.14.1|Dùng cuốc đúng loại trên nhóm ores, permissionRestricted tắt, không bắt buộc client|Veinminer/settings.json và groups.json|J / B chờ|
|[BetterRIP](https://modrinth.com/plugin/betterrip/version/V5DkYblz)|1.5.0|Tương tác trực tiếp, /graves help, betterrip.use. Tắt betterrip.teleport, betterrip.open.others và betterrip.admin|BetterRIP/config.yml|J và B chờ gameplay, chế độ Bedrock bật|
|[TeaWaystones](https://modrinth.com/plugin/teawaystones)|1.0.9|Chế tạo, đặt và tương tác, không cần lệnh quản trị|TeaWaystones/config.yml|J / B chờ|
|[BackPacksPlus](https://modrinth.com/plugin/backpacks-plus)|2.1.0|/bp, backpacks.use và backpacks.craft theo cấp, không give/admin|BackPacksPlus/backpacks.yml và config.yml|SQLite đạt, J / B chờ|
|[OreXRay](../src/xray/OreXRay.java)|1.0.0 nội bộ|/xray, quyền orexray.use mặc định cho người chơi|Paper API 26.3|Chờ kiểm tra hiển thị Java và Bedrock|
|[GlowingOres](../src/glowingores/GlowingOres.java)|1.0.0 nội bộ|Tự động khi nhìn thấy quặng lộ thiên, không cần lệnh|Mã nguồn, Paper API 26.3|J hiển thị sáng, B hạt sáng, chờ kiểm tra client|
|[SortedChest](../src/SortedChest.java)|2.0 nội bộ|Nâng cấp và sắp xếp Survival, tự sắp khi người cuối đóng, không lệnh|Mã nguồn, Paper API 26.3|Biên dịch và bật, J / B chờ|
|[DynLight](https://modrinth.com/plugin/dynlight)|0.1.0|Cầm đuốc, gửi block ảo, không lệnh|DynLight/config.yml|J / B chờ, chưa xác nhận Geyser dịch ánh sáng|
|[TimeBar](https://modrinth.com/plugin/timebar)|1.5.2|Boss bar tự hiện, không cần đồng hồ|TimeBar/config.yml|J / B chờ|
|[AnvilEnhanced](https://modrinth.com/plugin/anvilenhanced)|3.0.4|Đe và XP, group.default. Không cần ProtocolLib khi bỏ bypass|AnvilEnhanced/config.yml và Ranks/default.yml|Đã nạp rank, J / B chờ|

Spark tích hợp Paper. Không cần ViaVersion hoặc ViaBackwards cho cặp giao thức hiện tại. Không dùng OptiFine. Bản DynLight còn sớm, cần thử di chuyển, chết, thoát, đổi dimension và kiểm tra block sau khi tải lại chunk.

## Công thức và giới hạn

- Waystone có ba hàng OEO / EBE / OCO. O là obsidian, E là mắt Ender, B là nến xanh nhạt, C là la bàn.
- Balo dùng rương giữa tám da, 27 ô. Bao quanh bằng tám thỏi vàng để có 45 ô rồi tám kim cương để có 108 ô. Chặn player head, bundle và shulker box thường. Thử cả vật phẩm nhuộm màu, Shift-click, kéo thả, touch, thoát bất ngờ, chết khi đeo và mở đồng thời. Chưa chứng minh chống mọi kiểu lồng hoặc nhân đôi.
- Chế tạo rương tự sắp bằng một rương giữa bốn thỏi sắt hình dấu cộng. Rương sắp theo mã vật phẩm khi người cuối đóng. Với rương thường, cúi và dùng gậy để sắp một lần. Tránh dùng trên bộ lọc phụ thuộc vị trí ô.
- Trong Survival, cúi và dùng một kim cương thường lên rương để thêm 27 ô. Cúi và mở tay chính trống để vào ngăn phụ của nửa rương vừa chạm. Rương đơn đạt 54 ô, rương đôi tối đa 108 ô nếu nâng cả hai nửa. Hopper chỉ dùng ngăn chính. Mỗi ngăn phụ chỉ cho một người mở. Dữ liệu nằm trong block entity. Lấy hết đồ ngăn phụ và đóng trước khi phá. Phá rương sẽ mất nâng cấp và thuộc tính tự sắp. Không gỡ hoặc hạ phiên bản SortedChest khi còn đồ trong ngăn phụ.
- [Ánh xạ đầu tùy chỉnh của Geyser](https://geysermc.org/wiki/geyser/custom-skulls/) dùng bốn skin_hash tại plugins/Geyser-Spigot/custom_mappings/backpacks.json theo Texture của BackPacksPlus. Nếu thay Texture, đồng bộ hash rồi khởi động lại. Gói Bedrock được tạo tự động.
- BetterRIP giữ khóa chủ sở hữu đến lúc xóa sau 600 giây. Không cho killer mở, không drop khi timeout, không teleport. Không cấp quyền ghi đè. Kiểm thử hai người trước và sau mốc 600 giây, lặp khi unload và restart.
- Đe tăng tối đa Efficiency VI và Unbreaking IV, giữ chi phí vanilla và giới hạn Too Expensive. Không ép resource pack.

## Giấy phép

Metadata Modrinth tại lúc chọn bản cho biết BetterTimber và BetterRIP dùng MIT, TeaWaystones MPL-2.0, Veinminer AGPL-3.0, Chunky, PacketEvents và TimeBar GPL-3.0, BackPacksPlus GPL-3.0-or-later. DynLight và AnvilEnhanced giữ mọi quyền. Geyser và Floodgate dùng MIT, tải trực tiếp từ dự án. Kiểm tra giấy phép từng bản và thư viện trước mọi ý định phân phối.

## Phạm vi giữ lại

AuthMe đã được gỡ. BetterRIP không cần chìa khóa, hiển thị hướng và khoảng cách đến mộ mới nhất trên action bar (ẩn trong 3 block, bật hoặc tắt bằng `/graves compass`), tắt tips, khóa cho chủ sở hữu và xóa sau 10 phút. Kiểm tra mã JAR cho thấy plugin lưu thời điểm tạo, đọc graves.yml sau restart và tải chunk bất đồng bộ khi hết hạn. Chưa kiểm thử với mộ chứa vật phẩm.

Nếu chỉ muốn bộ bảy plugin, có thể tắt DynLight, AnvilEnhanced và SortedChest sau khi kiểm tra tác động. Giữ TeaWaystones và BackPacksPlus cho đến khi đã xử lý điểm dịch chuyển và vật phẩm lưu trong DB. Không xóa dữ liệu.

## GlowingOres

Dùng ops/build-ores để biên dịch sau lần chạy Paper đầu tiên. Bản đã biên dịch có trong plugins/GlowingOres.jar. Mỗi 10 tick, plugin tìm tối đa 16 khối quặng hoặc ancient debris trong bán kính 6 block tính từ mắt, chỉ xét chunk đã tải và mặt giáp không khí nhìn thấy được. Java dùng BlockDisplay không lưu xuống world với độ sáng 15. Người chơi Floodgate nhận hạt END_ROD tại bề mặt, không cần resource pack. Đây là hiệu ứng hiển thị, không làm sáng môi trường, thay block hoặc thay đổi loot. Cần kiểm tra thực tế trên từng thiết bị.

## OreXRay

Mặc định tắt cho từng người. Dùng `/xray` để đổi trạng thái, `/xray on` để bật, `/xray off` để tắt, `/xray status` để xem. Khi chết, dịch chuyển, đổi chiều không gian, thoát hoặc restart thì trạng thái tự tắt. Không cần OP.

Trong bán kính 6 block quanh mắt, plugin gửi hình ảnh kính thay cho một số khối địa hình và hiện tọa độ quặng gần nhất. Khối thật, va chạm và vật phẩm rơi vẫn do server quản lý. Nên tắt trước khi đào để tránh nhầm loại khối hoặc tốc độ phá trên client. GlowingOres tiếp tục đánh dấu quặng lộ thiên độc lập. Dùng `ops/build-xray` để biên dịch sau khi đã có thư viện Paper. Không cần cấu hình riêng.

## Nâng cấp balo thủ công trên Java và Bedrock

Đặt balo ở ô giữa bàn chế tạo 3×3. Bao quanh balo Basic bằng 8 thỏi vàng để nhận Advanced (27 → 45 ô), hoặc bao quanh Advanced bằng 8 kim cương để nhận Mega (45 → 108 ô). Nhấc kết quả ra như chế tạo thông thường. Không dùng lệnh. Người chơi cần quyền chế tạo cấp đích của BackPacksPlus.

BackPacksPlus 2.1.0 quản lý công thức, ID balo, nguyên liệu, quyền và SQLite. PackPreview 1.0.0 chỉ bỏ thành phần profile trên bản sao vật phẩm gửi tới ô xem trước kết quả nâng cấp của người chơi Floodgate. Biểu tượng ở ô này có thể là đầu mặc định. Balo thật trong túi vẫn có texture. Java dùng giao diện gốc. Plugin không đăng ký lệnh, không ghi database và không sửa ma trận chế tạo.

Phụ thuộc BackPacksPlus, Floodgate và PacketEvents. Chạy `ops/build-packpreview` từ gốc repo để biên dịch vào `stage/PackPreview.jar`. Tệp sử dụng trên server là `plugins/PackPreview.jar`. Khi Geyser có bản sửa đã được kiểm chứng, có thể dừng Paper an toàn, gỡ riêng PackPreview và khởi động lại.
