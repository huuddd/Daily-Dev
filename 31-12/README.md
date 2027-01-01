# Buổi 6 — Bài tập Greedy (Tham lam)

> **Tháng 2 — Basic Technique**
> Giảng viên: Đinh Nguyên Khôi
> Tổng cộng: **10 bài tập** (3 bài sửa trong lý thuyết + 6 bài tập về nhà + 1 bài bổ sung)

---

## Tổng quan bài tập

| # | Bài | Nguồn | Kỹ thuật | Trick chính | ĐPT | Rating ước lượng |
|:-:|:---:|:-----:|:--------:|:-----------:|:---:|:-------:|
| 1 | [Ferris Wheel](01-FerrisWheel/FerrisWheel.md) | CSES | Greedy + Two Pointers | Mập + ốm | O(N log N) | ~1200 |
| 2 | [Friend and Restaurant](02-FriendAndRestaurant/FriendAndRestaurant.md) | Codeforces | Greedy + Two Pointers | d[i] = y[i] - x[i], giàu bao nghèo | O(N log N) | ~1200 |
| 3 | [BWPoints](03-BWPoints/BWPoints.md) | VOI 2011 B4 | Greedy + Sort | Kề nhau khác màu → nối | O(N log N) | ~1400 |
| 4 | [Pokémon Army](04-PokemonArmy/PokemonArmy.md) | Codeforces C2 | Greedy + Local Extrema | Đỉnh cộng, đáy trừ + swap O(1) | O(N + Q) | ~1800 |
| 5 | [Candy Distribution](05-CandyDistribution/CandyDistribution.md) | VNOI Cup 2026 | Greedy + Set | Cân bằng happiness, ưu tiên min | O((N+M) log N) | ~1600 |
| 6 | [Câu chuyện thú vị](06-CauChuyenThuVi/CauChuyenThuVi.md) | TopAlgo | Greedy + Sort chênh lệch | Cố định ký tự, lấy chênh lệch lớn trước | O(5N log N) | ~1400 |
| 7 | [Chia kẹo](07-ChiaKeo/ChiaKeo.md) | TopAlgo | Greedy + Sort giá trị | Lấy ngon nhất, ràng buộc cnt[màu] ≤ K | O(N log N) | ~1500 |
| 8 | [Dãy con xen kẽ](08-DayConXenKe/DayConXenKe.md) | TopAlgo | Greedy online | Cùng dấu → thay nếu tốt hơn | O(N) | ~1400 |
| 9 | [Bước nhảy xa nhất](09-BuocNhayXaNhat/BuocNhayXaNhat.md) | TopAlgo | Greedy + Two Pointers | Nhảy xa nhất có thể mỗi bước | O(N) | ~1300 |
| 10 | [Chia Nhóm Đồng Đều](10-ChiaNhomDongDeu/ChiaNhomDongDeu.md) | TopAlgo | Greedy + Sort Partition | Sort → kéo dài nhóm tối đa | O(N log N) | ~1200 |

---

## Phân loại theo kỹ thuật

### 🔗 Greedy + Two Pointers (Ghép cặp hai đầu)
| Bài | Mô tả | Template |
|:---:|:-----:|:--------:|
| Ferris Wheel | Mập + ốm → ghép/ở riêng | Sort + l++/r-- |
| Friend and Restaurant | Giàu bao nghèo → ghép/đuổi | Sort d[i] + l++/r-- |
| Bước nhảy xa nhất | Nhảy xa nhất có thể | Two Pointers tuyến tính |

### 📊 Greedy + Sort (Chọn theo thứ tự ưu tiên)
| Bài | Mô tả | Template |
|:---:|:-----:|:--------:|
| BWPoints | Sort tọa độ, quét kề nhau khác màu | Sort + scan |
| Câu chuyện thú vị | Cố định ch, sort chênh lệch giảm dần | Enum + sort + greedy pick |
| Chia kẹo | Sort ngon nhất, ràng buộc cnt ≤ K | Sort value + constraint check |
| Chia Nhóm Đồng Đều | Sort → chia đoạn liên tiếp, range ≤ K | Sort + linear partition |

### 🧠 Greedy + Observation (Nhận xét đặc biệt)
| Bài | Mô tả | Template |
|:---:|:-----:|:--------:|
| Pokémon Army | Cực trị cục bộ: đỉnh cộng, đáy trừ | Local extrema + O(1) swap |
| Dãy con xen kẽ | Chia khối cùng dấu, chọn tốt nhất | Online maintain + replace |
| Candy Distribution | Cân bằng tải, ưu tiên min happiness | Set/PQ + balance |

---

## Mẫu Greedy thường gặp

### Template 1: Ghép cặp hai đầu

```
sort(a)
l = 0, r = n - 1
ans = 0

while l < r:            // hoặc l <= r tùy bài
    if can_pair(a[l], a[r]):
        ans++
        l++
        r--
    else:
        l++             // hoặc r-- tùy bài — loại phần tử "khó"
```

**Áp dụng:** Ferris Wheel, Friend and Restaurant

### Template 2: Sort rồi chọn tham lam

```
sort(a, giảm dần theo tiêu chí)
ans = 0

for item in a:
    if thỏa_ràng_buộc(item):
        chọn item
        cập nhật trạng thái
```

**Áp dụng:** Câu chuyện thú vị, Chia kẹo

### Template 4: Sort + Partition (Chia đoạn liên tiếp)

```
sort(a)
ans = 0
minValue = a[0]

for i = 0 to n-1:
    if a[i] - minValue > K:
        ans++
        minValue = a[i]

return ans + 1
```

**Áp dụng:** Chia Nhóm Đồng Đều

### Template 3: Nhảy xa nhất

```
while chưa đến đích:
    tìm vị trí xa nhất có thể nhảy đến
    nhảy đến đó
    if không nhảy được: return -1
```

**Áp dụng:** Bước nhảy xa nhất

---

## Lưu ý quan trọng

> ⚠️ **Tham lam không phải lúc nào cũng đúng!** Phải chứng minh (hoặc ít nhất thuyết phục bản thân) rằng lựa chọn cục bộ tối ưu → toàn cục tối ưu. Khi tham lam sai → dùng DP, quay lui, hoặc kỹ thuật khác.

> 👨‍🏫 **Giảng viên:** "Giống như trong cuộc sống — nhiều khi phải hi sinh cái lợi trước mắt để lấy được kết quả tốt nhất."

---

## Cấu trúc thư mục

```
solution/
├── README.md                    ← file này
├── 01-FerrisWheel/
│   ├── FerrisWheel.md          ← lời giải chi tiết
│   └── index.html              ← mô phỏng tương tác
├── 02-FriendAndRestaurant/
│   ├── FriendAndRestaurant.md
│   └── index.html
├── 03-BWPoints/
│   ├── BWPoints.md
│   └── index.html
├── 04-PokemonArmy/
│   ├── PokemonArmy.md
│   └── index.html
├── 05-CandyDistribution/
│   ├── CandyDistribution.md
│   └── index.html
├── 06-CauChuyenThuVi/
│   ├── CauChuyenThuVi.md
│   └── index.html
├── 07-ChiaKeo/
│   ├── ChiaKeo.md
│   └── index.html
├── 08-DayConXenKe/
│   ├── DayConXenKe.md
│   └── index.html
├── 09-BuocNhayXaNhat/
│   ├── BuocNhayXaNhat.md
│   └── index.html
└── 10-ChiaNhomDongDeu/
    ├── ChiaNhomDongDeu.md
    └── index.html
```
