#!/usr/bin/env python3
"""Print the centre of the Widgets node in a uiautomator dump."""

import re
import sys

path = sys.argv[1] if len(sys.argv) > 1 else "ui.xml"
try:
    xml = open(path, encoding="utf-8", errors="ignore").read()
except FileNotFoundError:
    raise SystemExit

for match in re.finditer(r"<node[^>]*>", xml):
    node = match.group(0)
    if 'text="Widgets"' in node:
        bounds = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
        if bounds:
            x1, y1, x2, y2 = map(int, bounds.groups())
            print(f"{(x1 + x2) // 2} {(y1 + y2) // 2}")
            break
