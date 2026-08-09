import numpy as np
from PIL import Image, ImageDraw, ImageFilter
import math
size = 256
img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)
cx, cy = size // 2, size // 2
r_outer = size // 2 - 10
r_inner = size // 2 - 50
for x in range(size):
    for y in range(size):
        dx = x - cx
        dy = y - cy
        dist = math.sqrt(dx**2 + dy**2)
        angle = math.atan2(dy, dx)
        if -math.pi/2 < angle < math.pi/2 and r_inner < dist < r_outer:
            center_r = (r_outer + r_inner) / 2
            thickness = (r_outer - r_inner) / 2
            dist_from_center = abs(dist - center_r)
            angle_fade = max(0, 1.0 - abs(angle) / (math.pi/2))
            thick_fade = max(0, 1.0 - (dist_from_center / thickness)**2)
            intensity = angle_fade * thick_fade
            if intensity > 0:
                a = int(intensity * 255)
                if intensity > 0.8:
                    r, g, b = 255, 150, 150
                else:
                    r, g, b = 200, 10, 10
                current_pixel = img.getpixel((x,y))
                if a > current_pixel[3]:
                    img.putpixel((x, y), (r, g, b, a))
for i in range(100):
    px = np.random.randint(cx, size)
    py = np.random.randint(0, size)
    r = np.random.randint(1, 4)
    dx = px - cx
    dy = py - cy
    dist = math.sqrt(dx**2 + dy**2)
    angle = math.atan2(dy, dx)
    if -math.pi/2 < angle < math.pi/2 and dist < size//2:
        draw.ellipse((px-r, py-r, px+r, py+r), fill=(180, 0, 0, 200))
img = img.filter(ImageFilter.GaussianBlur(1.5))
img.save('src/main/resources/assets/lethalweaponry/textures/particle/slash.png')
print("Generated slash.png")