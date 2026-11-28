# -*- coding: utf-8 -*-
"""Đo model đã xuất trên các bộ test viết tay: python eval_model.py"""
import csv, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from check_export import load, predict
from train import OUT, tokenize, read_csv

HERE = os.path.dirname(os.path.abspath(__file__))
labels, model = load(OUT)

known = set()
for t, _ in read_csv(os.path.join(HERE, "data", "generated_train.csv")) + read_csv(os.path.join(HERE, "data", "extra_train.csv")):
    known.update(tokenize(t))

for name in ("natural_test.csv", "natural_test2.csv"):
    rows = read_csv(os.path.join(HERE, "data", name))
    ok, wrong, oov, total = 0, [], 0, 0
    for text, label in rows:
        top = predict(labels, model, text)[0]
        toks = [t for t in tokenize(text) if t != "<num>"]
        oov += sum(1 for t in toks if t not in known); total += len(toks)
        if top[0] == label: ok += 1
        else: wrong.append((text, label, top[0], top[1]))
    print("%-20s %d/%d = %.1f%%   (từ chưa gặp khi train: %.0f%%)" % (name, ok, len(rows), 100 * ok / len(rows), 100 * oov / max(total, 1)))
    if "-v" in sys.argv:
        for w in wrong: print("   sai: %-45s đúng=%s đoán=%s (%.2f)" % w)
