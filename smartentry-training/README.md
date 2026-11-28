# Nhập nhanh thông minh (bộ phân loại văn bản nhỏ)

Đọc câu chi tiêu tiếng Việt như `hôm nay ăn phở 50k` và điền sẵn giao dịch.

Đây **không phải AI tổng quát**: chỉ là một bộ phân loại văn bản nhỏ, học máy trên dữ liệu có sẵn, chạy trên điện thoại và chỉ biết đoán danh mục cho câu chi tiêu. Số tiền và ngày giờ đọc bằng luật.

| Phần | Làm bằng | Lý do |
|---|---|---|
| Đoán danh mục (Ăn uống, Di chuyển, Lương...) | Mô hình học máy (hồi quy softmax trên đặc trưng băm, train bằng `train.py`) | Từ vựng đa dạng, cần học từ ví dụ |
| Học thêm từ lựa chọn của người dùng | Bộ nhớ theo ví dụ (`CategoryClassifier.remember`) | Không làm lệch dự đoán các câu khác |
| Số tiền (50k, 1tr2, 50.000, 2 củ...) | Luật (`AmountParser.kt`) | Số tiền phải chính xác tuyệt đối |
| Ngày giờ (hôm qua, 15/11, 7h30 tối...) | Luật (`DateTimeParser.kt`) | Như trên |

Model chạy ngay trên điện thoại, không cần mạng, không cần thư viện ngoài (đọc `assets/smartentry/category_model.txt`).

## Dữ liệu train
`python train.py` sinh ra **khoảng 5.000 câu khác nhau** (khác theo nội dung từ, đã bỏ dấu và gộp số tiền thành `<num>`, nên đổi mỗi số tiền không tính là câu mới), chia đều 11 danh mục, cộng thêm các câu viết tay trong `data/extra_train.csv`.

- Nguồn từ vựng: `data/lexicon.py`, `lexicon_extra.py`, `lexicon_extra2.py` (gần 1.800 cụm từ: món ăn, thương hiệu, tiếng lóng, cách nói Nam/Bắc...).
- Bộ sinh câu: `data/generate.py`. Mỗi câu ghép từ thời gian, động từ dẫn, cụm từ, người đi cùng, địa điểm, số tiền (hơn 25 cách viết: `50k`, `50.000đ`, `1tr2`, `2 củ`, `1 triệu rưỡi`...), đuôi câu, rồi thêm viết tắt (`cf`, `ck`, `ko`...), lỗi gõ, chữ hoa, emoji. Có 14 khuôn câu chi và 10 khuôn câu thu.
- Xem thử dữ liệu thật sự dùng để train: `data/generated_train.csv` (được ghi lại mỗi lần chạy `train.py`).
- Các câu trong `natural_test.csv` và `natural_test2.csv` bị loại khỏi dữ liệu train (không train trên bài thi).

## Train lại
```
pip install numpy scipy
python train.py
python eval_model.py -v     # xem câu nào còn sai
```
- Thêm từ vựng: sửa các file `data/lexicon*.py`.
- Thêm câu thật: ghi vào `data/extra_train.csv` (cột `text,label`, label là `cat_1`..`cat_11`).
- `train.py` in độ chính xác rồi tự ghi lại file model vào `app/src/main/assets/smartentry/`.

## Học thêm trên máy
Khi người dùng đổi danh mục app đoán, app nhớ câu đó (`category_memory.tsv` trong bộ nhớ riêng của app). Câu mới đủ giống câu đã nhớ
(độ giống cosine trên đặc trưng ≥ 0,6) thì nghiêng về lựa chọn của người dùng. Mô hình gốc không bị sửa, nên:
- Học một câu không làm hỏng câu khác (đo trên 10 lần sửa riêng biệt: 0 câu khác bị hỏng; cách sửa trọng số trực tiếp từng thử làm hỏng trung bình 0,7 câu mỗi lần).
- Phát hành model mới không làm mất những gì người dùng đã dạy.
- Danh mục người dùng tự tạo cũng học được ngay.
- Cách có dữ liệu thật: lấy file `category_memory.tsv` từ máy (mỗi dòng `danh_mục<TAB>câu`), chuyển thành `text,label` và thêm vào `extra_train.csv`.

## Kiểm thử
`bash tests/run.sh` biên dịch riêng phần nhập nhanh bằng Kotlin trên JVM và kiểm tra: kết quả trùng bản Python, parser số tiền/ngày giờ, học thêm, lưu/nạp lại bộ nhớ.

## Độ chính xác (đo thật, lần train hiện tại)
Xem số liệu ngay khi chạy `python train.py`. Ý nghĩa của từng con số:
- **Cụm từ chưa thấy lúc train** (giữ riêng 20% cụm từ): thước đo khó nhất, ước lượng khả năng gặp từ mới.
- **natural_test2** (74 câu viết độc lập): thước đo chính. natural_test (74 câu) dễ hơn và đã dùng để chỉnh trong lúc phát triển.
- Bộ test viết tay nhỏ (74 câu), nên sai số khoảng ±3-4%. Dữ liệu train là dữ liệu sinh tự động, chưa phải câu người dùng thật, nên chất lượng ngoài đời có thể thấp hơn.
- Vì vậy app luôn cho xem trước và chọn lại danh mục trước khi lưu.
- Việc cải thiện hiệu quả nhất tiếp theo: thu câu thật từ người dùng qua `category_memory.tsv`.
