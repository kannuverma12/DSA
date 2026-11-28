"""Runs main() of every module under lcoptimized and reports failed checks.

    cd python && python3 -m lcoptimized.common.run_all
"""
from __future__ import annotations

import importlib
import pkgutil
import sys
import traceback

import lcoptimized
from lcoptimized.common import check


def main() -> None:
    ran = broken = 0
    for info in sorted(pkgutil.walk_packages(lcoptimized.__path__, "lcoptimized."), key=lambda m: m.name):
        if info.ispkg or info.name.startswith("lcoptimized.common."):
            continue
        module = importlib.import_module(info.name)
        entry = getattr(module, "main", None)
        if entry is None:
            continue
        before = check.failed()
        try:
            entry()
        except Exception:                                   # report and keep going
            print(f"  EXCEPTION in {info.name}:")
            traceback.print_exc()
            broken += 1
            continue
        ran += 1
        if check.failed() > before:
            broken += 1
    print(f"\nRan {ran} programs: {check.passed()} checks passed, "
          f"{check.failed()} checks failed, {broken} programs broken")
    sys.exit(1 if broken else 0)


if __name__ == "__main__":
    main()
