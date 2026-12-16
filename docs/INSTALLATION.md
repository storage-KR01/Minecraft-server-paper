# Khôi phục trên VM mới

Chỉ thực hiện trên đích trống. Dùng tài khoản mcadmin, Ubuntu, OpenJDK 25 JDK, git, git-lfs, curl, jq, unzip, python3-yaml, nftables và systemd. Kiểm tra không trùng cổng hoặc service. Đọc [Minecraft EULA](https://www.minecraft.net/en-us/eula) và chỉ ghi eula=true khi đã đồng ý.

```bash
umask 077
cd /home/mcadmin
git clone -b version26-3 https://github.com/storage-KR01/Minecraft-server-paper.git minecraft-server-paper
cd minecraft-server-paper
test -s world/level.dat && test -s ops/server.properties
ops/download
cp ops/server.properties server.properties
```

Để phục hồi đầy đủ, trước khi chạy hãy giải nén bản dự phòng riêng cùng thời điểm vào thư mục tạm quyền 700 rồi khôi phục đồng bộ world, plugins, whitelist, danh sách quyền và file cấu hình. Giữ bí mật AuthMe và khóa Floodgate. Đối chiếu hash bằng ops/download. Không ghép các DB khác thời điểm. Nếu chỉ có Git, whitelist, thông tin đăng nhập, khóa và các mộ đang hoạt động không được khôi phục. Phải cấp lại danh tính an toàn.

```bash
test -s world/level.dat && grep -qx 'eula=true' eula.txt
sudo install -m644 ops/isolate.nft /etc/mc-stage.nft
sudo install -m644 ops/mc-paper.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now mc-paper
journalctl -fu mc-paper
```

Nếu chỉ có Git, đợi Paper Done trong chế độ cách ly rồi dừng bằng sudo systemctl stop mc-paper. Chạy ops/configure cho AuthMe mới sinh và khởi động lại. Không áp dụng script mặc định này lên hệ thống đã tùy chỉnh. Kiểm tra seed, gamerule, permissions và danh sách plugin trước khi cho truy cập. Không dùng ops/verify khi đã có người trong whitelist vì kịch bản kiểm tra ban đầu yêu cầu danh sách trống.
