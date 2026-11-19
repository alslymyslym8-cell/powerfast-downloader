#!/bin/bash
set -e
STAMP=${1:-$(date +%Y-%m-%d_%H%M)}
OUT=/home/claude/pkg3; rm -rf $OUT; mkdir -p $OUT/BEYOND_ADM_FULL
D=$OUT/BEYOND_ADM_FULL
cp -r /home/claude/project/BEYOND_ADM $D/
cp -r /home/claude/project/SPIKES $D/ 2>/dev/null || true
cp /home/claude/project/AUTONOMOUS_PLAN.md /home/claude/project/FAST_TRACK_BRIEF.md /home/claude/project/MORNING_SUMMARY.md $D/ 2>/dev/null || true
mkdir -p $D/research_workspace $D/feature_list $D/screen_designs $D/build_scripts
rsync -a --exclude '*.apk' /home/claude/research/ $D/research_workspace/
cp /home/claude/out/* $D/feature_list/ 2>/dev/null || true
cp -r /home/claude/design/project/* $D/screen_designs/
cp /home/claude/work/*.py /home/claude/work/*.csv $D/build_scripts/ 2>/dev/null || true
find $D -name '*.apk' -delete
cd $OUT && zip -qr BEYOND_ADM_FULL_$STAMP.zip BEYOND_ADM_FULL && ls -la $OUT/*.zip
