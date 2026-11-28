"""Minimal assertion helper so every module's main() doubles as a self-test.

Run ``python -m lcoptimized.common.run_all`` (from the ``python/`` directory) to execute them all.
"""
from __future__ import annotations

import inspect
from typing import Any, Iterable

_passed = 0
_failed = 0


def eq(actual: Any, expected: Any) -> None:
    global _passed
    if actual == expected:
        _passed += 1
    else:
        _fail(f"expected={expected!r} actual={actual!r}")


def is_true(condition: bool) -> None:
    eq(bool(condition), True)


def near(actual: float, expected: float, eps: float = 1e-5) -> None:
    global _passed
    if abs(actual - expected) < eps:
        _passed += 1
    else:
        _fail(f"expected={expected} actual={actual}")


def eq_unordered(actual: Iterable[Any], expected: Iterable[Any]) -> None:
    """Order-insensitive comparison (elements compared by repr)."""
    eq(sorted(map(repr, actual)), sorted(map(repr, expected)))


def passed() -> int:
    return _passed


def failed() -> int:
    return _failed


def _fail(msg: str) -> None:
    global _failed
    _failed += 1
    frame = inspect.stack()[2]
    print(f"  FAIL {frame.filename.rsplit('/', 1)[-1]}:{frame.lineno} {msg}")
