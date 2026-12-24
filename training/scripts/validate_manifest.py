#!/usr/bin/env python3
"""Validate a PersianVoice TTS corpus manifest before training.

This tool does not download data, infer consent, or certify legal rights.
It rejects missing permissions by default and checks speaker-disjoint splits.
"""
from __future__ import annotations

import argparse
import csv
import sys
from collections import defaultdict
from pathlib import Path

REQUIRED = {
    "audio_path", "text", "speaker_id", "dataset_id", "source_id",
    "license_id", "commercial_use", "derivatives_allowed",
    "redistribution_allowed", "consent_evidence", "split",
}
TRUE = {"true", "yes", "1"}
SPLITS = {"train", "validation", "test"}


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--manifest", required=True, type=Path)
    parser.add_argument("--audio-root", required=True, type=Path)
    args = parser.parse_args()

    if not args.manifest.is_file():
        print(f"ERROR: manifest not found: {args.manifest}", file=sys.stderr)
        return 2

    errors: list[str] = []
    speakers_by_split: dict[str, set[str]] = defaultdict(set)
    rows = 0

    try:
        import soundfile as sf
    except ImportError:
        print("ERROR: install dependencies: pip install -r training/requirements.txt", file=sys.stderr)
        return 2

    with args.manifest.open("r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        headers = set(reader.fieldnames or [])
        missing = REQUIRED - headers
        if missing:
            print("ERROR: missing columns: " + ", ".join(sorted(missing)), file=sys.stderr)
            return 2

        for line, row in enumerate(reader, start=2):
            rows += 1
            label = f"line {line}"
            for field in REQUIRED:
                if not (row.get(field) or "").strip():
                    errors.append(f"{label}: empty {field}")

            split = (row.get("split") or "").strip().lower()
            speaker = (row.get("speaker_id") or "").strip()
            if split not in SPLITS:
                errors.append(f"{label}: invalid split {split!r}")
            elif speaker:
                speakers_by_split[split].add(speaker)

            for field in ("commercial_use", "derivatives_allowed", "redistribution_allowed"):
                if (row.get(field) or "").strip().lower() not in TRUE:
                    errors.append(f"{label}: {field} is not explicitly approved")

            consent = (row.get("consent_evidence") or "").strip()
            if consent.lower() in {"", "unknown", "none", "n/a", "na"}:
                errors.append(f"{label}: missing consent/license evidence reference")

            relative = Path((row.get("audio_path") or "").strip())
            if relative.is_absolute() or ".." in relative.parts:
                errors.append(f"{label}: audio_path must be a safe relative path")
                continue
            audio = args.audio_root / relative
            if not audio.is_file():
                errors.append(f"{label}: audio file not found: {audio}")
                continue
            try:
                info = sf.info(str(audio))
                if info.frames <= 0 or info.samplerate < 8000 or info.channels not in (1, 2):
                    errors.append(f"{label}: invalid audio metadata ({info})")
            except Exception as exc:  # soundfile raises several decoder-specific exceptions
                errors.append(f"{label}: cannot read audio: {exc}")

    if rows == 0:
        errors.append("manifest contains no data rows")

    split_pairs = (("train", "validation"), ("train", "test"),
                   ("validation", "test"))
    for left, right in split_pairs:
        overlap = speakers_by_split[left] & speakers_by_split[right]
        if overlap:
            errors.append(
                f"speaker leakage between {left} and {right}: "
                + ", ".join(sorted(overlap))
            )

    if errors:
        print(f"REJECTED: {len(errors)} issue(s)")
        for error in errors:
            print(" - " + error)
        return 1

    print(f"OK: {rows} audio rows; {sum(map(len, speakers_by_split.values()))} "
          "speaker/split assignments. This validates metadata only, not legal status.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
