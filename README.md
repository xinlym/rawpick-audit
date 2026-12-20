# RawPick · 原片核对 v2.2.0

Find the RAW originals for your JPEG picks. When memory cards reuse file numbers, RawPick lists every candidate instead of guessing. It checks names only. It never opens, copies, moves or changes your photos.

多张存储卡上的照片编号重复时，原片核对会列出所有同名 RAW，帮你避免选错原片。只核对文件名，不打开照片，不复制、移动或修改文件。

## Download · 下载与打开

| Platform / 系统 | Download / 下载 | Open / 打开方式 |
| --- | --- | --- |
| Windows x64 | [RawPick-Windows-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Windows-x64.zip) | Extract all, double-click `RawPick.exe` / 完整解压，双击启动 |
| macOS 12+ · Apple Silicon / Apple 芯片 | [RawPick-macOS-arm64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-arm64.zip) | Unzip, open `RawPick.app` / 解压后打开 |
| macOS 12+ · Intel | [RawPick-macOS-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-x64.zip) | Unzip, open `RawPick.app` / 解压后打开 |
| Android 8.0+ / 安卓 8.0 及以上 | [RawPick-Android.apk](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Android.apk) | Follow the installer prompts / 按系统提示安装 |

Keep the bundled runtime with the launcher. The desktop builds have no commercial code signature and the Mac app is not notarized by Apple. If Windows or macOS warns or blocks startup, verify the source. Do not disable system protections.

桌面版随包附带运行环境，请勿单独移走启动程序。没有商业代码签名，macOS 版没有经过 Apple 公证。Windows 或 macOS 可能提示发布者未知或阻止打开，请先核实下载来源，不要关闭系统安全保护。

Eclipse Temurin JRE 17.0.21.1+2 · Licenses / 许可证：Windows `runtime/legal` · macOS `runtime/Contents/Home/legal`。[Source / 下载对应源码](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz)

## Check your picks · 三步核对

1. Choose the folder containing your selected JPEGs under **JPEG picks**.
2. Choose the parent folder of your originals under **RAW archive**. Both folders are scanned recursively.
3. Click **Check files**. Review totals and filter by **All**, **Missing** or **Multiple**. Choosing another folder clears previous results.

**中文操作**

1. 在「选片 · JPEG」一行选择存放已挑选照片的文件夹。
2. 在「原片 · RAW」一行选择原片归档的上级文件夹，会一起检查子文件夹。
3. 点「开始核对」。完成后查看统计，切换「全部 / 缺失 / 重名」。重新选择文件夹会清空上次结果。

**Language:** The first launch follows your system language, falling back to English. Choose English, 简体中文, 繁體中文 or 日本語 from the language menu. Changes are immediate, keep your results and are remembered next time. Choose **System default** to follow the system again. System dialogs may keep their own language.

**语言：** 首次启动跟随系统，未支持的语言使用英文。通过下拉菜单可切换英文、简体中文、繁體中文或日本語。界面即时更新，保留核对结果并记住语言选择。选「跟随系统」可恢复自动选择。系统对话框可能仍使用系统语言。

<p align="center">
  <img src="docs/desktop.png" width="64%" alt="原片核对桌面版截图">
  <img src="docs/android.png" width="32%" alt="原片核对安卓版截图">
</p>

On desktop, choose folders on the left and review results on the right. Hover over a folder for its full path. On Android, tap the folder name to expand the full path or document ID. Counts and the proportion bar cover all picks, even when filtering.

桌面版在左侧选文件夹，右侧查看结果。悬停在文件夹名上可查看完整路径。安卓版点按目录名可展开完整路径或文档 ID。筛选只改变列表，计数和比例条始终统计全部选片。

One match means one candidate by filename, not necessarily the same photo. **Missing** means no supported RAW was found. **Multiple** lists each candidate once, with the shortest distinguishing suffix in bold. `./` anchors a path to the archive root. Avoid changing folders while scanning.

**匹配**表示只有一个同名候选，并不保证画面相同。**缺失**表示找不到支持的同名 RAW。**重名**时不代选，每条候选路径只显示一次，加粗部分是足以区分候选的最短路径末尾，`./` 表示从归档根目录开始。核对期间请不要改动目录。

Android uses the system folder picker and requests no network or storage permissions. Select a local subfolder. Android 11+ may block storage roots, the Downloads root, `Android/data` and `Android/obb`. RawPick can only check entries listed by the file provider. If loading is incomplete or access expires, wait and retry or select the folder again.

安卓使用系统文件夹选择器，不申请网络或存储权限。请选本机可访问的具体子文件夹；安卓 11 起，系统可能禁止选择存储根目录、下载根目录、`Android/data` 和 `Android/obb`。若提示加载不完整或权限失效，请等待加载完成、重新选择或改用本地文件夹。应用只能核对系统文件提供方实际列出的项目。

## Python CLI · 命令行版

The original English CLI is unchanged. Run from the repository root with Python 3.9+ (standard library only). Pass the JPEG folder first, then the RAW archive.

只需 Python 3.9+ 标准库。在项目目录运行，两个参数依次为选片目录和 RAW 归档目录：

```bash
python3 -B rawpick.py PICKS ARCHIVE
```

Both trees are searched recursively. RawPick removes only the last extension and compares stems case-insensitively. See the RAW extension list in `rawpick.py`.

两边都递归扫描。对 `.jpg` 和 `.jpeg` 文件，只去掉最后一个扩展名，再用 `casefold()` 比较文件名；扩展名也不区分大小写。支持 CR2、CR3、NEF、ARW、DNG、RAF、ORF、RW2 等，完整清单见 `rawpick.py` 中的 `RAW`。

| Exit / 退出码 | Meaning / 含义 |
| --- | --- |
| 0 | All picks unique. 每张选片都恰好有一个候选（unique）。 |
| 1 | Review missing or ambiguous picks. 有选片找不到候选（missing）或有多个候选（ambiguous），需人工复核。 |
| 2 | Invalid input, scan error or no picks. No partial report. 参数或目录无效、扫描出错，或没有选片。错误写入标准错误，不输出部分报告。 |

### Try it with empty files · 用空文件试跑

This Bash example creates and cleans up a temporary directory. It prints the CLI exit code on the last line.

在项目目录的 Bash 中执行。示例在当前目录创建临时目录，结束时自动清理。最后一行由示例打印，表示审计命令的退出码。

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

Output / 实测输出：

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

Each pick counts separately. Relative paths are sorted with case preserved. Here, `day/C.cr3` is also a suffix of `old/day/C.cr3`, so the shorter path needs the `./` prefix to distinguish it.

选片和候选分别按各自根目录下的相对路径排序，保留大小写，分隔符统一为 `/`。汇总按选片文件计数，同名选片不合并。

有多个候选时全部列出，不自动选定。方括号内从文件名开始，逐级向前取能区分该候选的最短路径，按原样区分大小写。例中 `day/C.cr3` 也是 `old/day/C.cr3` 的末尾，因此用 `./` 标明前者从归档根目录起算。

### CLI notes and tests · 命令行限制与测试

The CLI skips symlinks and rejects input paths containing them. It does not validate formats, EXIF or image content. Output is human-readable; control characters in names are not escaped. Run `python3 -B -m unittest -v`. Tests use temporary files and require symlink support.

- 仅按文件名匹配，不验证格式、EXIF 或画面。不同相机可能复用编号，唯一候选也不保证是同一张照片。
- 跳过目录内的符号链接；输入路径包含符号链接则报错。扫描不是快照，请勿在扫描时改动目录。
- 输出供人阅读，文件名中的换行等控制字符不会转义。

运行测试：`python3 -B -m unittest -v`。测试使用合成目录和空文件，需支持创建符号链接。

## Development · 开发与构建

The Java 8 engine compares Unicode filenames without normalization. Case mappings for newer characters can vary by runtime. Desktop skips symlinks. Android walks document IDs and rejects cycles or incomplete scans.

共享引擎在 `shared/`，使用 Java 8 标准库。文件名按 Unicode 逐码点折叠比较，不做规范化；极少数新文字的大小写映射取决于运行时 Unicode 版本。桌面跳过符号链接；安卓按文档 ID 遍历，发现循环或读取不完整时不出报告。

### Desktop and tests · 桌面与测试

Use Bash and JDK 8+ in the repository root. Start with a clean build directory.

在仓库根目录用 Bash、JDK 8 或以上版本，使用空的构建目录：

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

Run with `java -jar build/RawPick.jar`. Omit `xvfb-run -a` on a graphical desktop. Windows classpaths use semicolons. The UI test exercises the folder picker, language switching, filters and recovery, and saves an English screenshot if given a path. Use a CJK font on Linux.

有图形桌面可去掉 `xvfb-run -a`；Windows 类路径分隔符用分号。UI 自测用空文件驱动真实目录选择框，检查语言切换、统计、筛选、重选和错误恢复。英文截图只在提供路径时生成，Linux 请安装中文字体。直接运行：`java -jar build/RawPick.jar`。

Build the Go launcher separately per architecture. Place the executable, RawPick.jar and runtime together, inside RawPick.app/Contents/MacOS on Mac. Copy desktop/Info.plist to RawPick.app/Contents/Info.plist.

启动器只用 Go 标准库。Windows 将 EXE、RawPick.jar、runtime 放在同一目录；macOS 将启动器、RawPick.jar、runtime 放在 RawPick.app/Contents/MacOS 下，并在 Info.plist 中指定启动器为 RawPick。两种架构分别打包。

```bash
CGO_ENABLED=0 GOOS=windows GOARCH=amd64 go build -ldflags="-H windowsgui" -o build/RawPick.exe launcher.go
for arch in arm64 amd64; do
  CGO_ENABLED=0 GOOS=darwin GOARCH="$arch" go build -o "build/$arch/RawPick" launcher.go
done
```

### Android · 安卓（无 Gradle 或 AndroidX）

For an unsigned APK, set ANDROID_HOME and use JDK 17, SDK Platform 35 and Build Tools 35.0.0. No Gradle or AndroidX required.

使用 JDK 17、Android SDK Platform 35 和 Build Tools 35.0.0。设置 `ANDROID_HOME`，按本机版本调整工具路径。以下生成未签名包：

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

Sign and verify separately. Test folder selection, each language, long paths, filters and reauthorization at 320dp before release. Runtime binaries and signing materials are not included.

发布前另行签名验证，在 320dp 宽设备上检查目录选择、语言切换、长路径、筛选与重新授权。桌面启动器、运行环境、应用包和签名均由发布者准备，不在源码中内置。

**AI disclosure:** OpenAI Codex assisted with code, tests and documentation.

**AI 编程说明**：OpenAI Codex 参与编写源码、测试与文档。

<p align="center">
  <img src="docs/support.png" width="480" alt="微信或支付宝自愿打赏">
  <br>
  <a href="https://paypal.me/xinlym">Support via PayPal · 自愿打赏</a>
</p>
