#!/usr/bin/env python3
"""Fetch pinned source dependencies into the exported receiver, without replacing work."""
import json
import subprocess
from pathlib import Path

root = Path(__file__).resolve().parents[1] / 'receiver-source'
for dep in json.loads((root / 'native-dependencies.json').read_text()):
    dest = root / 'app/src/main/cpp/third_party' / dep['path']
    if dest.exists():
        raise SystemExit(f'{dest} already exists; preserve/review it before preparing dependencies')
    subprocess.run(['git', 'clone', '--no-checkout', dep['url'], str(dest)], check=True)
    subprocess.run(['git', '-C', str(dest), 'checkout', '--detach', dep['revision']], check=True)
    subprocess.run(['git', '-C', str(dest), 'submodule', 'update', '--init', '--recursive'], check=True)
