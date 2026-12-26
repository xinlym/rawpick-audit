# RawPick v2.2.0

[简体中文](README.md) · **English** · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md)

RawPick finds RAW originals by matching the filenames of your selected JPEGs and lists every candidate when different memory cards reuse a file number.

## Download

| Platform | File | How to open |
| --- | --- | --- |
| Windows x64 | [RawPick-Windows-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Windows-x64.zip) | Extract the entire ZIP and double-click `RawPick.exe`. |
| macOS 12+ · Apple Silicon | [RawPick-macOS-arm64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-arm64.zip) | Unzip and open `RawPick.app`. |
| macOS 12+ · Intel | [RawPick-macOS-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-x64.zip) | Unzip and open `RawPick.app`. |
| Android 8.0+ | [RawPick-Android.apk](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Android.apk) | Open the APK and follow the installer prompts. |
| SHA-256 checksums | [SHA256SUMS](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/SHA256SUMS) | Compare your download’s SHA-256 hash with the entry for its filename. |

<p align="center">
  <img src="docs/desktop.png" width="800" alt="RawPick on desktop with folder selection on the left and match results on the right">
</p>
<p align="center">
  <img src="docs/android.png" width="260" alt="RawPick on Android showing the selected folders, totals and candidate paths">
</p>

Keep the desktop launcher, `RawPick.jar` and the bundled `runtime` together. The desktop builds have no commercial code signature, and Apple has not notarized the Mac app. If Windows or macOS warns about the publisher or blocks the app, check the download source and checksum before proceeding. Keep system protections enabled.

## Check your picks

1. Under **JPEG picks**, choose the folder containing the JPEGs you selected.
2. Under **RAW archive**, choose the parent folder that contains the originals from all relevant cards. RawPick searches both folders and their subfolders.
3. Select **Check files**. Use **All**, **Missing** or **Multiple** to filter the list. The totals and proportion bar always cover all picks. Choosing a folder again clears the previous results.

On desktop, choose folders on the left and review results on the right. Hover over a folder name to see its full path. On Android, tap the name to expand the path or document ID.

<p align="center">
  <img src="docs/step-1.png" width="760" alt="Simplified Chinese interface showing three JPEGs with one match, one missing file and one filename with multiple matches">
  <br>
  <em>Check all three JPEGs in the All view (Simplified Chinese interface).</em>
</p>

<p align="center">
  <img src="docs/step-2.png" width="760" alt="Simplified Chinese interface showing only IMG_0043.JPG and its RAW candidates on Card A and Card B">
  <br>
  <em>Select Multiple to compare the two RAW paths on Card A and Card B (Simplified Chinese interface).</em>
</p>

### Example with three picks

Suppose you chose `picks` and `archive`. The paths below are relative to those folders.

| JPEG pick | RAW candidates | Result |
| --- | --- | --- |
| `trip/A.JPG` | `day/a.NEF` | **Matched** — one candidate, ignoring case. |
| `trip/B.jpeg` | None | **Missing** — no supported RAW with that name. |
| `trip/C.jpg` | `day/C.cr3`, `old/day/C.cr3`, `old/night/C.cr3` | **Multiple** — review all three paths. |

The totals are **3 picks, 1 with a single match, 1 missing and 1 with multiple matches**. Each JPEG counts separately, even if another pick has the same name. RawPick shows each candidate once per pick and leaves the choice to you.

The bold part of each path is the shortest ending that distinguishes it from the other candidates. Here, `old/day/C.cr3` also ends in `day/C.cr3`, so RawPick displays the shorter path as `./day/C.cr3`. The `./` marks the archive root.

## Frequently asked questions

**Does a single match prove it’s the same photo?**

No. Cameras can reuse numbers. RawPick checks filenames only. It does not open images, validate formats, read EXIF or compare image content. Check the original yourself before using it.

**Why is a file missing?**

Check that the archive includes the right card and that the extension is supported. Only the last extension is removed. For example, `A.edit.jpg` matches `A.edit.NEF` but won’t match `A.NEF`. If there are no `.jpg` or `.jpeg` files in the picks folder or its subfolders, choose another folder.

**Why can’t I select or finish reading an Android folder?**

Choose a local subfolder in the system picker. Android 11 and later may restrict storage roots, the Downloads root, `Android/data` and `Android/obb`. RawPick can check only entries the document provider lists. If loading is incomplete, wait and retry. If access expires, select the folder again.

**How do I change the language?**

On first launch, RawPick follows the system language and falls back to English. The menu offers English, Simplified Chinese, Traditional Chinese and Japanese. Changes take effect immediately, preserve results and are remembered for the next launch. Choose **System default** to follow the system again. System dialogs may use their own language.

## Data and privacy

RawPick never copies, moves or modifies your photos. Android requests read access to the folders you choose through the system picker and declares no network or storage permissions. The app saves your language preference locally. Check screenshots and terminal output for private filenames and paths before sharing them.

A scan is not a snapshot. Leave both folders unchanged until it finishes. The desktop app skips symbolic links and requires real folders throughout each input path. Android traverses document IDs and withholds the report if it detects a cycle or incomplete scan.

## Python command line

The original CLI prints in English and uses only the Python 3.9+ standard library. From the repository root, replace `PICKS` with the JPEG folder and `ARCHIVE` with the RAW folder, in that order.

```bash
python3 -B rawpick.py PICKS ARCHIVE
```

| Exit code | Meaning |
| --- | --- |
| `0` | Every pick has exactly one candidate (`unique`). |
| `1` | At least one pick has no candidate (`missing`) or several (`ambiguous`). Review the report. |
| `2` | Invalid arguments or directories, a scan error, or no JPEG picks. Errors go to standard error. No partial report is printed. |

### Matching and output

- Both folder trees are searched recursively. The CLI accepts `.jpg` and `.jpeg` picks. It uses `casefold()` for extensions and for names after removing only the last extension. It performs no Unicode normalization.
- The `RAW` set in `rawpick.py` accepts these extensions, listed below without the leading dot.

  `3fr`, `arw`, `cr2`, `cr3`, `crw`, `dng`, `erf`, `fff`, `iiq`, `kdc`, `mef`, `mos`, `mrw`, `nef`, `nrw`, `orf`, `pef`, `raf`, `raw`, `rw2`, `rwl`, `sr2`, `srf`, `srw`, `x3f`.
- Picks and candidates are sorted separately by relative path, preserving case and using `/` as the separator. Picks with the same stem remain separate. For multiple matches, the brackets show the shortest distinguishing suffix, comparing case exactly and adding parent folders as needed.
- Symbolic links inside either tree are skipped. A symbolic link anywhere in an input path causes an error. The CLI also checks filenames only. Leave the folders unchanged during the scan. Output is for people to read. Control characters such as newlines in filenames are printed unescaped.

<details>
<summary>Reproduce the example with empty files and run the Python tests</summary>

Run this Bash example from the repository root. It creates a temporary folder there and cleans it up automatically. The wrapper prints the CLI exit code on the last line.

```bash
python3 -B - <<'PY'
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory

with TemporaryDirectory(dir='.') as tmp:
    picks, archive = Path(tmp) / 'picks', Path(tmp) / 'archive'
    for path in (picks / 'trip/A.JPG', picks / 'trip/B.jpeg', picks / 'trip/C.jpg',
                 archive / 'day/a.NEF', archive / 'day/C.cr3',
                 archive / 'old/day/C.cr3', archive / 'old/night/C.cr3'):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.touch()
    result = run(['python3', '-B', 'rawpick.py', picks, archive])
    print('exit:', result.returncode)
PY
```

The three picks above produce the following expected output.

```text
unique trip/A.JPG -> day/a.NEF
missing trip/B.jpeg
ambiguous trip/C.jpg
  day/C.cr3 [./day/C.cr3]
  old/day/C.cr3 [old/day/C.cr3]
  old/night/C.cr3 [night/C.cr3]
summary total=3 unique=1 missing=1 ambiguous=1
exit: 1
```

Run the tests with `python3 -B -m unittest -v`. They use temporary directories and empty files and require permission to create symbolic links.

</details>

## Build and test from source

The shared engine in `shared/` uses the Java 8 standard library. It folds case by Unicode code point without normalization. Case mappings for newer characters can vary with the runtime’s Unicode version.

<details>
<summary>Desktop JAR and tests</summary>

Use Bash and JDK 8 or later from the repository root. Start with an empty build directory.

```bash
mkdir -p build/classes build/tests
javac -encoding UTF-8 -source 8 -target 8 -d build/classes shared/*.java desktop/*.java
jar cfe build/RawPick.jar DesktopApp -C build/classes .
javac -encoding UTF-8 -source 8 -target 8 -cp build/classes -d build/tests tests/*.java
CP=build/classes:build/tests
java -cp "$CP" AuditTest
java -cp "$CP" LanguageTest
java -cp "$CP" LocalTest
xvfb-run -a java -cp "$CP" DesktopTest build/desktop.png
```

Run the app with `java -jar build/RawPick.jar`. On a graphical desktop, omit `xvfb-run -a`. Windows uses `;` as the classpath separator. Install a CJK font on Linux.

The UI test uses empty files and the actual folder picker to check language changes, totals, filters, folder reselection and error recovery. It saves an English screenshot only when given an output path.

</details>

<details>
<summary>Windows and macOS launchers</summary>

The launcher uses only the Go standard library. Build each architecture separately.

```bash
CGO_ENABLED=0 GOOS=windows GOARCH=amd64 go build -ldflags="-H windowsgui" -o build/RawPick.exe launcher.go
for arch in arm64 amd64; do
  CGO_ENABLED=0 GOOS=darwin GOARCH="$arch" go build -o "build/$arch/RawPick" launcher.go
done
```

- On Windows, place `RawPick.exe`, `RawPick.jar` and `runtime` in the same directory.
- For each Mac architecture, put `RawPick`, `RawPick.jar` and `runtime` in `RawPick.app/Contents/MacOS`. Copy `desktop/Info.plist` to `RawPick.app/Contents/Info.plist`. It names `RawPick` as the executable.

</details>

<details>
<summary>Android APK without Gradle or AndroidX</summary>

Set `ANDROID_HOME` and use JDK 17, Android SDK Platform 35 and Build Tools 35.0.0. Adjust the tool paths to your installation. These commands produce an unsigned APK.

```bash
BT="$ANDROID_HOME/build-tools/35.0.0"
API="$ANDROID_HOME/platforms/android-35/android.jar"
mkdir -p build/android build/dex
"$BT/aapt2" compile --dir android/res -o build/res.zip
"$BT/aapt2" link -I "$API" --manifest android/AndroidManifest.xml -o build/base.apk build/res.zip
javac -encoding UTF-8 --release 8 -cp "$API" -d build/android shared/*.java android/*.java
jar cf build/android.jar -C build/android .
"$BT/d8" --min-api 26 --lib "$API" --output build/dex build/android.jar
zip -j build/base.apk build/dex/classes.dex
"$BT/zipalign" -f 4 build/base.apk build/RawPick-unsigned.apk
```

Sign and verify the APK separately. Before release, check folder selection, all four languages, long paths, filters and renewed folder access on a device with a screen width of 320 dp.

</details>

### Runtime and licenses

The desktop packages include Eclipse Temurin JRE 17.0.21.1+2. License files are in `runtime/legal` on Windows and `runtime/Contents/Home/legal` on macOS. [Download the corresponding Temurin source code](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz).

The source tree contains no prebuilt launchers, runtime binaries, app packages or signing materials. This release has no separate license file for RawPick itself.

**AI disclosure** — OpenAI Codex assisted with the source code, tests and documentation.

## Optional support

<p align="center">
  <img src="docs/support.png" width="480" alt="Optional contributions via WeChat Pay or Alipay">
  <br>
  <a href="https://paypal.me/xinlym">Support RawPick via PayPal</a>
</p>
