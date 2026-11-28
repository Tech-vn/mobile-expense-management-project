# -*- coding: utf-8 -*-
"""
Huấn luyện mô hình phân loại danh mục cho tính năng "Nhập nhanh".

Mô hình: hồi quy softmax (logistic regression nhiều lớp) trên đặc trưng băm:
  từ đơn + cặp từ + n-gram ký tự (3-5) của từng từ, bỏ dấu tiếng Việt trước khi tách.
Chạy:   python train.py
Kết quả: app/src/main/assets/smartentry/category_model.txt  (app đọc file này, không cần thư viện ngoài)

Muốn model giỏi hơn: thêm câu vào data/extra_train.csv (cột text,label) hoặc thêm từ vào data/lexicon.py rồi chạy lại.
"""
import csv, os, random, re, sys, unicodedata
import numpy as np
from scipy import sparse
from scipy.optimize import minimize

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "data"))
from lexicon import LEXICON, INCOME
from generate import generate

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "app", "src", "main", "assets", "smartentry", "category_model.txt")
DIM = 16384
LABELS = list(LEXICON.keys())
rng = random.Random(7)


# ---------- Tiền xử lý: PHẢI giống hệt bản Kotlin (TextFeatures.kt) ----------
def fold(text):
    text = unicodedata.normalize("NFC", text)
    out = []
    for ch in text:
        c = ch.lower()
        if len(c) != 1:
            c = ch
        if c == "đ":
            out.append("d")
            continue
        base = unicodedata.normalize("NFD", c)[0]
        out.append(" " if unicodedata.combining(base) else base)
    return "".join(out)


def tokenize(text):
    toks = re.findall(r"[a-z0-9]+", fold(text))
    return ["<num>" if any(ch.isdigit() for ch in t) else t for t in toks]


def fnv1a(s):
    h = 0x811C9DC5
    for b in s.encode("utf-8"):
        h ^= b
        h = (h * 0x01000193) & 0xFFFFFFFF
    return h


def features(text):
    toks = tokenize(text)
    feats = []
    for i, t in enumerate(toks):
        feats.append("w:" + t)
        if i + 1 < len(toks):
            feats.append("b:" + t + "_" + toks[i + 1])
        if t != "<num>":
            p = "<" + t + ">"
            for n in (3, 4, 5):
                for j in range(len(p) - n + 1):
                    feats.append("c:" + p[j:j + n])
    vec = {}
    for f in feats:
        k = fnv1a(f) & (DIM - 1)
        vec[k] = vec.get(k, 0.0) + 1.0
    norm = sum(v * v for v in vec.values()) ** 0.5
    return {k: v / norm for k, v in vec.items()} if norm > 0 else {}


# ---------- Dữ liệu ----------
def add_typo(s):
    if len(s) < 5 or rng.random() > 0.2:
        return s
    i = rng.randrange(1, len(s) - 1)
    if not s[i].isalpha():
        return s
    kind = rng.choice(["del", "swap", "dup"])
    if kind == "del":
        return s[:i] + s[i + 1:]
    if kind == "swap" and s[i + 1].isalpha():
        return s[:i] + s[i + 1] + s[i] + s[i + 2:]
    return s[:i] + s[i] + s[i:]


def key_of(text):
    return " ".join(tokenize(text))


def make_rows(items_by_label, per_label=455, forbidden=frozenset()):
    return generate(items_by_label, INCOME, per_label, key_of, forbidden, rng)


def read_csv(path):
    if not os.path.exists(path):
        return []
    with open(path, encoding="utf-8") as f:
        return [(r["text"], r["label"]) for r in csv.DictReader(f) if r["label"] in LABELS]


def to_matrix(rows):
    data, ri, ci = [], [], []
    for r, (text, _) in enumerate(rows):
        for k, v in features(text).items():
            ri.append(r); ci.append(k); data.append(v)
    X = sparse.csr_matrix((data, (ri, ci)), shape=(len(rows), DIM))
    y = np.array([LABELS.index(l) for _, l in rows])
    return X, y


# ---------- Huấn luyện (softmax + L2, tối ưu bằng L-BFGS) ----------
def fit(X, y, l2):
    n, K = X.shape[0], len(LABELS)
    Y = np.zeros((n, K)); Y[np.arange(n), y] = 1.0

    def loss_grad(theta):
        W = theta[:DIM * K].reshape(DIM, K)
        b = theta[DIM * K:]
        Z = X @ W + b
        Z -= Z.max(axis=1, keepdims=True)
        P = np.exp(Z); P /= P.sum(axis=1, keepdims=True)
        loss = -np.log(P[np.arange(n), y] + 1e-12).mean() + l2 * (W * W).sum()
        G = (P - Y) / n
        gW = X.T @ G + 2 * l2 * W
        return loss, np.concatenate([np.asarray(gW).ravel(), G.sum(axis=0)])

    res = minimize(loss_grad, np.zeros(DIM * K + K), jac=True, method="L-BFGS-B", options={"maxiter": 300})
    return res.x[:DIM * K].reshape(DIM, K), res.x[DIM * K:]


def predict(W, b, X):
    Z = X @ W + b
    Z -= Z.max(axis=1, keepdims=True)
    P = np.exp(Z); return P / P.sum(axis=1, keepdims=True)


def accuracy(W, b, rows):
    X, y = to_matrix(rows)
    return (predict(W, b, X).argmax(axis=1) == y).mean()


# ---------- Xuất file model dạng text để Kotlin đọc ----------
def export(W, b, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write("CHITIEU_CAT_MODEL 1\n")
        f.write("dim %d\n" % DIM)
        f.write("labels %s\n" % ",".join(LABELS))
        for k, label in enumerate(LABELS):
            pairs = ["%d:%.5g" % (i, W[i, k]) for i in np.nonzero(np.abs(W[:, k]) > 0.02)[0]]
            f.write("%s\t%.5g\t%s\n" % (label, b[k], " ".join(pairs)))


def diversity_report(rows):
    toks = [tokenize(t) for t, _ in rows]
    keys = {" ".join(t) for t in toks}
    vocab = {w for t in toks for w in t if w != "<num>"}
    lengths = [len(t) for t in toks]
    raw = {t for t, _ in rows}
    print("  số câu: %d | khác nhau theo nội dung từ: %d | khác nhau theo chuỗi gốc: %d" % (len(rows), len(keys), len(raw)))
    print("  số từ vựng riêng biệt: %d | độ dài câu (từ): trung bình %.1f, ngắn nhất %d, dài nhất %d" % (len(vocab), sum(lengths) / len(lengths), min(lengths), max(lengths)))
    per = {}
    for _, l in rows:
        per[l] = per.get(l, 0) + 1
    print("  số câu mỗi danh mục:", ", ".join("%s=%d" % (k, per[k]) for k in sorted(per, key=lambda x: int(x.split('_')[1]))))


if __name__ == "__main__":
    extra = read_csv(os.path.join(HERE, "data", "extra_train.csv"))
    natural = read_csv(os.path.join(HERE, "data", "natural_test.csv"))
    natural2 = read_csv(os.path.join(HERE, "data", "natural_test2.csv"))
    test_keys = {key_of(t) for t, _ in natural + natural2}

    # Đánh giá thật: giữ lại 20% CỤM TỪ (không chỉ 20% câu) để đo khả năng gặp từ chưa thấy
    train_items, test_items = {}, {}
    for label, items in LEXICON.items():
        items = items[:]; rng.shuffle(items)
        cut = int(len(items) * 0.8)
        train_items[label], test_items[label] = items[:cut], items[cut:]
    train_rows = make_rows(train_items, per_label=364, forbidden=test_keys) + extra
    heldout_rows = make_rows(test_items, per_label=80, forbidden=test_keys)

    Xtr, ytr = to_matrix(train_rows)
    best = None
    for l2 in (1e-6, 1e-5):
        W, b = fit(Xtr, ytr, l2)
        acc = accuracy(W, b, heldout_rows)
        print("l2=%g  held-out vocabulary acc=%.3f" % (l2, acc))
        if best is None or acc > best[0]:
            best = (acc, l2, W, b)
    _, l2, W, b = best
    print("chọn l2=%g" % l2)
    print("Độ chính xác trên cụm từ chưa thấy khi train      : %.1f%%" % (100 * accuracy(W, b, heldout_rows)))
    print("Độ chính xác trên natural_test  (%d câu viết tay)  : %.1f%%" % (len(natural), 100 * accuracy(W, b, natural)))
    print("Độ chính xác trên natural_test2 (%d câu viết tay)  : %.1f%%" % (len(natural2), 100 * accuracy(W, b, natural2)))

    # Bản phát hành: train trên toàn bộ cụm từ, 5000 câu khác nhau + câu viết tay
    all_rows = make_rows(LEXICON, per_label=455, forbidden=test_keys) + extra
    print("Bộ dữ liệu phát hành:")
    diversity_report(all_rows)
    Xa, ya = to_matrix(all_rows)
    W, b = fit(Xa, ya, l2)
    export(W, b, OUT)
    print("đã ghi", os.path.normpath(OUT), "%d KB" % (os.path.getsize(OUT) // 1024))
    all_texts = os.path.join(HERE, "data", "generated_train.csv")
    with open(all_texts, "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f); w.writerow(["text", "label"]); w.writerows(all_rows)
    print("đã ghi", os.path.normpath(all_texts))
