"""Generate the DEKIMU SCHOLAR Play Store feature graphic.

Output: 1024 x 500 24-bit RGB PNG with no alpha channel, as required by Google Play.
Copy avoids price/promotional words (such as "Free") per Play graphic guidelines.
"""

from pathlib import Path
import struct

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "store" / "feature-graphic-1024x500.png"
FONT_DIR = Path("C:/Windows/Fonts")

CREAM = (246, 243, 236)
ORANGE = (238, 118, 32)
NAVY = (14, 40, 56)
SLATE = (43, 85, 110)
AMBER_DARK = (180, 83, 9)


def load_font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    candidates = (
        ["segoeuib.ttf", "arialbd.ttf"]
        if bold
        else ["segoeui.ttf", "arial.ttf"]
    )
    for name in candidates:
        path = FONT_DIR / name
        if path.exists():
            return ImageFont.truetype(str(path), size)
    return ImageFont.load_default(size=size)


def draw_pill(draw: ImageDraw.ImageDraw, x: int, y: int, text: str, bg, fg, border=None) -> int:
    font = load_font(19, bold=True)
    bbox = draw.textbbox((0, 0), text, font=font)
    text_w = bbox[2] - bbox[0]
    text_h = bbox[3] - bbox[1]
    pad_x = 20
    w = text_w + pad_x * 2
    h = 48
    draw.rounded_rectangle((x, y, x + w, y + h), radius=24, fill=bg, outline=border, width=2)
    text_x = x + pad_x - bbox[0]
    text_y = y + (h - text_h) // 2 - bbox[1]
    draw.text((text_x, text_y), text, font=font, fill=fg)
    return x + w


def main() -> None:
    # mode="RGB" guarantees a 24-bit truecolor PNG (color type 2) with no alpha channel.
    img = Image.new("RGB", (1024, 500), CREAM)
    draw = ImageDraw.Draw(img)

    # Left accent bar.
    draw.rectangle((0, 0, 22, 500), fill=ORANGE)

    # Right decorative badge, kept clear of all text (text is constrained to x < 680).
    draw.ellipse((695, 95, 1005, 405), fill=(229, 238, 243))
    draw.ellipse((720, 120, 980, 380), outline=ORANGE, width=8)
    # Simple open-book mark inside the ring.
    draw.polygon([(782, 210), (848, 200), (848, 290), (782, 300)], fill=NAVY)
    draw.polygon([(852, 200), (918, 210), (918, 300), (852, 290)], fill=NAVY)
    draw.polygon([(790, 218), (844, 210), (844, 282), (790, 290)], fill=CREAM)
    draw.polygon([(856, 210), (910, 218), (910, 290), (856, 282)], fill=CREAM)

    # Text block on the left.
    draw.text((72, 70), "DEKIMU SPACE ORGANIZATION", font=load_font(20, bold=True), fill=AMBER_DARK)
    draw.text((68, 108), "DEKIMU SCHOLAR", font=load_font(60, bold=True), fill=NAVY)
    draw.text((72, 202), "Scholarships, fellowships", font=load_font(31), fill=SLATE)
    draw.text((72, 244), "& leadership opportunities", font=load_font(31), fill=SLATE)

    x = 72
    x = draw_pill(draw, x, 374, "Works offline", NAVY, (255, 255, 255)) + 16
    x = draw_pill(
        draw,
        x,
        374,
        "Official links",
        (253, 251, 247),
        NAVY,
        border=(196, 210, 219),
    ) + 16
    x = draw_pill(draw, x, 374, "Save opportunities", (252, 229, 212), (138, 61, 11))

    assert x <= 680, f"Text/pill row extends into decorative zone: {x}"
    rightmost = max(
        draw.textbbox((68, 108), "DEKIMU SCHOLAR", font=load_font(60, bold=True))[2],
        draw.textbbox((72, 244), "& leadership opportunities", font=load_font(31))[2],
        x,
    )
    assert rightmost < 680, f"Text extends too far right: {rightmost}"

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUTPUT, format="PNG", optimize=True)

    header = OUTPUT.read_bytes()[:33]
    assert header[:8] == b"\x89PNG\r\n\x1a\n", "Not a PNG"
    width, height = struct.unpack(">II", header[16:24])
    bit_depth = header[24]
    color_type = header[25]
    assert (width, height, bit_depth, color_type) == (1024, 500, 8, 2), (
        width, height, bit_depth, color_type
    )
    print(f"Wrote {OUTPUT} ({width}x{height}, 24-bit RGB, no alpha, {OUTPUT.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
