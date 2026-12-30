#!/bin/bash
cd "$(dirname "$0")/$1" || exit 1
export JAVA_HOME="$2"
timeout 590 ./gradlew $(case $1 in forge*) echo --no-daemon;; esac) build --console=plain > build.log 2>&1; echo "$1 exit $?"
grep -E -A3 "^[A-Z]:.*error:|^/.*error:|went wrong|warning: Cannot|Unable to (locate|find)" build.log | sed -E 's#^.*merged.java.com.pyding.trove.##; s/^\s+/  /' | grep -vE "^--|^\s*\^" | cut -c1-230 | awk '!s[$0]++' | head -"${ERRORS:-90}"
