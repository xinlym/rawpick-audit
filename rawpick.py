import argparse
import os
import sys
from collections import Counter, defaultdict
from pathlib import Path

JPEG = {'.jpg', '.jpeg'}
RAW = {'.3fr', '.arw', '.cr2', '.cr3', '.crw', '.dng', '.erf', '.fff', '.iiq',
       '.kdc', '.mef', '.mos', '.mrw', '.nef', '.nrw', '.orf', '.pef', '.raf',
       '.raw', '.rw2', '.rwl', '.sr2', '.srf', '.srw', '.x3f'}


def files(root, extensions):
    for part in (*reversed(root.parents), root):
        if part.is_symlink():
            raise ValueError(f'symlink input: {part}')
    pending = [root]
    while pending:
        with os.scandir(pending.pop()) as entries:
            for entry in entries:
                path = Path(entry.path)
                if entry.is_dir(follow_symlinks=False):
                    pending.append(path)
                elif path.suffix.casefold() in extensions and entry.is_file(follow_symlinks=False):
                    yield path.relative_to(root)


def suffixes(path):
    for n in range(1, len(path.parts) + 1):
        yield '/'.join(path.parts[-n:])
    yield './' + path.as_posix()  # Anchor paths that are themselves a suffix.


def candidates(matches):
    counts = Counter(s for path in matches for s in suffixes(path))
    for raw in sorted(matches, key=Path.as_posix):
        short = next(s for s in suffixes(raw) if counts[s] == 1)
        print(f'  {raw.as_posix()} [{short}]')


def main(picks, archive):
    selected = sorted(files(picks, JPEG), key=Path.as_posix)
    if not selected:
        raise ValueError(f'no JPEG picks in {picks}')
    raws = defaultdict(list)
    for raw in files(archive, RAW):
        raws[raw.stem.casefold()].append(raw)
    unique = missing = ambiguous = 0
    for pick in selected:
        matches = raws[pick.stem.casefold()]
        if len(matches) == 1:
            print(f'unique {pick.as_posix()} -> {matches[0].as_posix()}')
            unique += 1
        elif matches:
            print(f'ambiguous {pick.as_posix()}')
            candidates(matches)
            ambiguous += 1
        else:
            print(f'missing {pick.as_posix()}')
            missing += 1
    print(f'summary total={len(selected)} unique={unique} missing={missing} ambiguous={ambiguous}')
    return 1 if missing or ambiguous else 0


def cli():
    parser = argparse.ArgumentParser(description='Audit JPEG picks against a RAW archive.')
    parser.add_argument('PICKS', type=Path)
    parser.add_argument('ARCHIVE', type=Path)
    args = parser.parse_args()
    try:
        return main(args.PICKS, args.ARCHIVE)
    except (OSError, ValueError) as error:
        parser.error(str(error))


if __name__ == '__main__':
    sys.exit(cli())
