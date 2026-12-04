# BUGS.md - Báo cáo Kiểm kê & Đối chiếu Reference (Bước 1)

**Trạng thái kiểm tra môi trường:**
- **Android (`ice_cream_android`):** Build thành công (`./gradlew.bat test assembleDebug`), unit test pass. Máy hiện tại chạy Windows và chưa có `adb`/Emulator kết nối nên đối chiếu giao diện được thực hiện bằng kiểm tra mã nguồn trực tiếp với 9 ảnh trong `reference/`.
- **iOS (`ice_cream_ios`):** Môi trường hiện tại là Windows nên chưa thể chạy `xcodebuild`/iOS Simulator; toàn bộ logic Swift/SwiftUI/SceneKit được kiểm kê trực tiếp trên mã nguồn.

---

## Phần A: Sai lệch Giao diện & Đồ họa so với 9 ảnh Reference

| ID | Mức độ | Màn hình / Thành phần | Sai lệch so với ảnh Reference | Nền tảng |
|---|---|---|---|---|
| **UI-01** | High | Top HUD (Gameplay) | Vị trí nút **Restart** và **Settings** bị đảo ngược (Reference: Restart tròn trắng ở **trái trên**, Settings bánh răng trắng không nền ở **phải trên**; Hiện tại: Settings trái trên, Restart phải trên). | Android, iOS |
| **UI-02** | High | Top HUD (Gameplay) | Thiếu **thanh tiến độ xanh lá** (nền trắng bo tròn, lấp đầy xanh lá theo độ đầy kem) nằm ngay dưới 3 ngôi sao. Hiện tại đang hiển thị viên thuốc `LEVEL N` ở vị trí đó. | Android, iOS |
| **UI-03** | High | Top HUD (Gameplay) | Nhãn **Level N** chưa đặt bên trái dưới nút Restart (chữ trắng viền/bóng nhẹ, không khung trắng) và **tiền** chưa hiển thị dạng `$0`, `$200`, `$391`, `$978` bên phải dưới nút Settings (hiện tại đang dùng Coin Pill vàng góc trái). | Android, iOS |
| **UI-04** | High | Avatar Khách hàng (Gameplay) | Thiếu **Avatar khách hàng tròn viền trắng nền xanh lá mạ** kèm nhãn `"Customer"` nằm bên trái dưới `"Level N"`. | Android, iOS |
| **UI-05** | Medium | Thẻ Match Preview | Thẻ `Match` hiện tại vẽ 2D oval đơn giản; chưa có kiểu thẻ bo tròn hồng nhạt trong suốt với hình cây kem 3D/chi tiết sắc nét và nhãn `"Match"` bên dưới như ảnh 1, 4, 7, 8. | Android, iOS |
| **UI-06** | High | Nút vị ở đáy | Level 1–2 đang chỉ hiện 1 hoặc ít nút nếu JSON thiếu, và nút vị thiếu **đế trắng 3D dày** bên dưới vòng tròn màu (ảnh 1, 4, 7, 8 luôn có 3 nút vị tròn có đế trắng nổi khối + tên vị như `StrawBerry`, `BlackBerry`). | Android, iOS |
| **UI-07** | High | Màn Kết quả (`ResultsOverlayView`) | Bố cục lệch hoàn toàn so với ảnh 2 & 5: thiếu **dải tiêu đề xanh dương** chứa 3 sao vàng ở trên thẻ trắng; thiếu chữ `"Match xx%"` màu xanh dương + thanh tiến độ xanh dương; 2 khung so sánh đang dùng viền hồng thay vì **2 khung vuông viền xanh dương** có đường chân trời; thiếu nút vàng **`TRIPLE [▶] +$600`**, nút xanh lá **`+$200`**, và nút tròn xanh dương **`NO ADS`** bên dưới. | Android, iOS |
| **UI-08** | High | Máy rót 3D (`Dispenser`) | Hiện tại là thanh ngang kim loại bạc với 3 ống cố định (Trắng/Hồng/Nâu). Reference: **thanh T bằng gỗ màu nâu vàng đầu bo tròn**, 3 ống đứng đổi màu theo bộ vị của level (ví dụ Lv 6 là Vàng/Tím/Xanh mint), và ống vị đang rót uốn cúi xuống. | Android, iOS |
| **UI-09** | High | Dòng kem (`Pouring Stream`) | Hiện tại là hình trụ thẳng đứng nối từ vòi xuống đỉnh kem. Reference: **ống uốn chữ S theo đường cong Bezier bậc 3**, lắc nhẹ khi rót và co lại rồi đứt khi nhả nút. | Android, iOS |
| **UI-10** | High | Ốc quế & Lớp phủ Sô-cô-la | Chưa có 2 biến thể màu ốc quế (vàng nhạt cho Level 1–2, cam đậm từ Level 3 trở đi) và chưa có **lớp phủ sô-cô-la nâu đậm mép lượn sóng có giọt chảy** ở miệng ốc quế (ảnh 7, 8, 9). | Android, iOS |
| **UI-11** | Medium | Phản ứng Khách hàng & Hạt | Thiếu **hạt khói trắng (puff clouds)** bay lên cùng 16 tờ tiền xanh khi đạt 3 sao (ảnh 6), tờ tiền chưa có chi tiết viền/họa tiết đậm nét, và nhân vật chưa có hoạt ảnh thở, chớp mắt. | Android, iOS |

---

## Phần B: Lỗi Hành vi, Dữ liệu, Đồ họa 3D & Hiệu năng

| ID | Mức độ | Mô tả lỗi & Nguyên nhân gốc | Cách tái hiện | Nền tảng |
|---|---|---|---|---|
| **BUG-01** | **Critical** | **Mất cây kem đã rót khi app vào nền (background) rồi quay lại (GL Context Lost):** Trong `IceCreamSceneView.kt`, `IceCreamRenderer.onSurfaceCreated()` tạo mới `swirlVertexBuffer` rỗng nhưng không reset `lastExtrudedT = 0f` hoặc re-upload `meshExtruder.vertexBufferData`. Khi hệ thống thu hồi EGL context ở background và quay lại, `pourProgress == lastExtrudedT` nên kem không được vẽ lại (ốc quế trống trơn). | Rót 50% cây kem → bấm Home đưa app vào nền (hoặc thiếu RAM) → quay lại app. | Android (**ĐÃ SỬA ĐỢT 1** - re-upload CPU buffer vào VBO trong `onSurfaceCreated`) |
| **BUG-02** | **High** | **Dữ liệu `shared/levels.json` lệch với Reference Level 1, 2, 3, 6:** Mini-game thái/xay chỉ bật từ Level 6 trở đi (Level 1–5 đi thẳng vào rót kem). Level 1: 3 nút vị, 1 tầng Vanilla, có bàn tay chỉ dẫn. Level 2: 2 tầng Vanilla + Strawberry. Level 3: chocolate dip trên ốc quế cam. Level 6: bộ Mango/BlackBerry/Mint, 3 tầng. Từ Level 21+ sinh tự động. | Mở Level 1, Level 2, Level 3, Level 6 và đối chiếu ảnh reference 1, 4, 7, 8. | Android, iOS (Chờ Đợt 2) |
| **BUG-03** | **High** | **Công thức tiền thưởng sai lệch so với Reference:** `GameViewModel` đang thưởng cứng `100 / 60 / 30` theo số sao. Theo reference ảnh 2 & 5 (`Match 100% -> +$200`, `Match 96% -> +$191`), thưởng phải là `Y = round(Match% * 2)` và `TRIPLE = 3 * Y`. | Hoàn thành Level 1 đạt 100% hoặc Level 2 đạt 96% → xem số tiền ở màn Kết quả. | Android, iOS (Chờ Đợt 2) |
| **BUG-04** | **High** | **Đỉnh kem bị hở / vòng xoắn thưa, thiếu mượt:** `MeshExtruder` cũ có `totalTurns = 4.2f`, `cy = t * 1.55f`, bước cao mỗi vòng ~`0.37` (> `2.4x` bán kính ống), làm các vòng kem tách rời và chóp không khép kín. Đã sửa thành `20` cạnh, `6.5` vòng, `260` rings, bước cao/bán kính ~`1.46x` (trong chuẩn `1.2–1.5x`), tổng ~9.960 tam giác. | Rót đầy 100% cây kem ở bất kỳ level nào và quan sát thân + chóp kem. | Android (**ĐÃ SỬA ĐỢT 1**), iOS (CHƯA PORT) |
| **BUG-10** | **High** | **Cấp phát & Re-upload toàn bộ mesh kem mỗi frame khi rót:** Android cũ copy qua client-side `swirlVertexBuffer` mỗi frame; đã chuyển sang OpenGL VBO/IBO cấp phát trước và chỉ ghi vòng đỉnh mới bằng `glBufferSubData`. | Giữ nút rót liên tục từ 0% đến 100% và theo dõi CPU/Memory Profiler. | Android (**ĐÃ SỬA ĐỢT 1**), iOS (CHƯA PORT) |
| **BUG-05** | **Medium** | **Thiếu khử răng cưa 4x MSAA trên Android:** `IceCreamGLSurfaceView`, `HomeCustomerGLSurfaceView`, `SlicingMinigameSceneView` dùng `setEGLConfigChooser(8, 8, 8, 8, 16, 0)` không bật `EGL_SAMPLES = 4`, làm cạnh ốc quế, viền kem và nhân vật có răng cưa trên màn hình mật độ điểm ảnh trung bình. | Chạy app trên thiết bị Android và nhìn cạnh chéo của ốc quế / máy rót. | Android |
| **BUG-06** | **Medium** | **Họa tiết lưới kim cương trên ốc quế bị răng cưa ở xa:** Shader `waffleFShader` dùng `smoothstep(0.04, 0.12, ...)` cố định, không dùng đạo hàm màn hình `fwidth()` nên xuất hiện moiré/răng cưa khi ốc quế thu nhỏ hoặc ở khung hình xa. | Quan sát thân ốc quế trong lúc xoay hoặc trên máy độ phân giải thấp. | Android |
| **BUG-07** | **Medium** | **Không có bộ sinh số ngẫu nhiên đồng nhất giữa Android và iOS (`mulberry32`):** Ngoại hình khách và màu sắc chưa đồng bộ deterministic theo `levelId` giữa Kotlin và Swift, đồng thời chưa đảm bảo không lặp lại ngoại hình của 3 khách gần nhất. | Chơi cùng một level trên Android và iOS hoặc chơi liên tiếp 4 level. | Android, iOS |
| **BUG-08** | **Medium** | **Chuyển động hạ ốc quế, thanh tiến độ và đếm tiền chưa dùng spring/exponential smoothing + fixed timestep:** Độ hạ ốc quế đang gắn tuyến tính trực tiếp theo `pourProgress`, khi nhả hoặc chạm mốc dễ khựng; chưa có cơ chế tự giảm chất lượng nếu frame > 20ms trong 2 giây. | Rót nhanh hoặc chạy trên thiết bị yếu gây tụt FPS. | Android, iOS |
| **BUG-09** | **Low** | **Cảnh báo deprecated `LocalLifecycleOwner` & `TRIM_MEMORY_RUNNING_LOW`:** Đã chuyển sang `androidx.lifecycle.compose.LocalLifecycleOwner` và `TRIM_MEMORY_BACKGROUND`. | Chạy `./gradlew.bat compileDebugKotlin`. | Android (**ĐÃ SỬA ĐỢT 1**) |

---

## Phần C: Kiểm kê Smooth Normals & Indexed Mesh (Bổ sung theo yêu cầu)

| Mesh / Đối tượng | Indexed Mesh? | Normals / Shading | Ghi chú |
|---|---|---|---|
| **Kem xoắn (`MeshExtruder`)** | Có (VBO + IBO `GL_TRIANGLES`) | Smooth normals (tính theo hướng xuyên tâm) | 20 cạnh, ~9.960 tam giác tối đa |
| **Ốc quế (`ConeGenerator.generateWaffleCone`)** | Có | Smooth normals theo góc vòng | Chưa có bo tròn miệng (Đợt 4) |
| **Vành ốc quế (`ConeGenerator.generateCylinder`)** | Có | Smooth normals (thân), Flat (2 nắp trên/dưới) | Dùng cho thân trụ & ống máy rót |
| **Vòi sao (`SoftServeGenerator.generateStarNozzle`)** | Có | Smooth normals | Có rãnh khía sao 8 cánh |
| **Dòng kem (`SoftServeGenerator.generateStreamMesh`)** | Có | Smooth normals | Đang là trụ thẳng, sẽ đổi sang Bezier S-curve ở Đợt 4 |
| **Khách hàng (`CustomerGenerator.createEllipsoidMesh`, `createCapsuleMesh`)** | Có | Smooth normals | Đã thay khối hộp vuông bằng cầu/capsule |
| **Khung/Hộp/Tường/Quầy (`CustomerGenerator.createBoxMesh`, `ShopEnvironmentGenerator.createPlaneMesh`)** | Có | **Flat shading** (6 mặt tách đỉnh) | Phù hợp cho tường/bàn phẳng; máy rót gỗ chữ T sẽ chuyển sang capsule bo tròn ở Đợt 4 |
| **Quả Cherry & Cuống (`DecorationGenerator`)** | Có | Smooth normals | Cầu + ống Bezier |
| **Dao thái (`MinigameProceduralGenerator.generateKnifeBladeMesh`)** | Có | **Flat shading** (cạnh vát lưỡi dao) | Có ý đồ giữ cạnh sắc ở lưỡi dao |
