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
