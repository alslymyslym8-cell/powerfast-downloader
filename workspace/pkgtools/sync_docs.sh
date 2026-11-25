#!/bin/bash
# Mirror project records into branch project-docs and push.
D=/home/claude/pf-docs
m(){ rm -rf "$2"; mkdir -p "$(dirname "$2")"; cp -a "$1" "$2"; }
m /home/claude/project $D/project
m /home/claude/design/project $D/design/artboards
[ -d /home/claude/design/tools ] && m /home/claude/design/tools $D/design/tools
m /home/claude/r1a $D/r1a
cp /home/claude/HANDOFF_FOR_NEXT_MODEL.md $D/
for x in out pkgtools merge_tools merge_tools2 research revscripts; do m /home/claude/$x $D/workspace/$x; done
find /home/claude/work -maxdepth 1 -type f -exec cp -a {} $D/workspace/work/ \;
cd $D && git add -A && git commit -qm "Sync project records $(date -u +%FT%TZ)

Co-Authored-By: Claude Fable 5.2 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01FQPWVf8YFVPT75gpbPjWyB"; git push -q origin project-docs 2>&1 | grep -v "^remote:\|acknowledg\|negotiation"
echo "docs: $(git -C $D log --oneline -1)"
