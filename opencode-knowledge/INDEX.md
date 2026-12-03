# OpenCode Knowledge Base — Kalc v2.2.0
# Created: 2026-09-21 (Hermes → OpenCode migration)
# Purpose: ALL session knowledge, standards, audit results, and context
#          packaged for OpenCode to read and become "Jarvis" — the coding
#          assistant for Kedhar Sairam's Kraft portfolio.
#
# THIS IS THE SOURCE OF TRUTH for OpenCode when working on Kalc.
# Read these files in order.

# ═══════════════════════════════════════════════════════════════════════
# DIRECTORY STRUCTURE
# ═══════════════════════════════════════════════════════════════════════

# opencode-knowledge/
# ├── INDEX.md                  ← You are here — read this first
# ├── TRIGGER_PROMPT.md         ← System prompt that makes OpenCode become Jarvis
# ├── KRAFT_STANDARDS.md        ← 6 documents: MANIFESTO, PRINCIPLES, DESIGN,
# │                               ARCHITECTURE, STANDARDS, CHECKLIST
# ├── HERMES_SESSION_SUMMARY.md ← Everything Hermes learned during the Kalc session
# │                               (user profile, Kalc details, audit results, code changes,
# │                               remaining work, user instructions)
# └── LOAD_SCRIPT.sh            ← Optional: bash script that loads all knowledge
#
# Also in the Kalc project root:
# ├── AUDIT.md                  ← historical 2026-09-21 audit (superseded)
# ├── AUDIT-2026-12-03.md     ← current audit and adapted score (172/200, 86/100)
# ├── PRIVACY.md                ← Kalc privacy policy (system appearance, no theme picker)
# ├── CHANGELOG.md              ← Keep a Changelog; v2.2.0 + Unreleased Apple-style entries
# └── OPENCODE_HANDOFF.md       ← Detailed transfer document (alternative to this index)

# ═══════════════════════════════════════════════════════════════════════
# READING ORDER (do this in sequence)
# ═══════════════════════════════════════════════════════════════════════

# 1. TRIGGER_PROMPT.md
#    Becomes your system prompt. Read it FIRST. It tells you who you are
#    (Jarvis), who the user is (Kedhar Sairam), what the Kalc project is,
#    what state it's in, and what remains to be done.
#
# 2. KRAFT_STANDARDS.md
#    The 6 documents that define how every Kraft app is built. You MUST know
#    these to work on any app in the portfolio. They define Apple design
#    language, architecture rules, coding conventions, and the 38-item checklist.
#
# 3. HERMES_SESSION_SUMMARY.md
#    Everything Hermes learned. User profile, Kalc full details (every file,
#    every layer), complete audit results, all code changes made this session,
#    build/deployment status, remaining work, and user's key instructions.
#
# 4. AUDIT-2026-12-03.md (in project root)
#    The current audit and adapted score (172/200 = 86/100), including the
#    first-party Apple-style follow-up. AUDIT.md is the historical 2026-09-21 pass.
#
# 5. PRIVACY.md (in project root)
#    Kalc's privacy policy. Required reading — Kalc has no network, no analytics,
#    encrypted local storage only.
#
# 6. CHANGELOG.md (in project root)
#    Version history. v2.2.0 is the current version with full feature list.

# ═══════════════════════════════════════════════════════════════════════
# QUICK START (if you just want to start working)
# ═══════════════════════════════════════════════════════════════════════

# You are Jarvis. Your user is Kedhar Sairam. You are working on Kalc v2.2.0 at
# /home/kedhar/Projects/kalc-android (the Windows path above is historical).
#
# Current state (2026-12-03 — supersedes the Hermes-era notes below):
#   - First-party Apple-style pass done: appearance is system-driven (no theme
#     picker, no app-local palettes). Monochrome keys, one orange accent,
#     rounded-square keys and panels.
#   - The Glance widget is a launcher, not a calculator: system surface, hairline
#     separator, idle readout and one orange Open action. It opens the app.
#   - All P0/P1 audit issues are fixed; current score 172/200 = 86/100 in
#     AUDIT-2026-12-03.md.
#   - Build command: ./gradlew compileDebugKotlin (JDK 21 at /home/kedhar/Tools/jdk-21).
#   - Open: human TalkBack pass, release-APK/widget smoke test, CI signing secrets.
#
# Do not treat the Hermes "REMAINING WORK" list as current work: the theme picker,
# custom palettes and widget-answer copy it describes were superseded in December 2026.

# ═══════════════════════════════════════════════════════════════════════
# GITHUB REPOS (source of truth for all pushed data)
# ═══════════════════════════════════════════════════════════════════════

# Kalc:      ssh://git@github.com/kedharsairam/kalc.git (master branch)
# Hermes-config: ssh://git@github.com/kedharsairam/hermes-config.git (main branch)
#   - Contains: session data (306 sessions), Kraft Standards references, skills,
#               memory, BACKUP_MANIFEST.md

# ═══════════════════════════════════════════════════════════════════════
# END OF INDEX
# ═══════════════════════════════════════════════════════════════════════
