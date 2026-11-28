# -*- coding: utf-8 -*-
"""Đọc lại file model đã xuất và dự đoán độc lập với train.py, dùng để đối chiếu với bản Kotlin."""
import csv, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from train import features, DIM, OUT


def load(path):
    with open(path, encoding="utf-8") as f:
        lines = f.read().split("\n")
    labels = lines[2].split(" ", 1)[1].split(",")
    model = {}
    for line in lines[3:]:
        if not line.strip():
            continue
        label, b, pairs = line.split("\t")
        w = {}
        for p in pairs.split():
            i, v = p.split(":")
            w[int(i)] = float(v)
        model[label] = (float(b), w)
    return labels, model


def predict(labels, model, text):
    x = features(text)
    z = [model[l][0] + sum(model[l][1].get(i, 0.0) * v for i, v in x.items()) for l in labels]
    m = max(z)
    e = [math.exp(v - m) for v in z]
    s = sum(e)
    return sorted(zip(labels, [v / s for v in e]), key=lambda t: -t[1])


if __name__ == "__main__":
    labels, model = load(OUT)
    texts = [r["text"] for r in csv.DictReader(open(os.path.join(os.path.dirname(__file__), "data", "natural_test.csv"), encoding="utf-8"))]
    texts += ["HOM NAY AN PHO 50K", "an pho 50k", "Ăn Phở 50K", "xem phim 90k 😀", "đóng tiền nhà", "lương", "", "50k", "mua   sách   toán 85.000đ", "ƯỚC GÌ nhậu 300k"]
    with open("/tmp/parity.tsv", "w", encoding="utf-8") as f:
        for t in texts:
            top = predict(labels, model, t)[0]
            f.write("%s\t%s\t%.8f\n" % (t, top[0], top[1]))
    print("ghi", len(texts), "dòng /tmp/parity.tsv")
