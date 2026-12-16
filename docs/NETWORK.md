# Mạng

Đang giữ cách ly theo yêu cầu. nftables dùng bảng inet mc_stage từ /etc/mc-stage.nft, áp dụng lại trước mỗi lần start. Chỉ loopback và phản hồi STUN thuộc kết nối đã thiết lập được qua các cổng game. VPC mở cổng vẫn không vượt lớp chặn này.

|Dịch vụ|Ingress|Kiểm tra nội bộ|
|---|---|---|
|Java|TCP 25565|Status Paper 26.3, protocol 777|
|Geyser NetherNet|TCP 19132|Built-in signaling, HTTP gốc trả 404|
|Geyser NetherNet|UDP 19132|Listener và hai máy chủ STUN xác nhận mapping|

Geyser 2.12.2 b1338 dùng transport nethernet, signaling builtin, webrtc-port 0 nên cả hai giao thức cùng dùng 19132. HTTP 404 chỉ chứng minh listener phản hồi. STUN không xác nhận kết nối Bedrock đầu cuối.

```bash
ss -lntup | grep -E '19132|25565'
sudo nft list table inet mc_stage
gcloud compute firewall-rules list --filter='direction=INGRESS'
```

## Google Cloud

Không có quyền compute.firewalls.list. Người vận hành báo đã mở 19132, chưa xác minh protocol, source hoặc target. Không thay đổi VPC. Chỉ sau khi duyệt cho thử riêng, kiểm tra trong VPC network → Firewall, chọn đúng VPC của VM minecraft. Ưu tiên rule hiện có nếu đúng phạm vi. Nếu thiếu, tạo ingress allow nhắm network tag riêng chỉ gắn VM này, ví dụ mc-paper-private. Không dùng tag chung của HTTP hoặc load balancer. Giới hạn nguồn IPv4 công khai của người thử /32 hoặc subnet VPN tin cậy. Chọn tcp:25565 cho PC và tcp:19132,udp:19132 cho điện thoại. Không mở cổng quản trị. Cần thay đổi tương ứng có kiểm soát trên VM mới kết nối được. Xác minh từ mạng ngoài và kiểm tra quyền trước khi cân nhắc mở rộng.

## Terracotta – InitialConnection-149 ngày 16/12/2026

Điện thoại Android 16, Bedrock 1.26.66, mạng di động. Từ 10:01:49 đến 10:03:49 UTC, journal của mc-paper và log Paper không có sự kiện kết nối tương ứng. Trước khi thay đổi, nftables drop TCP 19132, TCP 25565 và UDP 19132 ngoài loopback, trừ phản hồi STUN. Rule đó đủ ngăn thiết lập signaling và ICE từ điện thoại. Không có capture hoặc bộ đếm lịch sử để xác nhận gói đã tới VM. Không có bằng chứng lỗi AuthMe, Floodgate hay whitelist ở lần này. Phiên bản 26.66 nằm trong khoảng Geyser công bố. [BDS-23130](https://bugs.mojang.com/browse/BDS-23130) ghi nhận triệu chứng tương tự trên phiên bản khác.

Bảng mc_stage hiện có hai tập IP tạm thời rỗng và bộ đếm riêng từng giao thức. Khi có phê duyệt thử riêng và địa chỉ nguồn thực, quản trị viên có thể thêm một IPv4 vào phones (TCP/UDP 19132) hoặc pcs (TCP 25565) với timeout 1h. Ví dụ dùng IP tài liệu, thay trước khi thực hiện.

```bash
sudo nft 'add element inet mc_stage phones { 192.0.2.10 timeout 1h }'
sudo nft 'add element inet mc_stage pcs { 192.0.2.11 timeout 1h }'
sudo nft list table inet mc_stage
journalctl -fu mc-paper
```

Kiểm tra lại IPv4 khi đổi mạng di động. Đối chiếu bộ đếm trước và sau với thời điểm UTC, log signaling, ICE, Floodgate và AuthMe. Không mở toàn bộ Internet để chẩn đoán.
