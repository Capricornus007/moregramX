# moregramX (MGX)

[![Android CI](https://github.com/Capricornus007/moregramX/actions/workflows/build.yml/badge.svg)](https://github.com/Capricornus007/moregramX/actions/workflows/build.yml)
[![Java Compile Check](https://github.com/Capricornus007/moregramX/actions/workflows/java-check.yml/badge.svg)](https://github.com/Capricornus007/moregramX/actions/workflows/java-check.yml)
[![License: GPLv3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)

moregramX is an independent Telegram client for Android based on
[Telegram X](https://github.com/TGX-Android/Telegram-X) and
[TDLib](https://github.com/tdlib/td). It combines Telegram X with selected
features and fixes from [moeGramX](https://github.com/moeCrafters/moeGramX),
[reX](https://github.com/logopek/reX), and this repository's own work.

The current application version is **1833**, based on Telegram X **1819**.

> This is an unofficial project. It is not affiliated with, maintained by, or
> endorsed by Telegram, Telegram X, moeGramX, or reX.

## Highlights

### reX integration

- Forum-topic layouts, saved forum style, topic icons, per-topic
  notifications, and forum stability fixes.
- Quote or reply to a message in another chat.
- Profile channel, profile audio/music, and profile-note support.
- Configurable reX settings and input-panel buttons.
- Additional topic, reaction, and attachment-button controls.
- On-device voice-message transcription using
  [whisper.cpp](https://github.com/ggml-org/whisper.cpp), with model selection
  and download, automatic language detection, local transcription cache,
  copyable results, and no mandatory cloud transcription service.
- Simplified Chinese, Traditional Chinese, and Japanese resources for the reX
  transcription interface.

#### Whisper model recommendations

Models are downloaded on demand and are not bundled in the APK. The picker
includes 33 of the 34 `ggml-*.bin` files listed by the official whisper.cpp
download script, covering multilingual, English-only, Q5/Q8, large-v3, and
large-v3-turbo variants. The one exception is `small.en-tdrz`: its official
download source is a third-party repository (akashmjn/tinydiarize-whisper.cpp)
rather than ggerganov/whisper.cpp, so it cannot be served through the URL
template this picker uses. Names ending in `.en` recognize English
only. Quantized Q5/Q8 models use less storage and memory and are generally the
better choice on a phone.

The current Android build runs Whisper primarily through CPU/NEON. It does not
automatically use a phone's advertised NPU TOPS, so sustained big-core CPU
performance, cooling, and available RAM matter more than the marketing AI
number.

| Android processor class | Recommended model | Notes |
| --- | --- | --- |
| Current entry-level (Snapdragon 4 Gen 2, 6 Gen 1; Dimensity 6100+/6300; comparable Exynos/Unisoc) | `tiny-q5_1` or `tiny-q8_0` | Lowest memory and heat. Use full `tiny` only if the extra latency is acceptable. |
| Current mainstream (Snapdragon 6 Gen 3, 7s Gen 2/3; Dimensity 7300/7400/8300 class) | `tiny`, `base-q5_1` | `base-q5_1` is the accuracy-oriented choice; `tiny` is better for long recordings. |
| Upper-mid-range and older flagships (Snapdragon 7+ Gen 3/7+ Gen 4, 8s Gen 3/4, 855–870; Dimensity 8400/9000 class) | `base-q5_1`, `base-q8_0`, or `base` | Best general multilingual tier. `small-q5_1` is optional for short, difficult audio but will be much slower. |
| Current flagships (Snapdragon 8 Gen 3, 8 Elite/8 Elite Gen 5; Dimensity 9300/9400/9500 class) | `base`, `small-q5_1`, or `small-q8_0` | Prefer `base` for routine use. Try quantized `small` when accuracy matters more than latency and heat. |
| High-memory tablets, Android PCs, or actively cooled devices | `small`, `medium-q5_0`, or larger | `medium` and `large` remain workstation-class choices; Android may terminate them despite a flagship processor. |

For Chinese and other non-English speech, do not select an `.en` model. On a
Snapdragon 870, start with `base-q5_1`; switch to `tiny` for faster processing,
or to `base-q8_0` when a modest speed and memory cost is acceptable. `small`
and larger models are exposed for capable devices, but are not recommended as
phone defaults. A model being downloadable does not guarantee that a device
has enough RAM to load it.

Whisper runs entirely on-device and does not use Telegram's cloud speech
recognition trial, so Telegram server retry quotas do not apply. Model download
network timeouts are separate from transcription time. Native text returned by
whisper.cpp is validated before crossing JNI so a malformed or truncated UTF-8
token cannot abort the Android process.
* git with LFS: `# apt install git git-lfs`
* Run `$ git lfs install` if you just installed `git-lfs`
* JDK: `# apt install openjdk-25-jdk`
* rustup, and gcc to link build scripts of Rust: `# apt install rustup gcc`, then Rust of `version.rust` of `version.properties` with targets of Android: `$ scripts/setup-rust.sh`, which prints `rust.dir` for `local.properties`. Run it again after a change of `version.rust`
* If multiple JDK versions are installed:<br/>`# update-java-alternatives --list`<br/>`# update-java-alternatives --set java-1.25.0-openjdk-amd64` (or other compatible version)


### moeGramX-derived features

- Detailed message and media information: sender/chat IDs, data center, MIME
  type, file path, dimensions, duration, bitrate, and file size.
- Optional user ID/username display in place of a phone number, plus mutual
  contact and chat data-center information.
- Personal/profile channel selection and privacy controls.
- Hide reactions, unread counters, selected chat controls, input-panel
  buttons, the bottom bar, or the main chat-list section.
- High-resolution photo sending, square avatars, drawer blur/darkening, and
  further interface customization.
- Remembered message options and send-silently-by-default.
- Reduced typing-status leakage when choosing stickers.
- Save or copy photos and documents, save audio/video notes, download
  stickers, and retain FLAC cover art.

### Telegram X and repository work

- Synced with Telegram X main commit 548b94ed (version 1819).
- Current TDLib/media/build updates, baseline profiles, and signing support.
- CI produces a latestArm64Release APK and publishes the rolling latest
  prerelease when signing secrets are available.
- A separate Java check covers the latest ARM64 variant.

## Integration provenance

These are the upstream points inspected for this README. Included means the
reference is an ancestor of this repository's main; feature-equivalent means
the feature was integrated through separate commits and later compatibility
fixes.

| Source | Reference | Status |
| --- | --- | --- |
| Telegram X | 548b94ed, version 1819 | Included baseline |
| moeGramX moe | fda7f8bc | Included with later fixes |
| reX main | 4ac597ca | Included |
| reX musicProfile | 308d6220 | Included |
| reX split-forums | e6d439d3 | Included |
| reX split-quote | 3515c7ba | Included |
| reX topics | 16c7399f | Included |
| reX whisper | cbfa5bd9 | Included |
| reX split-music-profile | c1036cb4 | Feature-equivalent integration |
| reX split-notes | f54f712e | Feature-equivalent integration |

Notable local integration commits:

- 47a34d7e: fixes after the reX multi-branch merge.
- 5612169e: restored push configuration and repaired reX defects.
- 48cce072: local Whisper voice-message transcription.
- f8a8fd0a: profile-channel support.
- 7b5268b1: profile-note support.
- 33d6261e: Telegram X and moeGramX synchronization.
- 74ac4c50: Telegram X 1805 synchronization while preserving fork changes.
- 548b94ed merge: Telegram X 1819 synchronization; ABI flavors kept, legacy SDK flavors removed.
<details>
<summary>Reference of commands for building and maintenance</summary>

`-Pabi` limits native libraries to given ABIs, separated by commas: `arm64`, `arm32`, `x64` or `x86`. Without it, all ABIs are built. `Latest` in task names can be replaced with another flavor.


## Download

APK files are published in the rolling
[Latest Release](https://github.com/Capricornus007/moregramX/releases/tag/latest)
and as artifacts of successful [Android CI runs](https://github.com/Capricornus007/moregramX/actions/workflows/build.yml).
Only install builds from a source and signing key you trust. A build signed
with another key cannot update an existing installation.

## Building

### Requirements

- Linux or macOS; Windows users should use WSL.
- Git with Git LFS.
- JDK 27.
- Android SDK/NDK components selected by scripts/setup.sh.
- At least 6 GB of free disk space and 4 GB of RAM.
- Repository must be fetched via `git` (the picker above also relies on Git LFS).
- **JDK** or [Android Studio](https://developer.android.com/studio/) with a compatible bundled JDK.
- At least **8 GB** of RAM, and at least **7.32 GB** of free disk space when cloning with
  `--shallow-submodules --depth=1`; generated build files need roughly **2–5x** that again.

Per-OS setup (upstream tgx instructions, folded in on 2026-10-04):

* macOS — [Homebrew](https://brew.sh): `brew install git git-lfs && git lfs install`, `brew install openjdk@25`
* Debian/Ubuntu — `apt install git git-lfs`, then `git lfs install`; `apt install openjdk-25-jdk`.
  With several JDKs installed: `update-java-alternatives --list` and
  `update-java-alternatives --set java-1.25.0-openjdk-amd64` (or another compatible version).
* Windows (**MSYS2**, UCRT64 environment) — `pacman -Syu`, then
  `pacman -S --needed git mingw-w64-ucrt-x86_64-git-lfs perl make diffutils`, `git lfs install`,
  `git config --global core.longpaths true`, clone the repository, and set `msys2.dir` in
  `local.properties` after cloning.

Clone all submodules:

~~~sh
git clone --recursive https://github.com/Capricornus007/moregramX.git
cd moregramX
git lfs install
~~~

If submodules were omitted:

~~~sh
git submodule update --init --recursive
~~~

Run project setup:

~~~sh
./scripts/setup.sh
~~~

Build the CI release variant without retaining a Gradle daemon:

~~~sh
./gradlew :app:assembleLatestArm64Release \
  --stacktrace --no-daemon --max-workers=2 --no-build-cache
~~~

Fast Java compatibility check:

~~~sh
./gradlew :app:compileLatestArm64DebugJavaWithJavac \
  --stacktrace --no-daemon --max-workers=2 --no-build-cache
~~~

### Tests

tgx/main aa687c67c brought in upstream's test infrastructure: `tests/core`,
`tests/ui`, `tests/benchmark`, `tests:microbenchmark` and `tests:baseline-profile`
modules, unit tests under `tests/unit`, integration tests under `tests/integration`,
plus `checkMinSdk` / `saveCheckResults` / `describeCheckResults` Gradle tasks. See
[tests/README.md](tests/README.md) for the reference of commands.

Three upstream-only assumptions do not hold here:
Builds of tlottie for `arm64-v8a` are optimized by the profile of its drawing, `app/jni/tlottie/arm64-v8a.profdata`, and in flavors with branch protection by `arm64-v8a-protected.profdata`, made for the host that builds releases. After updates of tlottie or Rust, builds warn that it doesn't match, and it's made again from animated stickers and emoji on a device of the ABI.


- This fork builds a single `latest` SDK flavor (no `legacy`, `lollipop` or
  `marshmallow` flavors, no `-PuseLegacyNdk`), so those commands must drop the flags.
- App variants carry a second ABI flavor, so a task is named
  `latest<Abi><BuildType>` (for example `:app:emulatorLatestArm64DebugAndroidTest`,
  not `:app:emulatorLatestDebugAndroidTest`). Baseline profile consumption stays
  behind `-PgenerateBaselineProfile` and targets `latestLabRelease` (the `lab` flavor
  is the only variant that carries all four ABIs).
- The test modules themselves declare only the `SDK` dimension, so a device task
  cannot pick one of `:app`'s six ABI variants: `./gradlew -m :app:generateBaselineProfile
  -PgenerateBaselineProfile=true -Pabi=arm64,x64` fails while resolving
  `:tests:baseline-profile:latestNonMinifiedReleaseTestedApks` ("cannot choose between
  latestArm32NonMinifiedReleaseRuntimeElements, latestArm64..., latestLab...").
  Generation and on-device checks are therefore not usable in this fork yet; the
  main build and `checkMinSdk` / unit-test configuration are unaffected (verified by
  dry run). Adding the `ABI` dimension to `tests/*/build.gradle.kts`, or a
  `matchingFallbacks` for it in `AppTests.configureAppTests`, is the remaining work.

### SDK flavors

| Flavor | Android API range |
| --- | --- |
| latest | 24 and newer (33 in practice; the NDK floor sets the real minimum) |

### ABI flavors

arm64, arm32, x64, x86, universal, and lab are available. The primary CI
release is latestArm64.

### Signing

Local release signing uses the keystore properties expected by the build
scripts. Never commit a keystore, passwords, API hashes, Firebase
configuration belonging to another application, or other secrets.

## Updating upstreams

The conventional remotes are:

- tgx: official Telegram X main.
- moegramx: moeGramX moe.
- rex: reX and its feature branches.
- origin: this repository.

Because this project combines several long-lived forks, upstream changes must
be reviewed deliberately. Build variants, resources, TDLib APIs, native
dependencies, translations, and existing fork behavior all require checking.

## Contributing

Bug reports and focused pull requests are welcome. Include the exact version
and APK flavor, Android version and device, reproducible steps, and sanitized
logs. Before submitting code, run the Java check and ARM64 release build above.

Upstream's contributor documents are kept and apply to this fork as well:
[code style](docs/CODE_STYLE.md), [guide](docs/GUIDE.md) and
[pull request template](docs/PULL_REQUEST_TEMPLATE.md).

## Credits and license

- [Telegram X](https://github.com/TGX-Android/Telegram-X)
- [TDLib](https://github.com/tdlib/td)
- [moeGramX](https://github.com/moeCrafters/moeGramX)
- [reX](https://github.com/logopek/reX)
- [whisper.cpp](https://github.com/ggml-org/whisper.cpp)

moregramX is distributed under the
[GNU General Public License v3.0](LICENSE). See docs/THIRDPARTY.md and the
individual dependency license files for third-party terms.
