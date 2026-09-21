#!/usr/bin/env python3
"""Render the latest kotlinx-benchmark JSON reports as a Markdown summary."""

import glob
import json
import os
import sys

REPORT_ROOT = "build/reports/benchmarks/main"


def latest_report_dir() -> str:
    dirs = sorted(glob.glob(os.path.join(REPORT_ROOT, "*")))
    if not dirs:
        print(f"no benchmark report found under {REPORT_ROOT}", file=sys.stderr)
        sys.exit(1)
    return dirs[-1]


def format_score(entry: dict) -> str:
    metric = entry["primaryMetric"]
    return f"{metric['score']:.3f} ± {metric['scoreError']:.3f} {metric['scoreUnit']}"


def render_table(entries: list[dict]) -> str:
    lines = ["| Benchmark | Score |", "| --- | --- |"]
    for entry in sorted(entries, key=lambda e: e["benchmark"]):
        name = entry["benchmark"].rsplit(".", 2)[-2:]
        lines.append(f"| {'.'.join(name)} | {format_score(entry)} |")
    return "\n".join(lines)


def main() -> None:
    report_dir = latest_report_dir()
    for path in sorted(glob.glob(os.path.join(report_dir, "*.json"))):
        target = os.path.splitext(os.path.basename(path))[0]
        with open(path, encoding="utf-8") as f:
            entries = json.load(f)
        print(f"### {target}\n")
        print(render_table(entries))
        print()


if __name__ == "__main__":
    main()
