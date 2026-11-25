# Audit team brief (D-114)

The sponsor asked for a careful search for ANY other bugs, errors or hidden problems. You are one of six audit teams, each on one area, working in parallel. Read /home/claude/r1a/TEAM_BRIEF.md (rules, CI via REST, attribution "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>" + Claude-Session line) and AGENTS.md.

Context: app 0.4.0 on main (7be4d76) has never run on a device except the sponsor's phone, where browser media detection, content identification and HLS/DASH picker failed (bug teams bug-browser, bug-discovery, bug-streams are on those — do not duplicate their fixes, but report anything you find in those areas to the lead). One cause found already: http:// was blocked (fixed, D-113).

Method:
1. Read the code of your area end to end, as a reviewer who assumes there are bugs. Look for: crashes (NPE, lateinit, !!, IllegalState, main-thread I/O, missing manifest entries, wrong process), silent failures (swallowed exceptions, catch-and-ignore, flows never collected, results discarded), wrong wiring (fake still used, seams never set, intents never handled), races and lifecycle bugs, Android 13/14/15/16 rule violations, data loss, security holes, resource leaks, mismatched strings between values/, values-ar/, values-en/ (missing keys → crash or English fallback), unreachable UI, dead settings that change nothing.
2. Write docs/audit/<AREA>.md: numbered findings with severity (P0 crash/data loss/security, P1 feature broken, P2 degraded, P3 minor), file:line, evidence, fix.
3. Fix P0 and P1 findings in your branch with tests where feasible; P2/P3 fix if cheap. Keep changes minimal and in your area. Push after every step; get CI green; `git merge main` before finishing.
4. Never claim a fix works on a device; say "compiled + JVM-tested".
Report: counts by severity, fixed vs open, CI URL, anything for other teams.
