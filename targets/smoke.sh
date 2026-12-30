#!/bin/bash
cd "$(dirname "$0")/$1" || exit 1
export JAVA_HOME="$2"
[ -f gradlew ] || exit 1
timeout 600 ./gradlew $(case $1 in forge*) echo --no-daemon;; esac) writeLaunch -Psmoke=all --console=plain > smoke-build.log 2>&1
code=$?
if [ $code != 0 ]; then echo "$1 build exit $code"; grep -E -A2 "error:|went wrong" smoke-build.log | cut -c1-260 | head -"${ERRORS:-70}"; exit 1; fi
. build-smoke/launch.env
i=0
for parts in ${3:-loot,keys,chests,items,storage,flow,natural games,dungeons}; do
  i=$((i+1)); dir="$PWD/run/$i"; rm -rf "$dir/screenshots" "$dir/config/trove_of_wonders" "$dir/saves"; mkdir -p "$dir"
  [ -f "$dir/options.txt" ] || printf 'renderDistance:6\nguiScale:2\nonboardAccessibility:false\ntutorialStep:none\nsoundCategory_master:0.0\n' > "$dir/options.txt"
  args=(@../../build-smoke/launch.args); [ -f build-smoke/launch.list ] && mapfile -t args < build-smoke/launch.list
  (cd "$dir"; timeout "${LIMIT:-280}" "$(cat ../../build-smoke/launch.java)" -Dtrove.smoke="$parts" "${args[@]}" > "smoke.log" 2>&1 & game=$!
   born=$SECONDS; while kill -0 $game 2>/dev/null; do sleep 2; [ $((SECONDS - born)) -gt 150 ] && ! grep -q 'CHECK part' smoke.log && { echo 'CHECK never started' >> smoke.log; kill $game; break; }; grep -qE "FormattedException|Crash report saved|Preparing crash report|LoadingFailedException" smoke.log && { sleep 3; kill $game; break; }; done; wait $game; echo "$1 [$parts] exit $?" >> smoke.log) &
done
wait
for n in $(seq 1 $i); do grep -E "CHECK|Exception|Caused|InvalidInjection|exit " "run/$n/smoke.log" | sed -E 's/^\[[^]]*\] \[[^]]*\] (\([^)]*\) )?//' | grep -v "CHECK part" | cut -c1-240 | grep -v "CHECK ok" | head -"${ERRORS:-70}"; echo "ok: $(grep -c "CHECK ok" run/$n/smoke.log)"; done
