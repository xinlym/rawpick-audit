# RawPick v2.2.0

**简体中文** · [English](README.en.md) · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md)

RawPick 按你选出的 JPEG 文件名查找 RAW 原片，遇到多张存储卡重复使用同一编号时，会列出所有候选，方便你逐一核对。

## 下载

| 平台 | 下载文件 | 打开方式 |
| --- | --- | --- |
| Windows x64 | [RawPick-Windows-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Windows-x64.zip) | 完整解压后双击 `RawPick.exe`。 |
| macOS 12 及以上 · Apple 芯片 | [RawPick-macOS-arm64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-arm64.zip) | 解压后打开 `RawPick.app`。 |
| macOS 12 及以上 · Intel | [RawPick-macOS-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-x64.zip) | 解压后打开 `RawPick.app`。 |
| Android 8.0 及以上 | [RawPick-Android.apk](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Android.apk) | 打开 APK，按系统提示安装。 |
| SHA-256 校验值 | [SHA256SUMS](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/SHA256SUMS) | 按文件名找到对应条目，核对下载文件的 SHA-256 值。 |

<p align="center">
  <img src="docs/screens/zh-CN/desktop.png" width="800" alt="原片核对桌面版启动页，左侧等候选择 JPEG 和 RAW 文件夹，右侧尚无核对结果">
</p>
<p align="center">
  <img src="docs/screens/zh-CN/android.png" width="260" alt="原片核对安卓版启动页，两个文件夹均未选择，统计为零">
</p>

桌面版自带运行环境，请将启动程序、`RawPick.jar` 和 `runtime` 保留在同一目录。桌面版没有商业代码签名，macOS 版也未经 Apple 公证。如果 Windows 或 macOS 提示发布者未知或阻止启动，请先核实下载来源和校验值，不要关闭系统安全保护。

## 核对选片

1. 在「选片 · JPEG」一栏选择存放已选 JPEG 的文件夹。
2. 在「原片 · RAW」一栏选择包含各张存储卡原片的上级文件夹。两边的子文件夹都会一起检查。
3. 点击「开始核对」，完成后切换「全部」「缺失」「重名」查看结果。筛选只改变列表，统计和比例条始终覆盖全部选片。重新选择文件夹会清空上次结果。

桌面版左侧选文件夹，右侧看结果。将鼠标悬停在文件夹名上可查看完整路径。安卓版点按文件夹名可展开路径或文档 ID。

<p align="center">
  <img src="docs/screens/zh-CN/step-1.png" width="760" alt="三张 JPEG 的核对结果分别为匹配、缺失和重名">
  <br>
  <em>在「全部」中查看三张 JPEG 的核对结果。</em>
</p>

<p align="center">
  <img src="docs/screens/zh-CN/step-2.png" width="760" alt="筛选后只剩 IMG_0043.JPG，卡 A 和卡 B 上各有一个 IMG_0043.CR3">
  <br>
  <em>切换到「重名」，对照两张卡上 IMG_0043.CR3 的路径。</em>
</p>

### 三张选片的核对示例

假设选片和原片分别放在 `picks` 和 `archive` 中。下表的路径分别从这两个文件夹算起。

| 选片 | RAW 候选 | 核对结果 |
| --- | --- | --- |
| `trip/A.JPG` | `day/a.NEF` | **匹配**，忽略大小写后只有一个候选。 |
| `trip/B.jpeg` | 无 | **缺失**，找不到扩展名受支持的同名 RAW。 |
| `trip/C.jpg` | `day/C.cr3`、`old/day/C.cr3`、`old/night/C.cr3` | **重名**，请逐一核对三条路径。 |

预期统计为 **总计 3，匹配 1，缺失 1，重名 1**。每个 JPEG 单独计数，同名选片也不合并。每张选片下的候选路径只显示一次，由你决定用哪一张。

从路径末尾往前看，加粗部分刚好能把这条路径和其他候选区分开。例中 `old/day/C.cr3` 也以 `day/C.cr3` 结尾，所以较短的路径显示为 `./day/C.cr3`。开头的 `./` 表示从原片归档的根目录算起。

## 常见问题

**只有一个候选，就一定是同一张照片吗？**

不一定。不同相机可能重复使用同一编号。RawPick 只核对文件名，不打开照片，不验证文件格式、读取 EXIF 或比较画面。使用原片前请自行确认。

**明明有原片，为什么显示「缺失」？**

请检查所选目录是否包含对应存储卡的文件，以及原片扩展名是否受支持。核对时只去掉最后一个扩展名，`A.edit.jpg` 能匹配 `A.edit.NEF`，不能匹配 `A.NEF`。如果选片目录及其子目录中没有 `.jpg` 或 `.jpeg` 文件，请重选文件夹。

**安卓上无法选择文件夹，或提示读取不完整怎么办？**

请用系统文件夹选择器选取本机的具体子文件夹。Android 11 起，系统可能限制选择存储根目录、下载根目录、`Android/data` 和 `Android/obb`。应用只能核对系统文件提供方实际列出的项目。尚未加载完成时，请稍后重试。访问权限失效时，请重新选择文件夹。

**如何切换语言？**

首次启动跟随系统，系统语言不受支持时使用英语。可在菜单中切换英语、简体中文、繁体中文和日语。切换立即生效，保留当前结果，下次启动沿用所选语言。选择「跟随系统」即可恢复自动选择。系统对话框可能仍使用系统语言。

## 数据与隐私

RawPick 不复制、移动或修改照片。安卓版通过系统选择器取得所选文件夹的读取权限，不申请网络或存储权限。语言偏好保存在本机。截图和终端输出可能包含私人文件名或路径，分享前请检查。

扫描不会创建目录快照，完成前请勿改动两边的文件夹。桌面版跳过目录内的符号链接，输入路径的每一级都必须是实际目录。安卓版按文档 ID 遍历，发现循环或读取不完整时不生成报告。

## Python 命令行版

原命令行版使用英文输出，只依赖 Python 3.9 及以上版本的标准库。请在仓库根目录运行，将 `PICKS` 换成 JPEG 选片目录，`ARCHIVE` 换成 RAW 归档目录，顺序如下。

```bash
python3 -B rawpick.py PICKS ARCHIVE
```

| 退出码 | 含义 |
| --- | --- |
| `0` | 每张选片都恰好有一个候选（`unique`）。 |
| `1` | 至少一张选片没有候选（`missing`）或有多个候选（`ambiguous`），需要人工复核。 |
| `2` | 参数或目录无效、扫描出错，或没有 JPEG 选片。错误写入标准错误，不输出部分报告。 |

### 匹配和输出规则

- 递归扫描两个目录，选片接受 `.jpg` 和 `.jpeg`。仅去掉最后一个扩展名，用 `casefold()` 分别对扩展名和文件主名做不区分大小写的比较，不做 Unicode 规范化。
- `rawpick.py` 中的 `RAW` 支持以下扩展名，列表省略开头的点号。

  `3fr`、`arw`、`cr2`、`cr3`、`crw`、`dng`、`erf`、`fff`、`iiq`、`kdc`、`mef`、`mos`、`mrw`、`nef`、`nrw`、`orf`、`pef`、`raf`、`raw`、`rw2`、`rwl`、`sr2`、`srf`、`srw`、`x3f`。

- 选片和候选分别按相对路径排序，保留大小写，分隔符统一为 `/`。同名选片不合并。重名时，方括号内从文件名开始逐级加上父目录，按原始大小写取足以区分各候选的最短路径末尾。
- 目录中的符号链接会被跳过，输入路径中包含符号链接则报错。命令行版同样只核对文件名，扫描时请勿改动目录。输出供人阅读，文件名中的换行等控制字符不会转义。

<details>
<summary>用空文件复现示例并运行 Python 测试</summary>

在仓库根目录用 Bash 执行。示例在当前目录创建临时文件夹，结束后自动清理。最后一行由示例脚本打印，表示核对命令的退出码。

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

上面三张选片的预期输出如下。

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

运行 `python3 -B -m unittest -v` 执行测试。测试使用临时目录和空文件，系统需支持并允许创建符号链接。

</details>

## 从源码构建和测试

`shared/` 中的共享引擎使用 Java 8 标准库，按 Unicode 码点进行大小写折叠，不做规范化。较新字符的大小写映射可能随运行环境支持的 Unicode 版本而异。

<details>
<summary>桌面版 JAR 和测试</summary>

在仓库根目录使用 Bash 和 JDK 8 或更高版本，从空的构建目录开始。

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

用 `java -jar build/RawPick.jar` 启动。已有图形桌面时可去掉 `xvfb-run -a`。Windows 类路径分隔符用分号（`;`）。Linux 请安装支持中日韩文字的字体。

界面测试用空文件和真实的文件夹选择框，检查语言切换、统计、筛选、重选文件夹和错误恢复。只有指定输出路径时才会保存英文界面截图。

</details>

<details>
<summary>Windows 和 macOS 启动程序</summary>

启动程序只用 Go 标准库，按架构分别构建。

```bash
CGO_ENABLED=0 GOOS=windows GOARCH=amd64 go build -ldflags="-H windowsgui" -o build/RawPick.exe launcher.go
for arch in arm64 amd64; do
  CGO_ENABLED=0 GOOS=darwin GOARCH="$arch" go build -o "build/$arch/RawPick" launcher.go
done
```

- Windows 将 `RawPick.exe`、`RawPick.jar` 和 `runtime` 放在同一目录。
- macOS 按架构分别打包，将 `RawPick`、`RawPick.jar` 和 `runtime` 放入 `RawPick.app/Contents/MacOS`。把 `desktop/Info.plist` 复制到 `RawPick.app/Contents/Info.plist`，其中指定的启动程序为 `RawPick`。

</details>

<details>
<summary>安卓安装包，无需 Gradle 或 AndroidX</summary>

设置 `ANDROID_HOME`，使用 JDK 17、Android SDK Platform 35 和 Build Tools 35.0.0，按本机安装位置调整工具路径。以下命令生成未签名的 APK。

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

请另行签名并验证。发布前在屏幕宽度为 320 dp 的设备上检查文件夹选择、四种语言、长路径、筛选和重新授权。

</details>

### 运行环境与许可证

桌面版随包提供 Eclipse Temurin JRE 17.0.21.1+2。许可证位于 Windows 的 `runtime/legal` 和 macOS 的 `runtime/Contents/Home/legal`。[下载对应的 Temurin 源码](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz)。

源码仓库不含预编译的启动程序、运行环境二进制文件、应用安装包或签名材料。本版本未单独提供 RawPick 项目的许可证文件。

**AI 辅助说明**　OpenAI Codex 参与了源码、测试和文档的编写。

## 自愿打赏

<p align="center">
  <img src="docs/support.png" width="480" alt="通过微信支付或支付宝自愿打赏">
  <br>
  <a href="https://paypal.me/xinlym">通过 PayPal 自愿打赏</a>
</p>
