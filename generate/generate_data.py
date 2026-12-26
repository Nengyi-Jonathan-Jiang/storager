import shutil
from pathlib import Path
from typing import Literal

# Find materials
materials_dir = Path("./materials")
material_file_suffix = ".txt"
materials_ingredients = [
    (f.read_text().strip().split("\n"), f.name[: -len(material_file_suffix)])
    for f in materials_dir.iterdir()
    if f.is_file() and f.name.endswith(material_file_suffix)
]

# Clear out dir
shutil.rmtree(Path("./out/data"), ignore_errors=True)

# Generate recipes
output_dir = Path("./out/data/storager/recipe")
output_dir.mkdir(parents=True, exist_ok=True)
for (a, b), prefix in materials_ingredients:
    print(prefix)
    output_dir.joinpath(f"{prefix}_chest.json").write_text(f"""{{
  "fabric:load_conditions": [
    {{
      "condition": "fabric:registry_contains",
      "registry": "minecraft:block",
      "values": [
        "storager:{prefix}_chest"
      ]
    }}
  ],
  "type": "minecraft:crafting_shaped",
  "pattern": [
    "...",
    "#C#",
    "..."
  ],
  "key": {{
    ".": "{a}",
    "#": "{b}",
    "C": "minecraft:chest"
  }},
  "result": {{
    "id": "storager:{prefix}_chest",
    "count": 1
  }}
}}""")
    output_dir.joinpath(f"{prefix}_barrel.json").write_text(f"""{{
  "fabric:load_conditions": [
    {{
      "condition": "fabric:registry_contains",
      "registry": "minecraft:block",
      "values": [
        "storager:{prefix}_barrel"
      ]
    }}
  ],
  "type": "minecraft:crafting_shaped",
  "pattern": [
    "...",
    "#C#",
    "..."
  ],
  "key": {{
    ".": "{a}",
    "#": "{b}",
    "C": "minecraft:barrel"
  }},
  "result": {{
    "id": "storager:{prefix}_barrel",
    "count": 1
  }}
}}""")
    output_dir.joinpath(f"{prefix}_mini_barrel.json").write_text(f"""{{
  "fabric:load_conditions": [
    {{
      "condition": "fabric:registry_contains",
      "registry": "minecraft:block",
      "values": [
        "storager:{prefix}_mini_barrel"
      ]
    }}
  ],
  "type": "minecraft:crafting_shapeless",
  "ingredients": [
    "{a}",
    "{a}",
    "minecraft:barrel"
  ],
  "result": {{
    "id": "storager:{prefix}_mini_barrel",
    "count": 2
  }}
}}""")

