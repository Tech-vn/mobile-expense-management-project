#!/usr/bin/env bash
# Chạy từ thư mục smartentry-training/: bash tests/run.sh   (cần python3 + numpy + scipy, JDK và kotlinc)
set -e
cd "$(dirname "$0")/.."
KT=../app/src/main/java/com/example/chitieu/smartentry
WORK=/tmp/aitest
mkdir -p "$WORK"
python3 check_export.py
cp ../app/src/main/assets/smartentry/category_model.txt "$WORK/model.txt"
cp /tmp/parity.tsv "$WORK/parity.tsv"
(cat data/natural_test.csv; tail -n +2 data/natural_test2.csv) > "$WORK/natural_test.csv"
kotlinc $KT/TextFeatures.kt $KT/CategoryClassifier.kt $KT/AmountParser.kt $KT/DateTimeParser.kt $KT/SmartEntryParser.kt tests/SmartEntrySelfTest.kt -include-runtime -d "$WORK/aitest.jar"
(cd "$WORK" && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar aitest.jar)
