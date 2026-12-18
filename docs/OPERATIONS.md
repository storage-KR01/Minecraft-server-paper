# Vận hành

minecraft.service là tên khác của mc-paper.service. Cả hai cùng quản lý một tiến trình Paper.
Dùng mcadmin và thư mục dự án. Console chỉ nhận lệnh qua FIFO nội bộ, một lệnh mỗi lần, không có dấu / ở đầu. Xem kết quả ở cửa sổ journal riêng. Không mở RCON.

```bash
cd /home/mcadmin/minecraft-server-paper
sudo systemctl start minecraft
sudo systemctl stop minecraft
sudo systemctl restart minecraft
systemctl status minecraft --no-pager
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

Chỉ thêm đúng Xbox Gamertag đã xác nhận. Không dùng /register hay /login.

```bash
ops/console whitelist list
ops/console fwhitelist add XboxName
ops/console fwhitelist remove XboxName
```

Kiểm tra UUID Floodgate với whitelist list. Không cấp OP hoặc thêm tên Java trùng tên Xbox.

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

### Tạo trước Overworld theo 8 đợt

ops/chunky-batches.py điều khiển Chunky cho vùng square tâm 0,0, tăng bán kính từ 500 đến 5500 block, mỗi lần 500. Mỗi đợt chờ Chunky hoàn tất, save-all flush, đọc trạng thái chunk từ region rồi chỉ stage các tệp địa hình và POI. Không đưa playerdata, danh sách người chơi hay khóa lên Git. Kiểm tra SHA nhánh version26-3 trên GitHub trước khi bắt đầu đợt kế tiếp.

Xem tiến độ qua `journalctl -fu mc-chunky-batches`, `ops/console chunky progress` và `git log -10 --oneline`. Dùng `ops/console chunky pause` để yêu cầu dừng tạo trước. Nếu cần dừng cả quy trình, dừng mc-chunky-batches trước rồi pause Chunky. Không dừng mc-paper để tạm dừng Chunky.

Chỉ chạy lại khi không còn tiến trình cũ và đã xác nhận nhánh đồng bộ. Từ thư mục dự án, truyền bán kính đầu tiên chưa push cho script. Thêm --adopt nếu tác vụ tương ứng đã bắt đầu trong logs/latest.log. Dịch vụ tạm chạy độc lập với SSH và không tự chạy lại sau reboot. Không chỉnh index hoặc push song song.

### Tự lưu gameplay lên GitHub mỗi 30 phút

Timer `mc-github-backup.timer` chạy lúc phút 00 và 30 UTC, có Persistent để chạy bù một lần khi timer hoạt động lại. Service chạy dưới mcadmin, dùng GitHub CLI của tài khoản này. Sau khi chuyển VM, cần xác thực gh, thiết lập Git, chạy ops/install-filters và cài lại unit từ gốc repo.

```bash
sudo install -m 0644 ops/mc-github-backup.{service,timer} /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now mc-github-backup.timer
systemctl list-timers mc-github-backup.timer
```

Để chạy ngay, dùng `sudo systemctl start mc-github-backup.service`. Xem kết quả bằng `journalctl -u mc-github-backup.service -n 40 --no-pager`. Để tắt lịch, chạy `sudo systemctl disable --now mc-github-backup.timer`. Đợi service hiện hành kết thúc trước khi khôi phục hoặc bảo trì Git.

Repo Public. Phạm vi tự lưu gồm địa hình, thực thể, POI và dữ liệu world vanilla, dữ liệu người chơi, whitelist, ops, danh sách cấm tên, usercache, server.properties đã lọc, mộ, balo, Waystones, DynLight và tác vụ Chunky. Thay đổi mã nguồn, JAR, cấu hình plugin và tệp ngoài danh sách cần được rà soát riêng. Không đưa khóa Floodgate hay thông tin đăng nhập vào các tệp gameplay.

Khi Paper hoạt động, service yêu cầu save-all flush rồi kiểm tra các tệp ổn định lúc đọc. Vẫn có thể có chênh lệch thời điểm giữa plugin và world. Giữ thêm bản sao riêng bằng ops/backup. Nếu đang chạy Chunky theo đợt hoặc Paper tắt, lượt đó được bỏ qua. Nếu GitHub lỗi, lần sau thử đẩy lại commit tự động còn thiếu. Nếu có thay đổi đã stage thủ công, nhánh phân kỳ, tệp quá 100 MiB hoặc dung lượng trống dưới 6 GiB, xem nhật ký và xử lý trước khi chạy lại. Không force push. Lần sao lưu lớn có thể chia thành nhiều commit. Khi khôi phục, chọn commit cuối có đủ số phần và đã xác nhận trên GitHub. Theo dõi dung lượng bằng df -h . và git count-objects -vH.
