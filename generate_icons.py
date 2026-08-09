import os
from PIL import Image, ImageDraw

def create_ground_slam_icon(path):
    img = Image.new('RGBA', (24, 24), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Draw hammer head
    draw.rectangle([8, 4, 16, 12], fill=(120, 120, 120, 255), outline=(50, 50, 50, 255))
    # Draw hammer handle
    draw.rectangle([11, 12, 13, 18], fill=(139, 69, 19, 255))
    
    # Draw shockwave (reddish)
    draw.ellipse([4, 18, 20, 22], outline=(255, 50, 50, 255), width=2)
    draw.ellipse([2, 16, 22, 24], outline=(200, 30, 30, 200), width=1)
    
    img.save(path)

def create_skybreaker_icon(path):
    img = Image.new('RGBA', (24, 24), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Draw player silhouette leaping (cyan/blue)
    draw.ellipse([10, 4, 14, 8], fill=(200, 230, 255, 255)) # Head
    draw.rectangle([11, 8, 13, 14], fill=(100, 200, 255, 255)) # Body
    
    # Draw up-arrows/wind lines
    draw.line([6, 14, 6, 8], fill=(50, 150, 255, 200), width=1)
    draw.line([6, 8, 8, 10], fill=(50, 150, 255, 200), width=1)
    
    draw.line([18, 16, 18, 10], fill=(50, 150, 255, 200), width=1)
    draw.line([18, 10, 16, 12], fill=(50, 150, 255, 200), width=1)
    
    # Central large arrow pointing up
    draw.polygon([(12, 0), (16, 4), (13, 4), (13, 6), (11, 6), (11, 4), (8, 4)], fill=(255, 255, 255, 255))
    
    img.save(path)

if __name__ == "__main__":
    base_dir = "/home/x4yi/Documents/X4 Mods/LethalWeaponry/src/main/resources/assets/lethalweaponry/textures/gui"
    os.makedirs(base_dir, exist_ok=True)
    
    create_ground_slam_icon(os.path.join(base_dir, "ground_slam_icon.png"))
    create_skybreaker_icon(os.path.join(base_dir, "skybreaker_icon.png"))
    print("Icons generated successfully.")
