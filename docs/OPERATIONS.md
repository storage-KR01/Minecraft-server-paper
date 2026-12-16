# Vận hành

Dùng mcadmin và thư mục dự án. Console chỉ nhận lệnh qua FIFO nội bộ, một lệnh mỗi lần, không có dấu / ở đầu. Xem kết quả ở cửa sổ journal riêng. Không mở RCON.

```bash
cd /home/mcadmin/minecraft-server-paper
sudo systemctl start mc-paper
sudo systemctl stop mc-paper
sudo systemctl restart mc-paper
systemctl status mc-paper --no-pager
journalctl -fu mc-paper
ops/console list
ops/console plugins
ops/console spark tps
ops/console geyser version
ops/console geyser list
ops/console save-all flush
```

Dịch vụ chạy khi boot. Lỗi bất thường dẫn đến thử lại sau 12 giây, tối đa 3 lần khởi động trong 300 giây. Khi đạt giới hạn, xem journal, sửa nguyên nhân rồi chạy `sudo systemctl reset-failed mc-paper` và start. ExecStop gửi stop vào FIFO và đợi tối đa 150 giây. Đừng dùng kill -9.

## Tài khoản

Chỉ tạo sau khi xác minh chủ tài khoản. Thay tên ví dụ bằng tên đã xác nhận. Đặt mật khẩu riêng trong phiên quản trị kín, không truyền qua đối số dòng lệnh. Lưu ý log quản trị có thể ghi lệnh. Dùng kênh bảo mật để chuyển mật khẩu khởi tạo.

```bash
read -r -s -p 'Temporary password: ' pw
printf 'authme register %s %s\n' 'JavaName' "$pw" >console.pipe
unset pw
ops/console whitelist add JavaName
ops/console whitelist list
ops/console whitelist remove JavaName
ops/console fwhitelist add XboxName
ops/console fwhitelist remove XboxName
```

Với Bedrock, dùng tên Xbox trong fwhitelist, kiểm tra tên Floodgate thực tế cho AuthMe (mặc định .XboxName). Kiểm tra riêng UUID offline và Floodgate, không cấp OP để xử lý lỗi. Xóa khỏi whitelist không xóa dữ liệu AuthMe. Chưa thử đăng nhập thành công từ thiết bị. Trong game dùng /login qua kết nối được bảo vệ.

## Chunky

Chưa chạy tạo trước. Bắt đầu với bán kính 512 block, khoảng 3200 chunk hình tròn, khi không có người chơi. Đo dung lượng, TPS và MSPT trước khi nâng lên 1024. Các lệnh dưới đây là thao tác độc lập.

```bash
ops/console chunky world world
ops/console chunky shape circle
ops/console chunky center 0 0
ops/console chunky radius 512
ops/console chunky start
ops/console chunky progress
ops/console chunky pause
ops/console chunky continue
```

## Sao lưu

`ops/backup` tạo gián đoạn có chủ đích. Script dừng server, tạo và đọc kiểm tra archive riêng trong ~/mc-backups rồi khởi động lại. Thư mục này chứa dữ liệu nhạy cảm. Bản initial.tgz ban đầu chỉ gồm world và plugins. Archive chỉ nằm cùng ổ đĩa VM, chưa có bản ngoài máy. Cần mã hóa và chuyển bản sao sang nơi độc lập có kiểm soát truy cập khi được phép.

Khôi phục theo [INSTALLATION.md](INSTALLATION.md). Bản native dùng trực tiếp thư mục gốc. ops/backup sao lưu cả dữ liệu riêng, không đưa archive lên GitHub. Trước khi commit world, dừng server và kiểm tra dữ liệu cá nhân. Không dùng git add -A. Dùng Git LFS theo đường dẫn riêng cho file trên 100 MiB khi có quyền phân phối.
