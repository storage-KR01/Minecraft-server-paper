# Plugin Paper 26.3

12 JAR được lưu tại đây. Hai plugin có giấy phép ARR được tải từ Modrinth khi khởi động bằng systemd hoặc chạy `ops/restore-modrinth` từ gốc dự án.

|Plugin|Bản|Nguồn|
|---|---|---|
|AnvilEnhanced|3.0.4|[Modrinth](https://modrinth.com/plugin/anvilenhanced/version/FXUeozFF)|
|DynLight|0.1.0|[Modrinth](https://modrinth.com/plugin/dynlight/version/eN8eVheB)|

[Manifest](../ops/manifest.json) cố định phiên bản và SHA-256. Cần Internet lần đầu. Script không ghi đè JAR đã có. Nếu hash khác, kiểm tra lại bản plugin trước khi khởi động. Xem [danh sách và cấu hình](../docs/PLUGINS.md).
