# Agent instructions

Instructions for AI coding agents working on Oar live in [CLAUDE.md](CLAUDE.md) (`AGENT_` rules).
Read it first, then [ARCHITECTURE.md](ARCHITECTURE.md) (`ARCH_` rules) and
[DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) (`DEV_` rules). The same rules apply to
every agent and tool, and every code change must follow them. [TESTING.md](TESTING.md),
[RELEASE.md](RELEASE.md), [PRODUCT.md](PRODUCT.md) and the decision records in [adr/](adr/README.md)
explain the how and the why.

The four that are never negotiable:

- Never add attribution for AI agents or tools anywhere: no `Co-Authored-By` trailers or
  "Generated with" lines in commits, pull requests, issues, comments or code (`DEV_01`).
- Never open, merge, close or comment on pull requests; that would need a `gh` login on the
  developer's machine, and the developer raises them (`AGENT_20`, `DEV_04`).
- Push the work branch only after asking the developer. After a yes, push it with
  `git push -u origin <branch>` and give the developer the link to create the pull request.
  Never push `main`, force-push or rewrite pushed history unless the developer asks (`AGENT_26`,
  `DEV_87`).
- Changes to these documents need the developer's approval before they are committed
  (`AGENT_13`).
