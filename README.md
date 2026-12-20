# rawpick-audit

当多张存储卡上的照片编号重复时，rawpick-audit 会列出所有同名候选，帮你避免选错原片。

把选片目录里的每张 JPEG 和归档目录中的 RAW 文件名做比对。只读目录项和文件元数据，不打开图片，不复制、移动或修改文件。

## 快速开始

只需 Python 3.9+ 标准库。在项目目录运行，两个参数依次为选片目录和 RAW 归档目录：

```bash
python3 -B rawpick.py PICKS ARCHIVE
```

两边都递归扫描。对 `.jpg` 和 `.jpeg` 文件，只去掉最后一个扩展名，再用 `casefold()` 比较文件名；扩展名也不区分大小写。支持 CR2、CR3、NEF、ARW、DNG、RAF、ORF、RW2 等，完整清单见 `rawpick.py` 中的 `RAW`。

| 退出码 | 含义 |
| --- | --- |
| 0 | 每张选片都恰好有一个候选（unique）。 |
| 1 | 有选片找不到候选（missing）或有多个候选（ambiguous），需人工复核。 |
| 2 | 参数或目录无效、扫描出错，或没有选片。错误写入标准错误，不输出部分报告。 |

## 用空文件试跑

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

实测输出：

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

选片和候选分别按各自根目录下的相对路径排序，保留大小写，分隔符统一为 `/`。汇总按选片文件计数，同名选片不合并。

有多个候选时全部列出，不自动选定。方括号内从文件名开始，逐级向前取能区分该候选的最短路径，按原样区分大小写。例中 `day/C.cr3` 也是 `old/day/C.cr3` 的末尾，因此用 `./` 标明前者从归档根目录起算。

## 限制与测试

- 仅按文件名匹配，不验证格式、EXIF 或画面。不同相机可能复用编号，唯一候选也不保证是同一张照片。
- 跳过目录内的符号链接；输入路径包含符号链接则报错。扫描不是快照，请勿在扫描时改动目录。
- 输出供人阅读，文件名中的换行等控制字符不会转义。

运行测试：`python3 -B -m unittest -v`。测试使用合成目录和空文件，需支持创建符号链接。

**AI 编程说明**：脚本、测试和本文档由 OpenAI Codex 编写。开发时逐项运行失败断言，再实现并回归测试；上面的示例也已实际运行核对。

<p align="center">
  <img src="docs/support.png" width="480" alt="微信或支付宝自愿打赏">
</p>
