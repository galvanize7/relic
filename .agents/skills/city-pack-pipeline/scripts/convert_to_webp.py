#!/usr/bin/env python3
"""Convert PNG/JPG game art assets to resized WebP for Android res/drawable-nodpi."""

from __future__ import annotations

import argparse
import shutil
import subprocess
import sys
from pathlib import Path


def format_kb(num_bytes: int) -> str:
    return f"{num_bytes / 1024:.1f} KB"


def convert_with_pillow(src: Path, dst: Path, max_width: int, quality: int) -> bool:
    try:
        from PIL import Image  # type: ignore
    except ImportError:
        return False

    with Image.open(src) as img:
        has_alpha = img.mode in ("RGBA", "LA") or (
            img.mode == "P" and "transparency" in img.info
        )
        img = img.convert("RGBA" if has_alpha else "RGB")
        if max_width > 0 and img.width > max_width:
            ratio = max_width / float(img.width)
            new_height = max(1, int(round(img.height * ratio)))
            img = img.resize((max_width, new_height), Image.Resampling.LANCZOS)
        dst.parent.mkdir(parents=True, exist_ok=True)
        img.save(dst, format="WEBP", quality=quality, method=6)
    return True


def convert_with_cwebp(src: Path, dst: Path, max_width: int, quality: int) -> bool:
    cwebp = shutil.which("cwebp")
    if not cwebp:
        return False

    dst.parent.mkdir(parents=True, exist_ok=True)
    cmd = [cwebp, "-q", str(quality), "-m", "6"]
    if max_width > 0:
        cmd += ["-resize", str(max_width), "0"]
    cmd += [str(src), "-o", str(dst)]
    subprocess.run(cmd, check=True)
    return True


def convert_with_ffmpeg(src: Path, dst: Path, max_width: int, quality: int) -> bool:
    ffmpeg = shutil.which("ffmpeg")
    if not ffmpeg:
        return False

    dst.parent.mkdir(parents=True, exist_ok=True)
    cmd = [ffmpeg, "-y", "-i", str(src)]
    if max_width > 0:
        cmd += ["-vf", f"scale='min({max_width},iw)':-2"]
    cmd += ["-c:v", "libwebp", "-quality", str(quality), str(dst)]
    subprocess.run(cmd, check=True, stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)
    return True


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Resize and convert PNG/JPG artwork into optimized Android WebP."
    )
    parser.add_argument("input", type=Path, help="Source PNG/JPG file path.")
    parser.add_argument("output", type=Path, help="Destination .webp file path.")
    parser.add_argument(
        "--max-width",
        type=int,
        default=1080,
        help="Maximum output width in pixels (default: 1080; 0 disables resizing).",
    )
    parser.add_argument(
        "--quality",
        type=int,
        default=82,
        help="WebP compression quality 1-100 (default: 82).",
    )
    args = parser.parse_args()

    if not args.input.is_file():
        print(f"Error: input file not found: {args.input}", file=sys.stderr)
        return 1
    if not (1 <= args.quality <= 100):
        print("Error: --quality must be between 1 and 100.", file=sys.stderr)
        return 1
    if args.output.suffix.lower() != ".webp":
        print(f"Warning: output file does not end in .webp: {args.output}", file=sys.stderr)

    in_bytes = args.input.stat().st_size

    if convert_with_pillow(args.input, args.output, args.max_width, args.quality):
        backend = "Pillow"
    elif convert_with_cwebp(args.input, args.output, args.max_width, args.quality):
        backend = "cwebp"
    elif convert_with_ffmpeg(args.input, args.output, args.max_width, args.quality):
        backend = "ffmpeg"
    else:
        print(
            "Error: no WebP encoder found. Install Pillow (`pip install Pillow`), "
            "`webp` (`cwebp`), or `ffmpeg`.",
            file=sys.stderr,
        )
        return 2

    out_bytes = args.output.stat().st_size
    pct = (1.0 - (out_bytes / in_bytes)) * 100 if in_bytes else 0.0
    print(
        f"Converted via {backend}: {args.input} ({format_kb(in_bytes)}) -> "
        f"{args.output} ({format_kb(out_bytes)}, {pct:+.1f}% saved)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
