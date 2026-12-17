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
- After committing, always push the work branch with `git push -u origin <branch>` and give the
  developer the link to create the pull request. Do not ask in chat and wait for an answer first:
  the tool permission prompt is the only approval needed. Before giving the link, run
  `git fetch origin` and rebase onto `origin/<base>`; if the conflicts are not clear-cut, run
  `git rebase --abort` and report the conflicting files instead. The only force-push allowed is
  `git push --force-with-lease` of your own rebased work branch; never plain `--force`, never push
  `main` (`AGENT-26`, `DEV-87`).
- Changes to these documents need the developer's approval before they are committed
  (`AGENT-13`).
