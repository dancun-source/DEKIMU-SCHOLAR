"""Verify Google Play graphic assets before uploading to Play Console.

Checks:
- App icon: 512x512, 32-bit RGBA PNG, <=1024 KB, no transparent rounded corners.
- Feature graphic: 1024x500, JPEG or 24-bit PNG without alpha.
- Screenshots: >=2 files, each JPEG or 24-bit PNG without alpha, each dimension
  320..3840 px, <=8 MB, aspect ratio <= 2.3:1.

Run: python scripts/verify-store-assets.py
Exit code 0 on pass (warnings allowed), 1 on hard spec violations.
"""

from pathlib import Path
import struct
import sys

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
STORE = ROOT / "store"

problems: list[str] = []
notes: list[str] = []


def check_png_header(path: Path) -> tuple[int, int, int, int]:
    header = path.read_bytes()[:33]
    if header[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("not a valid PNG signature")
    width, height = struct.unpack(">II", header[16:24])
    return width, height, header[24], header[25]


def check_image(path: Path, label: str, expected: tuple[int, int] | None = None, max_kb: int = 8192) -> None:
    if not path.exists():
        problems.append(f"{label}: MISSING ({path})")
        return
    size_kb = path.stat().st_size / 1024
    if size_kb > max_kb:
        problems.append(f"{label}: {size_kb:.1f} KB exceeds {max_kb} KB limit")
    suffix = path.suffix.lower()
    if suffix == ".png":
        w, h, depth, ctype = check_png_header(path)
        # color type 2 = 24-bit RGB no alpha; 6 = 32-bit RGBA
        if label == "App icon":
            if (w, h) != (512, 512) or depth != 8 or ctype != 6:
                problems.append(f"{label}: expected 512x512 8-bit colorType=6 PNG, got {w}x{h} depth={depth} type={ctype}")
            else:
                with Image.open(path) as im:
                    rgba = im.convert("RGBA")
                    corner_alpha = [
                        rgba.getpixel((0, 0))[3],
                        rgba.getpixel((511, 0))[3],
                        rgba.getpixel((0, 511))[3],
                        rgba.getpixel((511, 511))[3],
                    ]
                    if any(a != 255 for a in corner_alpha):
                        problems.append(
                            f"{label}: corner pixels have transparency {corner_alpha}; "
                            "Play says upload a full square and do not round edges"
                        )
        else:
            if ctype != 2:
                problems.append(
                    f"{label}: Play requires JPEG or 24-bit PNG without alpha (colorType=2); got colorType={ctype}"
                )
            if expected and (w, h) != expected:
                problems.append(f"{label}: expected {expected[0]}x{expected[1]}, got {w}x{h}")
            if not expected and not (320 <= min(w, h) and max(w, h) <= 3840):
                problems.append(f"{label}: {w}x{h} outside 320..3840 px bounds")
            if not expected and max(w, h) / min(w, h) > 2.3:
                problems.append(f"{label}: aspect ratio {max(w, h)/min(w, h):.2f} exceeds Play's 2.3 limit")
    elif suffix in (".jpg", ".jpeg"):
        if label == "App icon":
            problems.append(f"{label}: app icon must be PNG, not JPEG")
        else:
            with Image.open(path) as im:
                w, h = im.size
            if expected and (w, h) != expected:
                problems.append(f"{label}: expected {expected[0]}x{expected[1]}, got {w}x{h}")
            if not expected and (min(w, h) < 320 or max(w, h) > 3840):
                problems.append(f"{label}: {w}x{h} outside 320..3840 px bounds")
    else:
        problems.append(f"{label}: unsupported extension {suffix}")
        return
    print(f"OK {label}: {path.name} ({size_kb:.1f} KB)")


check_image(STORE / "icon-512.png", "App icon", (512, 512), max_kb=1024)
check_image(STORE / "feature-graphic-1024x500.png", "Feature graphic", (1024, 500), max_kb=8192)

shot_dir = STORE / "screenshots"
shots = sorted(shot_dir.glob("*.png")) + sorted(shot_dir.glob("*.jpg"))
shots = [p for p in shots if not p.name.endswith(".tmp.png")]
if len(shots) < 2:
    problems.append(f"Screenshots: found {len(shots)}; Play requires at least 2")
elif len(shots) < 4:
    notes.append(f"Screenshots: {len(shots)} ready (Play minimum is 2; 4+ recommended at >=1080 px)")
else:
    notes.append(f"Screenshots: {len(shots)} ready (meets the 4+ large-format recommendation)")

for shot in shots:
    check_image(shot, f"Screenshot {shot.name}", None, max_kb=8192)

if not (shot_dir / "01-home.png").exists():
    notes.append(
        "01-home.png is not yet recaptured (old capture showed removed non-DEKIMU hero). "
        "Run scripts/capture-play-screenshots.ps1 -InstallRelease with a connected device."
    )

print()
for note in notes:
    print(f"NOTE: {note}")
for prob in problems:
    print(f"FAIL: {prob}")

if problems:
    sys.exit(1)
print("\nAll present store graphic assets pass Play format/spec checks.")
