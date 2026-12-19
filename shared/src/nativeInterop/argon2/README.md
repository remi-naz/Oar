# Argon2 reference implementation (vendored)

The reference C implementation of Argon2 from https://github.com/P-H-C/phc-winner-argon2, release
`20190702` (commit `62358ba2123abd17fccf2a108a301d4b52c01a7c`), copied unchanged. Licence: CC0 1.0
or Apache 2.0, at your choice (see `LICENSE`).

Only the portable build is kept: `ref.c` (not the SSE `opt.c`), without the command-line tool,
benchmarks or tests. `shared/src/nativeInterop/cinterop/argon2.def` compiles it into the iOS
framework with `ARGON2_NO_THREADS`, which computes the lanes one after another and gives the same
output as the threaded build.

It gives iOS the same Argon2id hashes and keys as Android's argon2kt, which wraps this same code.
The golden vectors in `shared/src/commonTest/.../BackupGoldenVectors.kt` pin that. Do not edit these
files; to update, replace them from a new upstream release and re-run the iOS tests.
