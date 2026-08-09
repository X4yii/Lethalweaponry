import os
import json
base_path = "src/main/resources/assets/lethalweaponry/models/item"
warhammer_files = [f for f in os.listdir(base_path) if f.startswith("warhammer") and f != "warhammer_base.json"]
with open(os.path.join(base_path, "warhammerdiamond.json"), "r") as f:
    base_data = json.load(f)
del base_data["textures"]
for el in base_data.get("elements", []):
    for face, face_data in el.get("faces", {}).items():
        if face_data.get("texture") == "#2":
            face_data["texture"] = "#handle"
        elif face_data.get("texture") == "#3":
            face_data["texture"] = "#head"
with open(os.path.join(base_path, "warhammer_base.json"), "w") as f:
    json.dump(base_data, f, indent=4)
for w_file in warhammer_files:
    if w_file == "warhammer_base.json": continue
    with open(os.path.join(base_path, w_file), "r") as f:
        old_data = json.load(f)
    old_textures = old_data.get("textures", {})
    handle_tex = old_textures.get("2", "blocks/log_oak")
    head_tex = old_textures.get("3", "blocks/iron_block")
    if not handle_tex.startswith("minecraft:") and not handle_tex.startswith("lethalweaponry:"):
        handle_tex = "minecraft:" + handle_tex
    if not head_tex.startswith("minecraft:") and not head_tex.startswith("lethalweaponry:"):
        head_tex = "minecraft:" + head_tex
    new_data = {
        "parent": "lethalweaponry:item/warhammer_base",
        "textures": {
            "handle": handle_tex,
            "head": head_tex
        }
    }
    with open(os.path.join(base_path, w_file), "w") as f:
        json.dump(new_data, f, indent=4)
print("Warhammer models optimized.")