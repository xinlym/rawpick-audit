# RawPick v2.2.0

[简体中文](README.md) · [English](README.en.md) · [繁體中文](README.zh-TW.md) · **日本語**

RawPick は、選んだ JPEG のファイル名をもとに RAW 原本を探し、複数のメモリーカードで撮影番号が重なっている場合は候補をすべて表示します。

## ダウンロード

| 対応環境 | ファイル | 開き方 |
| --- | --- | --- |
| Windows x64 | [RawPick-Windows-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Windows-x64.zip) | ZIP 全体を展開し、`RawPick.exe` をダブルクリックします。 |
| macOS 12 以降 · Apple シリコン | [RawPick-macOS-arm64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-arm64.zip) | ZIP を展開し、`RawPick.app` を開きます。 |
| macOS 12 以降 · Intel | [RawPick-macOS-x64.zip](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-macOS-x64.zip) | ZIP を展開し、`RawPick.app` を開きます。 |
| Android 8.0 以降 | [RawPick-Android.apk](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/RawPick-Android.apk) | APK を開き、画面の案内に従ってインストールします。 |
| SHA-256 チェックサム | [SHA256SUMS](https://github.com/xinlym/rawpick-audit/releases/download/v2.2.0/SHA256SUMS) | ダウンロードしたファイルの SHA-256 ハッシュ値を、同じファイル名の行と照合します。 |

<p align="center">
  <img src="docs/screens/ja/desktop.png" width="800" alt="RawPick デスクトップ版の起動画面。左側に JPEG と RAW のフォルダ選択欄があり、右側は照合待ちの状態">
</p>
<p align="center">
  <img src="docs/screens/ja/android.png" width="260" alt="RawPick Android 版の起動画面。フォルダはどちらも未選択で、各項目は 0 件">
</p>

デスクトップ版には実行環境が付属しています。起動プログラム、`RawPick.jar`、`runtime` は同じフォルダに置いてください。デスクトップ版には商用のコード署名がなく、Mac 版は Apple の公証を受けていません。Windows や macOS で発行元に関する警告が出たり、起動がブロックされたりした場合は、入手先とチェックサムを確認してください。システムの保護機能は無効にしないでください。

## 選んだ写真を照合する

1. 「選択済み JPEG」で、選んだ JPEG が入っているフォルダを指定します。
2. 「RAW の保存先」で、各メモリーカードから取り込んだ RAW ファイルをまとめている親フォルダを指定します。どちらのフォルダもサブフォルダまで検索します。
3. 「照合開始」を押します。完了後は「すべて」「未検出」「重複」で一覧を絞り込めます。件数と割合を示すバーは常に選択した JPEG 全体の集計です。フォルダを選び直すと、前回の結果は消えます。

デスクトップ版では左側でフォルダを選び、右側で結果を確認します。フォルダ名にマウスポインターを合わせるとフルパスが表示されます。Android 版ではフォルダ名をタップすると、パスまたはドキュメント ID を確認できます。

<p align="center">
  <img src="docs/screens/ja/step-1.png" width="760" alt="JPEG 3 枚の照合結果。一致、未検出、重複がそれぞれ 1 件">
  <br>
  <em>「すべて」で JPEG 3 枚の照合結果を確認します。</em>
</p>

<p align="center">
  <img src="docs/screens/ja/step-2.png" width="760" alt="絞り込み後の一覧に IMG_0043.JPG だけが残り、カード A とカード B の IMG_0043.CR3 が候補として並ぶ画面">
  <br>
  <em>「重複」に絞り込み、2 枚のカードにある IMG_0043.CR3 のパスを見比べます。</em>
</p>

### JPEG を 3 枚選んだ場合の例

`picks` と `archive` を選択したとします。表のパスはそれぞれのフォルダを起点としています。

| 選択した JPEG | RAW の候補 | 照合結果 |
| --- | --- | --- |
| `trip/A.JPG` | `day/a.NEF` | **一致**。大文字と小文字を区別せずに照合すると候補は 1 件です。 |
| `trip/B.jpeg` | なし | **未検出**。対応する拡張子を持つ同名の RAW がありません。 |
| `trip/C.jpg` | `day/C.cr3`、`old/day/C.cr3`、`old/night/C.cr3` | **重複**。3 件のパスを確認してください。 |

集計は **合計 3、一致 1、未検出 1、重複 1** となります。同じ名前の JPEG が複数あっても、1 ファイルずつ数えます。各 JPEG に対して候補のパスは 1 回ずつ表示されます。どの原本を使うかはご自身で確認してください。

パスの末尾から、ほかの候補と区別するのに必要な部分だけが太字になります。例では `old/day/C.cr3` の末尾も `day/C.cr3` なので、短い方は `./day/C.cr3` と表示されます。先頭の `./` は「RAW の保存先」の直下から始まることを示します。

## よくある質問

**「一致」なら、同じ写真だと判断できますか？**

別のカメラでも同じ撮影番号が使われることがあります。RawPick が照合するのはファイル名だけです。写真を開いたり、ファイル形式を検証したり、EXIF を読み取ったり、画像の内容を比較したりすることはありません。原本を使う前に写真をご確認ください。

**原本があるのに「未検出」になるのはなぜですか？**

選んだ保存先に該当するカードのファイルが含まれているか、拡張子が対応しているかを確認してください。照合時に取り除くのは最後の拡張子だけです。`A.edit.jpg` は `A.edit.NEF` と一致しますが、`A.NEF` とは一致しません。選択したフォルダとその配下に `.jpg` や `.jpeg` がない場合は、別のフォルダを選んでください。

**Android でフォルダを選べない、または読み込みが完了しない場合は？**

システムのフォルダ選択画面で、端末内のサブフォルダを選んでください。Android 11 以降では、ストレージのルート、「ダウンロード」フォルダ自体、`Android/data`、`Android/obb` へのアクセスが制限される場合があります。照合できるのはドキュメントプロバイダが返す一覧に含まれる項目だけです。読み込み中ならしばらく待ってから再試行し、権限が切れた場合はフォルダを選び直してください。

**表示言語を変更するには？**

初回起動時はシステムの言語に従い、未対応の言語の場合は英語で表示します。メニューから英語、中国語（簡体字・繁体字）、日本語を選べます。切り替えはすぐに反映され、照合結果はそのまま残ります。次回も同じ言語で起動します。「システム設定」を選ぶと自動選択に戻ります。システムのダイアログには端末の言語が使われることがあります。

## データとプライバシー

RawPick は写真をコピー、移動、変更しません。Android 版はシステムの選択画面を通じて指定したフォルダの読み取り権限を取得します。ネットワーク権限やストレージ権限は要求しません。言語設定は端末内に保存されます。スクリーンショットやターミナルの出力を共有するときは、ファイル名やパスに個人情報が含まれていないか確認してください。

スキャンではスナップショットを作成しないため、完了するまで両方のフォルダの内容を変更しないでください。デスクトップ版はフォルダ内のシンボリックリンクを読み飛ばします。指定するパスの途中にもシンボリックリンクは使えません。Android 版はドキュメント ID をたどり、循環や読み込みの不備を検出した場合はレポートを出力しません。

## Python コマンドライン版

従来のコマンドライン版の出力は英語です。Python 3.9 以降の標準ライブラリだけで動作します。リポジトリのルートで、最初の引数 `PICKS` に JPEG のフォルダ、次の `ARCHIVE` に RAW の保存先を指定して実行します。

```bash
python3 -B rawpick.py PICKS ARCHIVE
```

| 終了コード | 意味 |
| --- | --- |
| `0` | すべての JPEG に候補が 1 件ずつあります（`unique`）。 |
| `1` | 候補がない JPEG（`missing`）、または候補が複数ある JPEG（`ambiguous`）があります。結果を確認してください。 |
| `2` | 引数やディレクトリが無効、スキャン中にエラーが発生、または JPEG がありません。エラーは標準エラー出力に書き込まれ、途中までのレポートは出力されません。 |

### 照合と出力のルール

- 両方のフォルダを再帰的に検索します。選択対象は `.jpg` と `.jpeg` です。最後の拡張子だけを除き、拡張子と残りのファイル名のそれぞれに `casefold()` を適用して、大文字と小文字を区別せずに照合します。Unicode の正規化は行いません。
- `rawpick.py` の `RAW` に定義されている拡張子は以下のとおりです。先頭のドットは省略しています。

  `3fr`、`arw`、`cr2`、`cr3`、`crw`、`dng`、`erf`、`fff`、`iiq`、`kdc`、`mef`、`mos`、`mrw`、`nef`、`nrw`、`orf`、`pef`、`raf`、`raw`、`rw2`、`rwl`、`sr2`、`srf`、`srw`、`x3f`。

- JPEG と候補はそれぞれ相対パス順に並びます。大文字と小文字は元のまま表示し、区切りには `/` を使います。同名の JPEG も個別に数えます。候補が複数ある場合、角括弧内にはファイル名から親フォルダを順にたどり、大文字と小文字を区別して候補を特定できる最短の末尾部分を表示します。
- フォルダ内のシンボリックリンクは読み飛ばします。指定したパスにシンボリックリンクが含まれる場合はエラーになります。コマンドライン版もファイル名だけを照合します。スキャン中はフォルダを変更しないでください。出力は目視確認用です。ファイル名に含まれる改行などの制御文字はエスケープされません。

<details>
<summary>空のファイルで例を再現し、Python のテストを実行する</summary>

リポジトリのルートで Bash を使って実行してください。この例では現在のディレクトリに一時フォルダを作成し、終了時に自動で削除します。最終行はサンプルスクリプトが表示する照合コマンドの終了コードです。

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

上記の JPEG 3 枚に対して、次の出力が見込まれます。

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

テストは `python3 -B -m unittest -v` で実行します。一時ディレクトリと空のファイルを使用します。シンボリックリンクを作成できる環境と権限が必要です。

</details>

## ソースからのビルドとテスト

`shared/` の共通エンジンは Java 8 の標準ライブラリを使います。Unicode コードポイントごとに大文字と小文字の違いを吸収し、正規化は行いません。新しく追加された文字の大文字と小文字の対応は、実行環境の Unicode バージョンによって異なる場合があります。

<details>
<summary>デスクトップ版の JAR とテスト</summary>

リポジトリのルートで Bash と JDK 8 以降を使います。ビルド先のディレクトリは空にしておいてください。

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

起動コマンドは `java -jar build/RawPick.jar` です。グラフィカルなデスクトップ環境では `xvfb-run -a` を省略できます。Windows ではクラスパスをセミコロン（`;`）で区切ります。Linux では日本語、中国語、韓国語に対応したフォントをインストールしてください。

画面のテストでは空のファイルと実際のフォルダ選択ダイアログを使い、言語の切り替え、集計、絞り込み、フォルダの再選択、エラーからの復帰を確認します。出力先を指定した場合に限り、英語表示のスクリーンショットを保存します。

</details>

<details>
<summary>Windows と macOS の起動プログラム</summary>

起動プログラムは Go の標準ライブラリのみを使います。アーキテクチャごとにビルドしてください。

```bash
CGO_ENABLED=0 GOOS=windows GOARCH=amd64 go build -ldflags="-H windowsgui" -o build/RawPick.exe launcher.go
for arch in arm64 amd64; do
  CGO_ENABLED=0 GOOS=darwin GOARCH="$arch" go build -o "build/$arch/RawPick" launcher.go
done
```

- Windows では `RawPick.exe`、`RawPick.jar`、`runtime` を同じディレクトリに配置します。
- macOS ではアーキテクチャ別にパッケージを作成し、`RawPick`、`RawPick.jar`、`runtime` を `RawPick.app/Contents/MacOS` に配置します。`desktop/Info.plist` を `RawPick.app/Contents/Info.plist` にコピーします。実行ファイル名には `RawPick` が指定されています。

</details>

<details>
<summary>Gradle や AndroidX を使わずに Android 版をビルドする</summary>

`ANDROID_HOME` を設定し、JDK 17、Android SDK Platform 35、Build Tools 35.0.0 を使用します。ツールのパスはインストール先に合わせてください。次のコマンドで署名されていない APK が生成されます。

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

APK の署名と検証は別途行ってください。リリース前に画面幅 320 dp の端末で、フォルダ選択、全 4 言語の表示、長いパス、絞り込み、アクセス権の再付与を確認してください。

</details>

### 実行環境とライセンス

デスクトップ版には Eclipse Temurin JRE 17.0.21.1+2 が付属します。ライセンス文書は Windows では `runtime/legal`、macOS では `runtime/Contents/Home/legal` にあります。[対応する Temurin のソースコードをダウンロード](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz)。

リポジトリにはビルド済みの起動プログラム、実行環境のバイナリ、アプリの配布パッケージ、署名用のファイルは含まれません。このバージョンには RawPick 自体のライセンスファイルは別途用意されていません。

**AI の利用について**　ソースコード、テスト、ドキュメントの作成に OpenAI Codex を使用しました。

## 任意のご支援

<p align="center">
  <img src="docs/support.png" width="480" alt="WeChat Pay または Alipay での任意のご支援用 QR コード">
  <br>
  <a href="https://paypal.me/xinlym">PayPal で支援する</a>
</p>
