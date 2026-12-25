import shutil
from pathlib import Path
from typing import Literal

from PIL import Image

Color_RGBA = tuple[int, int, int, int]


def load_img(path: Path, expected_size: tuple[int, int] | None = None) -> Image.Image:
    if not path.is_file():
        raise FileNotFoundError(f"File not found: {path}")
    img = Image.open(path).convert("RGBA")
    if expected_size is not None and img.size != expected_size:
        raise ValueError(f"Image size mismatch: {img.size} != {expected_size}")
    return img


def color_rgb_brightness(c: Color_RGBA) -> float:
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


TemplatePixelSource = Literal[0, 1, 2, 3] | tuple[int, int]
TemplatePixel = tuple[int, int, TemplatePixelSource]

CornerType = Literal["tl", "tr", "bl", "br"]
Corner = tuple[int, int, CornerType]


def make_corner(x0: int, y0: int, t: CornerType) -> list[TemplatePixel]:
    match t:
        case "tl":
            x1 = x0 + 1
            y1 = y0 + 1
        case "tr":
            x1 = x0 - 1
            y1 = y0 + 1
        case "bl":
            x1 = x0 + 1
            y1 = y0 - 1
        case "br":
            x1 = x0 - 1
            y1 = y0 - 1
        case _:
            raise ValueError("Bad corner")

    return [(x1, y1, (x0, y0)), (x0, y1, 1), (x1, y0, 1), (x0, y0, 3)]


def make_line(x: int, y: int, s: list[TemplatePixelSource]):
    return [(x + i, y, s[i]) for i in range(len(s))]


class TextureTemplate:
    img: Image.Image
    suffix: str
    pixels: list[TemplatePixel]
    output_dir: Path

    def __init__(self, path: Path, output_dir: Path, pixels: list[TemplatePixel]):
        self.img = load_img(path)
        self.suffix = path.stem
        self.pixels = pixels
        self.output_dir = output_dir


class Material:
    colors: tuple[Color_RGBA, Color_RGBA, Color_RGBA, Color_RGBA]
    prefix: str

    def __init__(self, path: Path, prefix: str):
        img = load_img(path, (16, 16))
        pixels = img.load()

        locs = [(1, 0), (10, 2), (4, 15), (14, 15)]
        # Hack because redstone SUCKS
        if "redstone" in str(path):
            locs = [(10, 12), (10, 13), (10, 14), (10, 15)]

        self.colors = tuple(
            sorted(
                [pixels[x, y] for x, y in locs],
                key=color_rgb_brightness,
            )
        )
        self.prefix = prefix


# Load standard chest textures
templates = [
    TextureTemplate(
        Path("./chest.png"),
        Path("./out/entity/chest"),
        [
            # top
            *make_corner(28, 0, "tl"),
            *make_corner(41, 0, "tr"),
            *make_corner(28, 13, "bl"),
            *make_corner(41, 13, "br"),
            # top-sides
            *make_corner(0, 18, "bl"),
            *make_corner(13, 18, "br"),
            *make_corner(14, 18, "bl"),
            *make_corner(27, 18, "br"),
            *make_corner(28, 18, "bl"),
            *make_corner(41, 18, "br"),
            *make_corner(42, 18, "bl"),
            *make_corner(55, 18, "br"),
            # bottom
            *make_corner(14, 19, "tl"),
            *make_corner(27, 19, "tr"),
            *make_corner(14, 32, "bl"),
            *make_corner(27, 32, "br"),
            # bottom-sides
            *make_corner(0, 33, "tl"),
            *make_corner(13, 33, "tr"),
            *make_corner(14, 33, "tl"),
            *make_corner(27, 33, "tr"),
            *make_corner(28, 33, "tl"),
            *make_corner(41, 33, "tr"),
            *make_corner(42, 33, "tl"),
            *make_corner(55, 33, "tr"),
        ],
    ),
    TextureTemplate(
        Path("./chest_left.png"),
        Path("./out/entity/chest"),
        [
            # top
            *make_corner(43, 0, "tr"),
            *make_corner(43, 13, "br"),
            # top-sides
            *make_corner(28, 18, "br"),
            *make_corner(29, 18, "bl"),
            *make_corner(42, 18, "br"),
            *make_corner(43, 18, "bl"),
            # bottom
            *make_corner(28, 19, "tr"),
            *make_corner(28, 32, "br"),
            # bottom-sides
            *make_corner(28, 33, "tr"),
            *make_corner(29, 33, "tl"),
            *make_corner(42, 33, "tr"),
            *make_corner(43, 33, "tl"),
        ],
    ),
    TextureTemplate(
        Path("./chest_right.png"),
        Path("./out/entity/chest"),
        [
            # top
            *make_corner(29, 0, "tl"),
            *make_corner(29, 13, "bl"),
            # top-sides
            *make_corner(0, 18, "bl"),
            *make_corner(13, 18, "br"),
            *make_corner(14, 18, "bl"),
            *make_corner(57, 18, "br"),
            # bottom
            *make_corner(14, 19, "tl"),
            *make_corner(14, 32, "bl"),
            # bottom-sides
            *make_corner(0, 33, "tl"),
            *make_corner(13, 33, "tr"),
            *make_corner(14, 33, "tl"),
            *make_corner(57, 33, "tr"),
        ],
    ),
    TextureTemplate(
        Path("./barrel.png"),
        Path("./out/block"),
        [
            *make_line(0, 3, [3, 3, 2, 2, 3, 3, 3, 3, 2, 2, 2, 2, 3, 3, 3, 2]),
            *make_line(0, 4, [1, 1, 0, 1, 1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0, 0]),
            *make_line(0, 11, [2, 2, 2, 3, 3, 3, 3, 2, 2, 3, 3, 3, 3, 2, 2, 2]),
            *make_line(0, 12, [0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0]),
        ],
    ),
    TextureTemplate(
        Path("./mini_barrel.png"),
        Path("./out/block"),
        [
            *make_line(0, 10, [1, 0, 1, 1, 0, 0, 1, 0]),
            *make_line(0, 13, [0, 0, 1, 1, 0, 1, 1, 0]),
        ],
    ),
]

# Find materials
materials_dir = Path("./materials")
material_file_suffix = "_block.png"
materials_imgs = [
    Material(f, f.name[: -len(material_file_suffix)])
    for f in materials_dir.iterdir()
    if f.is_file() and f.name.endswith(material_file_suffix)
]

# Clear out dir
shutil.rmtree(Path("./out"), ignore_errors=True)

# Generate images
for template in templates:
    template.output_dir.mkdir(parents=True, exist_ok=True)
    for mat in materials_imgs:
        print(mat.prefix, template.suffix)
        out = template.img.copy()
        pixels = out.load()
        for x, y, s in template.pixels:
            if type(s) is tuple:
                pixels[x, y] = pixels[s[0], s[1]]
            else:
                pixels[x, y] = mat.colors[s]

        out.save(template.output_dir.joinpath(f"{mat.prefix}_{template.suffix}.png"))
