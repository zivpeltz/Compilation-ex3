#!/bin/bash
# run_tests.sh : build SEMANT, run every test, print the failures and a total
cd "$(dirname "$0")"
make > /dev/null 2>&1 || { echo "BUILD FAILED - run make to see the errors"; exit 1; }
mkdir -p output
pass=0; total=0

check() {   # check <input file> <expected output file>
  java -jar SEMANT "$1" output/out.txt > /dev/null 2>&1
  got=$(cat output/out.txt); want=$(cat "$2")
  total=$((total+1))
  if [ "$got" = "$want" ]; then pass=$((pass+1))
  else printf 'FAIL  %-58s got %-10s want %s\n' "$(basename "$1" .txt)" "$got" "$want"; fi
}

for f in input/TEST_*.txt; do
  name=$(basename "$f" .txt)
  exp="expected_output/${name}_Expected_Output.txt"
  # TEST_19's expected file is missing the "_Error" part of its name
  [ -f "$exp" ] || exp="expected_output/${name%_Error}_Expected_Output.txt"
  check "$f" "$exp"
done

# the extra tests made by make_spec_tests.py, if you created them
for f in spec_tests/*.txt; do
  [ -f "$f" ] && check "$f" "${f%.txt}.expected"
done

echo "passed $pass / $total"