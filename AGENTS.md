# Agent instructions

Instructions for AI coding agents working on Oar live in [CLAUDE.md](CLAUDE.md) (`AGENT-` rules).
Read it first, then [ARCHITECTURE.md](ARCHITECTURE.md) (`ARCH-` rules) and
[DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) (`DEV-` rules), and for UI work
[UI_STANDARDS.md](UI_STANDARDS.md) (`UI-` rules). The same rules apply to
every agent and tool, and every code change must follow them. [TESTING.md](TESTING.md),
[RELEASE.md](RELEASE.md), [PRODUCT.md](PRODUCT.md) and the decision records in [adr/](adr/README.md)
explain the how and the why.

The four that are never negotiable:

- Never add attribution for AI agents or tools anywhere: no `Co-Authored-By` trailers or
  "Generated with" lines in commits, pull requests, issues, comments or code (`DEV-01`).
- Never open, merge, close or comment on pull requests; that would need a `gh` login on the
  developer's machine, and the developer raises them (`AGENT-20`, `DEV-04`).
- After committing, always push the work branch, rebase it onto its target and give the
  developer the link to create the pull request, without asking in chat first. `DEV-87` sets out
  the steps and the one force-push allowed (`AGENT-26`).
- Changes to these documents need the developer's approval before they are committed
  (`AGENT-13`).
