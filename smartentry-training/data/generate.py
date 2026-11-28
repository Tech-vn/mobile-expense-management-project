# -*- coding: utf-8 -*-
"""
Bộ sinh câu huấn luyện đa dạng. Mỗi câu được ghép từ: thời gian + động từ dẫn + cụm từ danh mục + người đi cùng +
địa điểm + số tiền (nhiều cách viết) + đuôi câu, rồi thêm viết tắt, lỗi gõ, chữ hoa, emoji.
Câu "khác nhau" được tính theo nội dung từ (đã bỏ dấu, số tiền gộp thành <num>), nên đổi mỗi số tiền không tính là câu mới.
"""
import random

TIME = ["", "", "", "", "hôm nay", "hôm nay", "hôm qua", "hôm qua", "sáng nay", "trưa nay", "chiều nay", "tối nay", "tối qua", "hôm kia",
        "cuối tuần", "thứ 6", "chủ nhật", "thứ 7", "tuần này", "tuần trước", "hồi sáng", "vừa nãy", "ngày 12/11", "20/11", "5/11",
        "7h sáng", "8h tối", "đầu tháng", "cuối tháng", "sáng qua", "chiều qua", "mấy hôm trước", "hôm thứ 2"]
LEAD_EXP = ["", "", "", "", "mua", "trả", "chi", "tốn", "mất", "đóng", "thanh toán", "vừa", "đã", "lỡ", "tiêu", "bỏ ra", "ghi nhận",
            "note lại", "nhớ ghi", "đi", "order", "đặt", "gọi", "tôi", "mình", "tui", "hôm nay tôi", "lại", "phải", "tốn tiền cho"]
LEAD_INC = ["", "", "", "nhận", "được", "vừa nhận", "có", "thu", "nhận được", "đã nhận", "tiền", "vừa có", "vừa được", "lại nhận",
            "tôi nhận", "mình được", "thấy có", "báo có", "ting ting", "đã về"]
COMP = ["", "", "", "", "", "với bạn", "với người yêu", "với đồng nghiệp", "cho cả nhà", "một mình", "cùng team", "với mẹ", "với em",
        "cho con", "với sếp", "với nhóm", "cùng lớp", "cho bạn", "cho ba mẹ"]
PLACE = ["", "", "", "", "", "ở gần nhà", "ở trường", "ở công ty", "ở q7", "ở thủ đức", "ở hà nội", "ở sài gòn", "ở đà nẵng", "online",
         "trên mạng", "ở q1", "ở bình thạnh", "ở cầu giấy", "ở đà lạt", "ở nhà"]
TAIL = ["", "", "", "", "", "", "nhé", "nha", "á", "luôn", "rồi", "đó", "nè", "ok", "haha", "😂", ":)", "!", ".", "...", "nhỉ", "huhu", "👍"]
AMT_PRE = ["", "", "", "hết", "tốn", "mất", "giá", "tầm", "khoảng", "tổng", "=", "-", "hết tổng", "với giá", "trả", "tính ra", "gần", "chừng"]
AMT_POST = ["", "", "", "", "", "thôi", "nhé", "luôn", "tròn", "chẵn"]

PATTERNS_EXP = [
    (5, "{time} {lead} {x} {comp} {place} {amt} {tail}"),
    (4, "{time} {x} {amt} {comp} {tail}"),
    (4, "{lead} {x} {amt}"),
    (3, "{x} {comp} {time} {amt}"),
    (2, "{amt} {x} {time}"),
    (2, "chi {amt} cho {x} {time}"),
    (3, "{time} {comp} {lead} {x} {amt}"),
    (2, "{x} {place} {amt}"),
    (1, "{x}"),
    (3, "{lead} {x} {place} {comp} {time} {amt} {tail}"),
    (2, "{x} {amt} {time}"),
    (2, "{amt} cho {x} {comp}"),
    (1, "ghi chép: {x} {amt}"),
    (1, "{time}: {x} - {amt}"),
]
PATTERNS_INC = [
    (5, "{time} {lead} {x} {amt} {tail}"),
    (3, "{x} về {amt}"),
    (3, "{x} {amt} đã về {tail}"),
    (3, "nhận {x} {amt}"),
    (2, "+{amt} {x}"),
    (3, "{time} {x} {amt}"),
    (2, "{x} {time} {amt} {tail}"),
    (2, "{lead} {x} {comp} {amt}"),
    (1, "{x}"),
    (1, "{time}: +{amt} ({x})"),
]

ABBREV = [("cà phê", "cf"), ("cà phê", "cafe"), ("chuyển khoản", "ck"), ("thanh toán", "tt"), ("điện thoại", "đt"),
          ("sinh nhật", "sn"), ("không", "ko"), ("được", "đc"), ("với", "vs"), ("tiền", "tn"), ("hôm nay", "hnay"),
          ("hôm qua", "hqua"), ("người yêu", "ny"), ("công ty", "cty"), ("trà sữa", "tra sua"), ("tháng", "th"), ("ngày", "ng")]

RANGES = {
    "cat_1": (10, 700), "cat_2": (5, 1500), "cat_3": (30, 5000), "cat_4": (30, 3000), "cat_5": (30, 5000), "cat_6": (20, 3000),
    "cat_7": (20, 12000), "cat_8": (500, 25000), "cat_9": (300, 12000), "cat_10": (10, 5000), "cat_11": (30, 20000),
}


def amount_text(label, rng):
    lo, hi = RANGES[label]
    k = int(rng.triangular(lo, hi, lo + (hi - lo) * 0.2))
    k = max(lo, k)
    if k >= 100:
        k = round(k / 10) * 10
    if k < 1000:
        v = k * 1000
        forms = ["{k}k", "{k}k", "{k}K", "{k} k", "{k}.000", "{k}.000đ", "{v}", "{v}đ", "{k} nghìn", "{k} ngàn", "{k}k vnd",
                 "{k},000", "{k}.000 vnđ", "{k}", "{k}k đồng", "{k} nghin"]
        if k % 100 == 0 and k >= 100:
            forms += ["{m1}tr", "{m1} triệu"]
        return rng.choice(forms).format(k=k, v=v, m1=(str(k // 100)))
    m = k / 1000.0
    whole, rest = int(m), int(round((m - int(m)) * 10))
    forms = []
    if rest == 0:
        forms += ["{w}tr", "{w}tr", "{w} triệu", "{w}tr", "{w} củ", "{w}m", "{w}.000.000", "{w}.000.000đ", "{w} triệu đồng", "{w}000k"]
    else:
        forms += ["{w}tr{r}", "{w}tr{r}", "{w},{r}tr", "{w}.{r}tr", "{w} triệu {r}", "{w}tr{r}00"]
        if rest == 5:
            forms += ["{w} triệu rưỡi", "{w}tr rưỡi"]
    return rng.choice(forms).format(w=whole, r=rest)


def _pick(rng, patterns):
    total = sum(w for w, _ in patterns)
    r = rng.uniform(0, total)
    for w, p in patterns:
        r -= w
        if r <= 0:
            return p
    return patterns[-1][1]


def make_sentence(label, item, income, rng):
    pattern = _pick(rng, PATTERNS_INC if income else PATTERNS_EXP)
    has_amount = rng.random() > 0.05
    amt = ""
    if has_amount:
        amt = (rng.choice(AMT_PRE) + " " + amount_text(label, rng) + " " + rng.choice(AMT_POST)).strip()
    text = pattern.format(
        time=rng.choice(TIME), lead=rng.choice(LEAD_INC if income else LEAD_EXP), x=item,
        comp=rng.choice(COMP), place=rng.choice(PLACE), amt=amt, tail=rng.choice(TAIL))
    text = " ".join(text.split())
    if rng.random() < 0.12:
        for src, dst in rng.sample(ABBREV, 2):
            text = text.replace(src, dst)
    if rng.random() < 0.18:
        text = add_typo(text, rng)
    r = rng.random()
    if r < 0.12:
        text = text.capitalize()
    elif r < 0.17:
        text = text.upper()
    return text


def add_typo(s, rng):
    if len(s) < 6:
        return s
    for _ in range(5):
        i = rng.randrange(1, len(s) - 1)
        if s[i].isalpha() and s[i - 1].isalpha():
            kind = rng.choice(["del", "swap", "dup"])
            if kind == "del":
                return s[:i] + s[i + 1:]
            if kind == "swap" and s[i + 1].isalpha():
                return s[:i] + s[i + 1] + s[i] + s[i + 2:]
            return s[:i] + s[i] + s[i:]
    return s


def generate(items_by_label, income_labels, per_label, key_fn, forbidden_keys, rng, max_attempts=60):
    """Trả về danh sách (câu, nhãn) gồm per_label câu KHÁC NHAU cho mỗi nhãn."""
    rows, seen = [], set(forbidden_keys)
    for label, items in items_by_label.items():
        order, got, attempts = [], 0, 0
        while got < per_label and attempts < per_label * max_attempts:
            if not order:
                order = items[:]
                rng.shuffle(order)
            item = order.pop()
            text = make_sentence(label, item, label in income_labels, rng)
            attempts += 1
            key = key_fn(text)
            if key in seen or not key:
                continue
            seen.add(key)
            rows.append((text, label))
            got += 1
        if got < per_label:
            print("  cảnh báo: %s chỉ sinh được %d/%d câu khác nhau" % (label, got, per_label))
    return rows
