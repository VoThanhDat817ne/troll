# Ví Trêu Chọc (Android)

App Kotlin tạo notification prank ngay trên điện thoại. App chỉ có các ví hư cấu; notification luôn ghi **MÔ PHỎNG / xu ảo / không phải giao dịch thật**. Mã tài khoản phải bắt đầu bằng `DEMO-`.

## Tạo APK bằng GitHub Actions

1. Tạo một repository GitHub mới.
2. Giải nén project này rồi đưa toàn bộ nội dung vào repository (thư mục `.github` cần nằm ở thư mục gốc).
3. Push lên nhánh `main` hoặc `master`, hoặc mở tab **Actions** và chạy workflow **Build Android APK**.
4. Mở lần chạy thành công, tải artifact **ViTreChoc-debug-apk**. Bên trong có `app-debug.apk` để cài lên máy Android.

Workflow không cần GitHub secret. Android 13 trở lên sẽ hỏi quyền notification khi bấm nút tạo thông báo.

## Nội dung project

- `app/`: app Android viết bằng Kotlin.
- `.github/workflows/build-apk.yml`: workflow biên dịch APK debug và tải APK lên như artifact.

Project không kết nối ngân hàng, ví điện tử hay dịch vụ thanh toán nào.
