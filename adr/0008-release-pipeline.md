# 0008. Tag-driven release pipeline to Google Play

- **Status:** Accepted
- **Date:** 2026-08-15 (PRs #205 and #206, signing and pipeline); later changes in #216 (fastlane,
  2026-08-16), #236 (generic changelog, 2026-10-17), #279 (separate deploy workflow) and #280
  (prerelease builds from other branches, both 2026-11-05)

## Context

Versions used to be bumped by hand in many "version bump" commits. The workflows now record their
own reasons in comments: `main` requires pull requests and signed commits, and a squash-merge done
through the API is signed by GitHub, "so this satisfies the signed commit rule without needing a
bot signing key"; input checks exist "so a feature-branch build can never look like (or ship as)
a stable release"; Play Store "is the only distribution channel for now". Why fastlane and why a
generic changelog was chosen: not recorded.

## Decision

The Version Bump workflow (run by hand from a branch) bumps the `production` flavour's
`versionCode` and `versionName` with `.github/scripts/bump_version.py`, merges that through a bot
pull request, and pushes an annotated `v<version>` tag whose message carries the Play track. The
tag triggers Build Release, which builds a signed `bundleProductionRelease` AAB and creates a
GitHub release; the release triggers Deploy, which uploads the AAB with fastlane to the chosen
track. Details are in [RELEASE.md](../RELEASE.md).

## Consequences

- Nobody edits `versionCode` or `versionName` by hand.
- Signing keys, `google-services.json` and the Play service account live only in GitHub secrets
  and local ignored files.
- Builds from branches other than `main` must be prereleases and can never go to the production
  track.

## Related rules

`DEV-10`, `DEV-51`, `DEV-58`, `DEV-70`.
