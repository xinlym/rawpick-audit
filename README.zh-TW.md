# RawPick v2.2.0

[简体中文](README.md) · [English](README.en.md) · **繁體中文** · [日本語](README.ja.md)

RawPick 會依照你挑出的 JPEG 檔名尋找 RAW 原檔，碰到不同記憶卡的照片編號相同時，會列出所有可能的原檔供你核對。

## 下載

| 適用平台 | 下載檔案 | 開啟方式 |
| --- | --- | --- |
| Windows x64 | [RawPick-Windows-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Windows-x64.zip) | 解壓縮整個檔案後，按兩下 `RawPick.exe`。 |
| macOS 12 以上 · Apple 晶片 | [RawPick-macOS-arm64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-arm64.zip) | 解壓縮後開啟 `RawPick.app`。 |
| macOS 12 以上 · Intel | [RawPick-macOS-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-x64.zip) | 解壓縮後開啟 `RawPick.app`。 |
| Android 8.0 以上 | [RawPick-Android.apk](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Android.apk) | 開啟 APK，依照畫面指示安裝。 |
| SHA-256 檢查碼 | [SHA256SUMS](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/SHA256SUMS) | 找到相同檔名，比對下載檔案的 SHA-256 雜湊值。 |

<p align="center">
  <img src="docs/screens/zh-TW/desktop.png" width="800" alt="原片核對電腦版啟動畫面，左側可選取 JPEG 和 RAW 資料夾，右側尚無核對結果">
</p>
<p align="center">
  <img src="docs/screens/zh-TW/android.png" width="260" alt="原片核對 Android 版啟動畫面，尚未選取資料夾，各項統計均為零">
</p>

電腦版已附執行環境，請將啟動程式、`RawPick.jar` 和 `runtime` 留在同一個目錄。電腦版沒有商用程式碼簽章，Mac 版也未經 Apple 公證。若 Windows 或 macOS 提示發行者不明或阻擋程式執行，請先確認下載來源並比對檢查碼，勿關閉系統的安全防護。

## 如何核對原檔

1. 在「選片 · JPEG」選取存放已挑選 JPEG 的資料夾。
2. 在「原片 · RAW」選取涵蓋各張記憶卡原檔的上層資料夾。兩邊的子資料夾都會一併掃描。
3. 按下「開始核對」。完成後可切換「全部」、「缺失」或「重名」。篩選只會改變清單內容，統計數字與比例圖仍涵蓋所有選片。重新選取資料夾會清除上次的結果。

電腦版在左側選擇資料夾，右側查看結果。將滑鼠游標停在資料夾名稱上即可查看完整路徑。使用 Android 版時，輕觸資料夾名稱即可展開路徑或文件 ID。

<p align="center">
  <img src="docs/screens/zh-TW/step-1.png" width="760" alt="三張 JPEG 的核對結果分別為相符、缺失和重名">
  <br>
  <em>在「全部」查看三張 JPEG 的核對結果。</em>
</p>

<p align="center">
  <img src="docs/screens/zh-TW/step-2.png" width="760" alt="篩選後只顯示 IMG_0043.JPG，記憶卡 A 和 B 各有一個 IMG_0043.CR3">
  <br>
  <em>切換到「重名」，比對兩張記憶卡上 IMG_0043.CR3 的路徑。</em>
</p>

### 以三張選片為例

假設你選取了 `picks` 和 `archive` 兩個資料夾，下表分別列出相對於這兩個資料夾的路徑。

| 選片 | 可能的 RAW 原檔 | 核對結果 |
| --- | --- | --- |
| `trip/A.JPG` | `day/a.NEF` | **相符**，不分大小寫比對後只找到一個檔案。 |
| `trip/B.jpeg` | 無 | **缺失**，在支援的 RAW 格式中找不到同名檔案。 |
| `trip/C.jpg` | `day/C.cr3`、`old/day/C.cr3`、`old/night/C.cr3` | **重名**，請逐一確認這三個檔案的路徑。 |

預期會看到 **總計 3、相符 1、缺失 1、重名 1**。每個 JPEG 各算一筆，即使檔名相同也會分開計算。每張選片下方的原檔路徑各列一次，最後由你決定要用哪個檔案。

路徑尾端的粗體字是足以區分各檔案的最短片段。以 `day/C.cr3` 為例，`old/day/C.cr3` 的尾端也完全相同，因此較短的路徑會顯示為 `./day/C.cr3`。開頭的 `./` 代表從 RAW 資料夾的根目錄算起。

## 常見問題

**顯示「相符」，就能確定是同一張照片嗎？**

不一定。不同相機可能用到相同的檔案編號。RawPick 只比對檔名，不會開啟照片、驗證檔案格式、讀取 EXIF 或比對影像內容。使用原檔前請先自行確認。

**明明有原檔，為什麼會顯示「缺失」？**

先確認選取的資料夾是否涵蓋該張記憶卡的檔案，再確認副檔名是否受支援。比對時只會去掉最後一個副檔名，因此 `A.edit.jpg` 對應的是 `A.edit.NEF`，無法對應到 `A.NEF`。若選片資料夾及其子資料夾裡都沒有 `.jpg` 或 `.jpeg`，請重新選取資料夾。

**Android 上無法選取資料夾，或是資料讀取不完整，該怎麼辦？**

請透過系統的資料夾選擇器，選取裝置內的子資料夾。Android 11 以上可能限制選取儲存空間的根目錄、「下載」的根目錄、`Android/data` 和 `Android/obb`。RawPick 只能核對系統文件提供者列出的項目。若資料尚未載入完畢，請稍後再試。若存取權限已失效，請重新選取資料夾。

**如何切換語言？**

首次開啟時會沿用系統語言，若不支援該語言則顯示英文。你可以從選單切換英文、簡體中文、繁體中文或日文。切換後立即生效，核對結果會保留，下次開啟時也會沿用這項設定。選擇「跟隨系統」即可恢復自動選擇。系統對話框仍可能使用系統語言。

## 資料與隱私

RawPick 不會複製、移動或修改照片。Android 版透過系統選擇器取得所選資料夾的讀取權限，不要求網路或儲存空間權限。語言偏好會儲存在裝置上。螢幕截圖和終端機輸出可能含有私人檔名或路徑，分享前請先檢查。

掃描時不會建立目錄快照，完成前請勿更動兩邊的資料夾。電腦版會略過資料夾內的符號連結，輸入路徑的每一層都必須是實際的資料夾。Android 版會依文件 ID 逐層讀取，偵測到循環或讀取不完整時不會產生報告。

## Python 命令列介面

原有的命令列工具以英文顯示結果，只需 Python 3.9 以上版本的標準函式庫。請在原始碼儲存庫的根目錄執行，將第一個參數 `PICKS` 換成 JPEG 選片資料夾，第二個參數 `ARCHIVE` 換成 RAW 原檔資料夾。

```bash
python3 -B rawpick.py PICKS ARCHIVE
```

| 結束代碼 | 說明 |
| --- | --- |
| `0` | 每張選片都剛好找到一個相符的檔案（`unique`）。 |
| `1` | 至少一張選片找不到原檔（`missing`）或找到多個同名檔案（`ambiguous`），需自行核對。 |
| `2` | 參數或目錄無效、掃描發生錯誤，或沒有 JPEG 選片。錯誤訊息會寫入標準錯誤輸出，不會列出不完整的報告。 |

### 比對方式與輸出格式

- 遞迴掃描兩個資料夾，選片接受 `.jpg` 和 `.jpeg`。只移除最後一個副檔名，檔案主名和副檔名都以 `casefold()` 做不分大小寫的比對，不做 Unicode 正規化。
- `rawpick.py` 裡的 `RAW` 集合支援以下副檔名，這裡省略開頭的點號。

  `3fr`、`arw`、`cr2`、`cr3`、`crw`、`dng`、`erf`、`fff`、`iiq`、`kdc`、`mef`、`mos`、`mrw`、`nef`、`nrw`、`orf`、`pef`、`raf`、`raw`、`rw2`、`rwl`、`sr2`、`srf`、`srw`、`x3f`。

- 選片和原檔分別依相對路徑排序，保留原本的大小寫，路徑分隔符號統一為 `/`。同名選片分開計算。有多個原檔時，中括號內的提示會從檔名開始逐層往上加上資料夾名稱，區分大小寫，直到能辨識該檔案為止。
- 工具會略過目錄內的符號連結。若輸入路徑中有任何一層是符號連結，就會回報錯誤。命令列工具也只比對檔名，掃描期間請勿更動資料夾。輸出供人閱讀，檔名中的換行等控制字元會原樣顯示。

<details>
<summary>用空白檔案重現範例並執行 Python 測試</summary>

請在儲存庫根目錄使用 Bash 執行。範例會在目前的目錄下建立暫存資料夾，結束後自動清除。最後一行由範例程式印出，代表核對指令的結束代碼。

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

上述三張選片的預期輸出如下。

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

執行 `python3 -B -m unittest -v` 即可進行測試。測試使用暫存目錄和空白檔案，系統須支援並允許建立符號連結。

</details>

## 從原始碼建置與測試

`shared/` 下的共用引擎採用 Java 8 標準函式庫，逐一對 Unicode 碼位進行大小寫折疊，不做正規化。較新字元的大小寫對應關係可能會因執行環境採用的 Unicode 版本而異。

<details>
<summary>電腦版 JAR 與測試</summary>

請在儲存庫根目錄使用 Bash 和 JDK 8 以上版本，並從空的建置目錄開始。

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

執行 `java -jar build/RawPick.jar` 即可啟動。在圖形桌面環境下可省略 `xvfb-run -a`。Windows 的類別路徑以分號（`;`）分隔。Linux 請安裝支援中日韓文字的字型。

介面測試會以空白檔案搭配實際的資料夾選擇器，檢查語言切換、統計、篩選、重新選取資料夾及發生錯誤後的復原流程。只有指定輸出路徑時才會儲存英文介面的螢幕截圖。

</details>

<details>
<summary>Windows 和 macOS 啟動程式</summary>

啟動程式只使用 Go 標準函式庫。請依處理器架構分別建置。

```bash
CGO_ENABLED=0 GOOS=windows GOARCH=amd64 go build -ldflags="-H windowsgui" -o build/RawPick.exe launcher.go
for arch in arm64 amd64; do
  CGO_ENABLED=0 GOOS=darwin GOARCH="$arch" go build -o "build/$arch/RawPick" launcher.go
done
```

- Windows 版請將 `RawPick.exe`、`RawPick.jar` 和 `runtime` 放在同一個目錄。
- macOS 版請依架構分別封裝，將 `RawPick`、`RawPick.jar` 和 `runtime` 放入 `RawPick.app/Contents/MacOS`。將 `desktop/Info.plist` 複製到 `RawPick.app/Contents/Info.plist`，其中指定的執行檔為 `RawPick`。

</details>

<details>
<summary>Android 安裝套件，無須 Gradle 或 AndroidX</summary>

設定 `ANDROID_HOME`，使用 JDK 17、Android SDK Platform 35 和 Build Tools 35.0.0。請依實際安裝位置調整工具路徑。以下指令會產生尚未簽署的 APK。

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

請另外簽署並驗證 APK。發布前，請在螢幕寬度為 320 dp 的裝置上測試資料夾選取、四種語言、長路徑、篩選及重新授權。

</details>

### 執行環境與授權條款

電腦版隨附 Eclipse Temurin JRE 17.0.21.1+2。授權條款位於 Windows 的 `runtime/legal` 和 macOS 的 `runtime/Contents/Home/legal`。[下載對應版本的 Temurin 原始碼](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz)。

原始碼儲存庫不含已編譯的啟動程式、執行環境的二進位檔、應用程式安裝套件或簽署所需的資料。此版本未另附 RawPick 專案本身的授權檔案。

**AI 協作說明**　OpenAI Codex 協助撰寫原始碼、測試與文件。

## 自願贊助

<p align="center">
  <img src="docs/support.png" width="480" alt="透過微信支付或支付寶自願贊助">
  <br>
  <a href="https://paypal.me/xinlym">透過 PayPal 自願贊助</a>
</p>
