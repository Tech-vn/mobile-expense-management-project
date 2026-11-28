# -*- coding: utf-8 -*-
# Từ vựng theo danh mục (id khớp assets/database/seed.sql). Thêm từ mới ở đây rồi chạy lại train.py

LEXICON = {
    "cat_1": [  # Ăn uống
        "ăn phở", "phở bò", "phở gà", "bún bò huế", "bún chả", "bún riêu", "bún đậu mắm tôm", "cơm tấm", "cơm gà",
        "cơm sườn", "cơm văn phòng", "cơm trưa", "cơm tối", "cơm chiên", "bánh mì", "bánh mì thịt", "bánh cuốn",
        "bánh xèo", "bánh tráng trộn", "hủ tiếu", "mì quảng", "mì tôm", "mì cay", "cháo lòng", "cháo sườn", "xôi gà",
        "trà sữa", "trà đào", "trà chanh", "trà đá", "cà phê", "cafe", "cà phê sữa", "nước mía", "sinh tố", "nước cam",
        "ăn sáng", "ăn trưa", "ăn tối", "ăn vặt", "bữa sáng", "bữa trưa", "đi chợ", "mua rau", "mua thịt", "mua trứng",
        "lẩu", "ăn lẩu", "đồ nướng", "bbq", "gà rán", "pizza", "hamburger", "sushi", "buffet", "kem", "chè", "ốc",
        "bò né", "bia", "nhậu", "quán nhậu", "uống nước", "highlands", "phúc long", "kfc", "lotteria", "starbucks",
        "dimsum", "bánh bao", "bánh flan", "yaourt", "trái cây", "mua đồ ăn", "gọi grabfood", "shopeefood", "đồ ăn vặt",
        "nem nướng", "gỏi cuốn", "bún thịt nướng", "cơm cháy", "súp cua", "nước ép",
    ],
    "cat_2": [  # Di chuyển
        "xăng", "đổ xăng", "tiền xăng", "đổ xăng xe máy", "grab", "đi grab", "grabbike", "gojek", "be", "xanh sm",
        "taxi", "xe ôm", "xe bus", "xe buýt", "vé xe buýt", "vé metro", "vé tàu", "vé xe khách", "vé máy bay",
        "gửi xe", "phí gửi xe", "phí cầu đường", "phí bot", "sửa xe", "vá xe", "thay nhớt", "thay lốp", "rửa xe",
        "bảo dưỡng xe", "bơm lốp", "đăng kiểm", "phạt giao thông", "thuê xe", "vé tàu hỏa", "vé xe về quê",
        "tiền xe", "đi taxi", "đi xe ôm công nghệ", "gửi xe máy", "thay bình ắc quy", "mua nhớt", "đi bus",
        "phí đỗ xe", "grab về nhà", "xe khách", "bay về quê", "đổ xăng ô tô",
    ],
    "cat_3": [  # Mua sắm
        "áo thun", "áo khoác", "áo sơ mi", "quần jean", "quần short", "váy", "đầm", "giày", "giày thể thao", "dép",
        "túi xách", "balo", "ví da", "thắt lưng", "mũ", "kính mát", "đồng hồ", "mỹ phẩm", "son", "kem chống nắng",
        "sữa rửa mặt", "nước hoa", "dầu gội", "shopee", "lazada", "tiktok shop", "đặt hàng shopee", "tai nghe",
        "ốp lưng", "sạc dự phòng", "cáp sạc", "chuột", "bàn phím", "màn hình", "điện thoại", "laptop", "nồi chiên không dầu",
        "máy xay", "quạt", "gối", "chăn ga", "đồ gia dụng", "đồ chơi", "mua sắm", "đi mua sắm", "sắm đồ", "quà sinh nhật",
        "quà tặng bạn", "hoa", "giỏ hoa", "bình nước", "đồ dùng cá nhân", "tạp hóa", "siêu thị", "bigc", "winmart",
        "bách hóa xanh", "coolmate", "uniqlo", "zara", "mua quần áo",
    ],
    "cat_4": [  # Giải trí
        "xem phim", "vé xem phim", "cgv", "lotte cinema", "galaxy cinema", "netflix", "spotify", "youtube premium",
        "disney plus", "karaoke", "hát karaoke", "chơi game", "nạp game", "nạp thẻ game", "steam", "liên quân",
        "pubg", "genshin", "bowling", "billiard", "bida", "câu cá", "đi chơi", "đi du lịch", "du lịch", "đi biển",
        "đi đà lạt", "homestay", "khách sạn", "resort", "công viên", "khu vui chơi", "vé tham quan", "concert",
        "vé ca nhạc", "vé sự kiện", "escape room", "board game", "cafe sách", "hồ bơi", "đá bóng thuê sân", "thuê sân cầu lông",
        "đi picnic", "dã ngoại", "đi bar", "pub", "vé show", "rạp chiếu phim", "xem kịch", "chụp ảnh kỷ yếu",
    ],
    "cat_5": [  # Hóa đơn & Tiện ích
        "tiền điện", "tiền nước", "tiền nhà", "tiền thuê nhà", "tiền trọ", "tiền phòng", "tiền wifi", "wifi", "internet",
        "tiền mạng", "cước internet", "cước điện thoại", "nạp tiền điện thoại", "nạp sim", "nạp 4g", "gói data",
        "truyền hình cáp", "tiền gas", "gas", "tiền rác", "phí chung cư", "phí quản lý", "phí dịch vụ", "hóa đơn điện",
        "hóa đơn nước", "hóa đơn", "thanh toán hóa đơn", "đóng tiền nhà", "đóng tiền điện", "tiền điện nước",
        "bảo hiểm xe", "phí bảo hiểm", "tiền thuê phòng trọ", "viettel", "mobifone", "vinaphone", "fpt", "vnpt",
        "tiền nước sinh hoạt", "tiền vệ sinh", "phí gửi xe chung cư", "tiền thuê trọ tháng này",
    ],
    "cat_6": [  # Y tế & Sức khỏe
        "khám bệnh", "đi khám", "bệnh viện", "phòng khám", "mua thuốc", "thuốc cảm", "thuốc đau đầu", "thuốc ho",
        "thuốc dạ dày", "vitamin", "thực phẩm chức năng", "khẩu trang", "nha khoa", "nhổ răng", "trám răng",
        "niềng răng", "lấy cao răng", "xét nghiệm", "siêu âm", "chụp x quang", "tiêm vaccine", "tiêm phòng",
        "bảo hiểm y tế", "bác sĩ", "nhà thuốc", "long châu", "pharmacity", "phòng gym", "tập gym", "yoga",
        "massage", "vật lý trị liệu", "khám mắt", "cắt kính", "mắt kính", "khám da liễu", "băng gạc", "dầu gió",
        "đi khám răng", "thuốc kháng sinh", "tiền thuốc", "viện phí", "khám tổng quát", "hồ bơi tập bơi",
    ],
    "cat_7": [  # Giáo dục
        "học phí", "đóng học phí", "tiền học", "tiền học thêm", "học thêm", "gia sư", "khóa học", "khóa học online",
        "học tiếng anh", "ielts", "toeic", "lệ phí thi", "phí thi", "mua sách", "sách giáo khoa", "sách", "giáo trình",
        "photo tài liệu", "in tài liệu", "photocopy", "văn phòng phẩm", "bút", "vở", "máy tính cầm tay", "udemy",
        "coursera", "duolingo", "hội thảo", "workshop", "tiền ký túc xá", "học phí kỳ này", "phí tốt nghiệp", "lệ phí tuyển sinh",
        "thẻ thư viện", "đóng tiền lớp", "học đàn", "học vẽ", "học lái xe", "học bơi", "tiền lớp kỹ năng",
    ],
    "cat_8": [  # Tiền lương
        "lương", "nhận lương", "lương tháng", "tiền lương", "lương tháng này", "lương thực tập", "lương part time",
        "lương làm thêm", "lương cứng", "lương cơ bản", "công ty trả lương", "lương về", "lương đã về",
        "tiền công", "tiền công làm thêm", "lương kỳ 1", "lương kỳ 2", "lương tuần", "lương freelance", "lương ca đêm",
        "nhận tiền lương tháng", "lương giờ", "tiền làm thêm", "lương trợ giảng",
    ],
    "cat_9": [  # Tiền thưởng
        "thưởng", "tiền thưởng", "thưởng tết", "thưởng dự án", "bonus", "thưởng quý", "thưởng kpi", "thưởng nóng",
        "thưởng cuối năm", "thưởng tháng 13", "lì xì", "tiền lì xì", "học bổng", "thưởng doanh số", "thưởng chuyên cần",
        "thưởng sáng kiến", "thưởng hiệu suất", "tiền thưởng thi đấu", "giải thưởng", "thưởng lễ", "thưởng sinh viên giỏi",
        "thưởng giới thiệu", "nhận thưởng",
    ],
    "cat_10": [  # Đầu tư
        "lãi tiết kiệm", "lãi ngân hàng", "tiền lãi", "lãi gửi", "cổ tức", "lãi cổ phiếu", "bán cổ phiếu lời",
        "chứng khoán", "lãi trái phiếu", "lãi quỹ", "quỹ đầu tư", "coin", "bitcoin", "lãi crypto", "lợi nhuận đầu tư",
        "lời chứng khoán", "bán vàng lời", "lãi vàng", "lãi gửi kỳ hạn", "tiền lãi sổ tiết kiệm", "lãi ví momo",
        "nhận cổ tức", "lời bán coin", "cho thuê nhà", "tiền cho thuê phòng", "lãi p2p", "lợi nhuận kinh doanh",
        "lãi trái phiếu doanh nghiệp", "lãi gửi online",
    ],
    "cat_11": [  # Thu nhập khác
        "ba mẹ cho", "mẹ gửi tiền", "bố cho tiền", "ba gửi tiền", "mẹ chuyển khoản", "gia đình gửi", "bán đồ cũ",
        "bán đồ", "bán điện thoại cũ", "bán xe cũ", "được cho", "được tặng tiền", "nhận tiền", "chuyển khoản nhận",
        "bạn trả nợ", "trả nợ", "bạn trả tiền", "hoàn tiền", "hoàn tiền shopee", "cashback", "tiền mừng", "mừng cưới nhận",
        "tiền bán hàng", "bán hàng online", "nhận tiền bạn chuyển", "anh chị cho", "ông bà cho", "tiền hoàn thuế",
        "tiền bồi thường", "tiền thanh lý", "bán sách cũ", "hoàn tiền vé", "trúng thưởng", "nhận tiền hỗ trợ",
    ],
}

from lexicon_extra import EXTRA
from lexicon_extra2 import EXTRA2
for _k, _v in EXTRA2.items():
    LEXICON[_k] = LEXICON[_k] + [x for x in _v if x not in LEXICON[_k]]
for _k, _v in EXTRA.items():
    LEXICON[_k] = LEXICON[_k] + [x for x in _v if x not in LEXICON[_k]]

INCOME = {"cat_8", "cat_9", "cat_10", "cat_11"}

AMOUNTS = ["50k", "35k", "120k", "25k", "70k", "15k", "200k", "500k", "1tr2", "1tr", "2tr", "3 triệu", "10tr", "1,5tr",
           "50.000", "45000", "300 nghìn", "45 ngàn", "80.000đ", "250000", "12 triệu", "20k", "65k", "150k", "8tr5", "2 củ"]

EXPENSE_TEMPLATES = [
    "đi {x} {a}", "{x} với bạn {a}", "{x} cho cả nhà {a}", "tiền {x} {a}", "{x} lần này {a}", "{x} tuần này {a}",
    "{x} hết tổng cộng {a}", "ghi lại {x} {a}", "lỡ {x} mất {a}", "tối nay {x} {a}", "hôm kia {x} {a}", "{x} {a} nhé",
    "{x}", "{x} {a}", "{a} {x}", "hôm nay {x} {a}", "hôm qua {x} hết {a}", "{x} hết {a}", "vừa {x} {a}",
    "chi {a} cho {x}", "trả {x} {a}", "sáng nay {x} {a}", "tối qua {x} {a}", "{x} tốn {a}", "mất {a} {x}",
    "thanh toán {x} {a}", "đóng {x} {a}", "mua {x} {a}", "ngày 15/11 {x} {a}", "{x} hôm nay {a}",
    "hôm nay tôi {x} hết {a}", "hôm nay đã {x} {a}", "trưa nay {x} {a}", "chiều nay {x} {a}", "{x} tầm {a}",
]
INCOME_TEMPLATES = [
    "tiền {x} {a}", "{x} lần này {a}", "{x} tuần này {a}", "ghi lại {x} {a}", "hôm kia {x} {a}", "{x} {a} nhé",
    "vừa có {x} {a}", "{x} đã về {a}", "nhận {x} hôm nay {a}", "tháng này {x} {a}",
    "{x}", "{x} {a}", "{a} {x}", "hôm nay nhận {x} {a}", "nhận {x} {a}", "được {x} {a}", "{x} về {a}", "thu {x} {a}",
    "vừa nhận {x} {a}", "{x} tháng này {a}", "hôm qua {x} {a}", "sáng nay {x} {a}", "{x} hôm nay {a}", "tối qua có {x} {a}",
    "ngày 20/11 {x} {a}", "nhận được {x} {a}", "{x} +{a}",
]
