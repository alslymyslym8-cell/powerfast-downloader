#!/bin/bash
set -e
STAMP=${1:-$(date +%Y-%m-%d_%H%M)}
OUT=/home/claude/pkg_full; rm -rf $OUT; mkdir -p $OUT/BEYOND_ADM_FULL; D=$OUT/BEYOND_ADM_FULL
cp /home/claude/HANDOFF_FOR_NEXT_MODEL.md $D/
cp -r /home/claude/project/BEYOND_ADM /home/claude/project/SPIKES $D/
cp /home/claude/project/*.md $D/ 2>/dev/null || true
mkdir -p $D/feature_list $D/research_workspace $D/build_scripts $D/pkgtools $D/screen_designs $D/design_tools $D/apk_extractions $D/apk_tools $D/uploads_non_apk $D/incoming $D/scratch_and_agent_work
cp -r /home/claude/out/. $D/feature_list/
cp -r /home/claude/research/. $D/research_workspace/
cp -r /home/claude/work/. $D/build_scripts/
cp -r /home/claude/pkgtools/. $D/pkgtools/
cp -r /home/claude/design/project/. $D/screen_designs/
for x in /home/claude/design/*; do [ "$(basename $x)" != project ] && cp -r $x $D/design_tools/; done
cp -r /home/claude/apk_out/. $D/apk_extractions/
cp -r /home/claude/apk_tools/. $D/apk_tools/
for f in /mnt/user-data/uploads/*; do case "$f" in *.apk) ;; *) cp "$f" $D/uploads_non_apk/;; esac; done
cp -r /home/claude/incoming/. $D/incoming/
[ -d /home/claude/powerfast ] && cp -r /home/claude/powerfast $D/powerfast_R0_code
for d in adm_apk audit3 ir02 merge_pkg merge_tools merge_tools2 pr_fix rev2 revscripts rt_work scratch scratch1y scratch_c scratch_circ scratch_in tmp_gen verifier_work vrb2_scripts vrc2_scripts vrd1_scripts vt vt_src vwork w1work work_baseline_C work_ua7 v2fix; do [ -d /home/claude/$d ] && cp -r /home/claude/$d $D/scratch_and_agent_work/; done
mkdir -p $D/scratch_and_agent_work/spike_work_scripts; find /home/claude/spike_work -type f -size -2M \( -name '*.py' -o -name '*.java' -o -name '*.md' -o -name '*.csv' -o -name '*.json' -o -name '*.txt' -o -name '*.sh' \) -exec cp --parents {} $D/scratch_and_agent_work/spike_work_scripts/ \; 2>/dev/null || true
T=$D/scratch_and_agent_work/tmp_agent_work; mkdir -p $T; (cd /tmp && for x in *; do case "$x" in dl|src|ir05_src|clones|claude-*|code-sign|codesign-mcp-config.json|env-manager.log|environment-manager*|node-compile-cache|v8-compile-cache-0|cc-socks|*.lock|hsperfdata*|systemd*) continue;; esac; if [ -d "$x" ]; then find "$x" -type f -size -3M ! -name '*.apk' ! -name '*.dex' ! -name '*.so' ! -path '*/.git/*' -exec cp --parents {} $T/ \; 2>/dev/null; elif [ -f "$x" ] && [ $(stat -c%s "$x") -lt 3000000 ]; then cp "$x" $T/; fi; done)
echo "clone_dir,repo_url,commit" > $D/CLONES_LIST.csv; cat /tmp/clones_list.csv >> $D/CLONES_LIST.csv
find $D \( -name '*.apk' -o -name '*.dex' -o -name '*.so' -o -name '*.aab' -o -name '*.jks' -o -name '*.keystore' \) -delete
find $D -type d -name .git -prune -exec rm -rf {} + 2>/dev/null || true
cd $D && find . -type f | sort > FILE_LIST.txt
cd $OUT && zip -qr BEYOND_ADM_FULL_BACKUP_$STAMP.zip BEYOND_ADM_FULL && ls -la $OUT/*.zip && wc -l $D/FILE_LIST.txt
