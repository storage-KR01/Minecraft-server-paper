# Kết nối Minecraft

Dịch vụ minecraft.service không tạo hoặc thay đổi firewall. Bảng nftables mc_stage và lệnh nạp trước khi chạy Paper đã được gỡ. Không thay đổi Google Cloud VPC.

|Dịch vụ|Ingress cần có ở VPC|
|---|---|
|Java|TCP 25565|
|Bedrock NetherNet signaling|TCP 19132|
|Bedrock NetherNet WebRTC|UDP 19132|

Geyser dùng transport nethernet, signaling builtin và webrtc-port 0. Cần cho phép cả hai giao thức trên 19132 cho điện thoại. Nên giới hạn nguồn tin cậy, đặc biệt với Java offline. Whitelist hiện chỉ có các tài khoản Floodgate. Không mở RCON.

Kiểm tra bằng ss -lntup, sudo nft list ruleset và journalctl -fu mc-paper. Không có quyền compute.firewalls.list nên chưa xác nhận VPC. Listener và STUN không chứng minh kết nối từ Internet.

## Sự cố Terracotta ngày 16/12/2026

Khoảng 10:02:49 UTC, log không ghi nhận kết nối tương ứng. Bảng mc_stage khi đó chặn kết nối game mới từ ngoài VM. Không có dữ liệu gói tin để xác định kết nối đã tới VM hay chưa. Kiểm tra lại từ điện thoại sau khi gỡ bảng.
