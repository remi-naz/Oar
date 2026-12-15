# Agent instructions

Instructions for AI coding agents working on Oar live in [CLAUDE.md](CLAUDE.md) (`AGENT_` rules).
Read it first, then [ARCHITECTURE.md](ARCHITECTURE.md) (`ARCH_` rules) and
[DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) (`DEV_` rules). The same rules apply to
every agent and tool, and every code change must follow them. [TESTING.md](TESTING.md),
[RELEASE.md](RELEASE.md), [PRODUCT.md](PRODUCT.md) and the decision records in [adr/](adr/README.md)
explain the how and the why.

The three that are never negotiable:

- Never add attribution for AI agents or tools anywhere: no `Co-Authored-By` trailers or
  "Generated with" lines in commits, pull requests, issues, comments or code (`DEV_01`).
- Never open, merge or comment on pull requests. When the work is done, tell the developer the
  branch is ready; they raise the PR (`AGENT_20`).
- Changes to these documents need the developer's approval before they are committed
  (`AGENT_13`).
