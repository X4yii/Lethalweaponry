import os
import json
base_path = "src/main/resources/assets/lethalweaponry/models/item"
katana_files = [f for f in os.listdir(base_path) if f.startswith("katana") and f != "katana_base.json"]
katana_base = {
    "parent": "item/generated",
    "display": {
        "thirdperson_righthand": { "rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85] },
        "thirdperson_lefthand": { "rotation": [0, -90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85] },
        "firstperson_righthand": { "rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68] },
        "firstperson_lefthand": { "rotation": [0, -90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68] },
        "ground": { "translation": [0, 2.0, 0], "scale": [0.5, 0.5, 0.5] },
        "gui": { "rotation": [0, 0, -45], "translation": [0, 0, 0], "scale": [0.6, 0.6, 0.6] }
    },
    "elements": [
        {
            "name": "Handle",
            "from": [7.5, 0.0, 7.5],
            "to": [8.5, 6.0, 8.5],
            "faces": {
                "north": {"uv": [0, 0, 1, 6], "texture": "#handle"},
                "east": {"uv": [0, 0, 1, 6], "texture": "#handle"},
                "south": {"uv": [0, 0, 1, 6], "texture": "#handle"},
                "west": {"uv": [0, 0, 1, 6], "texture": "#handle"},
                "up": {"uv": [0, 0, 1, 1], "texture": "#handle"},
                "down": {"uv": [0, 0, 1, 1], "texture": "#handle"}
            }
        },
        {
            "name": "Guard",
            "from": [7.0, 6.0, 6.5],
            "to": [9.0, 6.5, 9.5],
            "faces": {
                "north": {"uv": [0, 0, 2, 0.5], "texture": "#guard"},
                "east": {"uv": [0, 0, 3, 0.5], "texture": "#guard"},
                "south": {"uv": [0, 0, 2, 0.5], "texture": "#guard"},
                "west": {"uv": [0, 0, 3, 0.5], "texture": "#guard"},
                "up": {"uv": [0, 0, 2, 3], "texture": "#guard"},
                "down": {"uv": [0, 0, 2, 3], "texture": "#guard"}
            }
        },
        {
            "name": "Blade",
            "from": [7.75, 6.5, 7.5],
            "to": [8.25, 26.0, 8.5],
            "faces": {
                "north": {"uv": [0, 0, 0.5, 16], "texture": "#blade"},
                "east": {"uv": [0, 0, 1, 16], "texture": "#blade"},
                "south": {"uv": [0, 0, 0.5, 16], "texture": "#blade"},
                "west": {"uv": [0, 0, 1, 16], "texture": "#blade"},
                "up": {"uv": [0, 0, 0.5, 1], "texture": "#blade"}
            }
        },
        {
            "name": "BladeTip",
            "from": [7.75, 26.0, 8.0],
            "to": [8.25, 27.5, 8.5],
            "faces": {
                "north": {"uv": [0, 0, 0.5, 1.5], "texture": "#blade"},
                "east": {"uv": [0, 0, 0.5, 1.5], "texture": "#blade"},
                "south": {"uv": [0, 0, 0.5, 1.5], "texture": "#blade"},
                "west": {"uv": [0, 0, 0.5, 1.5], "texture": "#blade"},
                "up": {"uv": [0, 0, 0.5, 0.5], "texture": "#blade"}
            }
        }
    ]
}
with open(os.path.join(base_path, "katana_base.json"), "w") as f:
    json.dump(katana_base, f, indent=4)
material_map = {
    "katanadiamond.json": ("minecraft:blocks/log_oak", "minecraft:blocks/obsidian", "minecraft:blocks/diamond_block"),
    "katanairon.json": ("minecraft:blocks/log_oak", "minecraft:blocks/obsidian", "minecraft:blocks/iron_block"),
    "katanagold.json": ("minecraft:blocks/log_oak", "minecraft:blocks/obsidian", "minecraft:blocks/gold_block"),
    "katanastone.json": ("minecraft:blocks/log_oak", "minecraft:blocks/obsidian", "minecraft:blocks/stone"),
    "katanawood.json": ("minecraft:blocks/log_oak", "minecraft:blocks/obsidian", "minecraft:blocks/planks_oak")
}
for k_file in katana_files:
    if k_file not in material_map:
        continue
    handle_tex, guard_tex, blade_tex = material_map[k_file]
    new_data = {
        "parent": "lethalweaponry:item/katana_base",
        "textures": {
            "handle": handle_tex,
            "guard": guard_tex,
            "blade": blade_tex
        }
    }
    with open(os.path.join(base_path, k_file), "w") as f:
        json.dump(new_data, f, indent=4)
print("Katana models generated and optimized.")