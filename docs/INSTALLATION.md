# Cài đặt trên máy mới

Dùng tài khoản mcadmin tại /home/mcadmin/minecraft-server-paper. Cần OpenJDK 25 JDK, Bash, jq, curl, unzip, Python 3 với PyYAML, nftables, Git, Git LFS và systemd. Kiểm tra cổng và dịch vụ trùng trước khi cài. Không chạy lại quy trình khởi tạo trên world đang dùng.

1. Clone nhánh version26-3. Kiểm tra [API Paper](https://fill.papermc.io/v3/projects/paper/versions/26.3/builds) và ops/paper.json. Chạy các lệnh bên dưới từ gốc dự án. Bản tải được cố định bằng SHA-256, không tự nâng cấp.
2. Đọc [EULA](https://www.minecraft.net/en-us/eula). Chỉ sau khi người vận hành đồng ý mới tạo runtime/eula.txt với một dòng `eula=true`.
3. Khởi động lần đầu trong chế độ cách ly để Paper tải thư viện và tạo file mặc định.

```bash
umask 077
mkdir -m700 runtime
ops/download
cp ops/server.properties runtime/
# Tạo eula.txt sau khi chấp thuận
sudo install -m644 ops/isolate.nft /etc/mc-stage.nft
sudo install -m644 ops/mc-paper.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now mc-paper
journalctl -u mc-paper -f
```

Sau dòng Done của Paper, thoát journal bằng Ctrl+C và chạy

```bash
ops/console gamerule minecraft:players_sleeping_percentage 80
ops/console gamerule minecraft:command_blocks_work false
ops/console save-all flush
sudo systemctl stop mc-paper
ops/build
cp runtime/stage/SortedChest.jar runtime/plugins/
ops/configure
sudo systemctl start mc-paper
```

Sau Done lần hai, chạy `ops/verify` khi whitelist và OP còn trống. Đọc log để kiểm tra gamerule và plugin. Script configure áp dụng cho file mặc định đúng phiên bản, ghi lại permissions.yml và DynLight/config.yml. Sao lưu trước khi áp dụng lại.

Không đẩy runtime lên GitHub. Dùng ops/commit sau khi xem git diff --cached. Không có mẫu LFS tự động. Kiểm tra git check-attr filter và git lfs ls-files trước khi thêm tài sản lớn. File trên 100 MiB phải có quyền phân phối và đủ quota mới được đưa qua LFS.
