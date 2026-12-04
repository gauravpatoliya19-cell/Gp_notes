import os
from PIL import Image, ImageDraw, ImageFont

def create_gp_notes_logo(size=512):
    # Create RGBA canvas
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # 1. Background Squircle with smooth gradient
    radius = int(size * 0.22)
    # Draw gradient in squircle
    for y in range(size):
        # Vertical gradient from Indigo (#312E81) to Purple/Rose (#6366F1 to #4F46E5)
        factor = y / size
        r = int(49 + (99 - 49) * factor)
        g = int(46 + (102 - 46) * factor)
        b = int(129 + (241 - 129) * factor)
        draw.line([(0, y), (size, y)], fill=(r, g, b, 255))

    # Mask to rounded rectangle (squircle)
    mask = Image.new("L", (size, size), 0)
    mask_draw = ImageDraw.Draw(mask)
    margin = int(size * 0.04)
    mask_draw.rounded_rectangle([margin, margin, size - margin, size - margin], radius=radius, fill=255)
    
    # Apply squircle mask
    gradient_img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    gradient_img.paste(img, (0, 0), mask=mask)
    img = gradient_img
    draw = ImageDraw.Draw(img)

    # Subtle inner border glow
    draw.rounded_rectangle([margin, margin, size - margin, size - margin], radius=radius, outline=(255, 255, 255, 45), width=max(2, int(size * 0.012)))

    # 2. Main Notepad Card
    pad_left = int(size * 0.20)
    pad_top = int(size * 0.18)
    pad_right = int(size * 0.80)
    pad_bottom = int(size * 0.82)
    pad_radius = int(size * 0.08)

    # Notepad drop shadow
    shadow_offset = int(size * 0.025)
    draw.rounded_rectangle(
        [pad_left, pad_top + shadow_offset, pad_right, pad_bottom + shadow_offset],
        radius=pad_radius,
        fill=(0, 0, 0, 70)
    )

    # Notepad white page
    draw.rounded_rectangle(
        [pad_left, pad_top, pad_right, pad_bottom],
        radius=pad_radius,
        fill=(255, 255, 255, 255)
    )

    # 3. Yellow Header Band (Signature ColorNote / Notepad style)
    band_height = int(size * 0.14)
    # Yellow band clipped to top of notepad
    band_mask = Image.new("L", (size, size), 0)
    band_mask_draw = ImageDraw.Draw(band_mask)
    band_mask_draw.rounded_rectangle([pad_left, pad_top, pad_right, pad_bottom], radius=pad_radius, fill=255)
    
    band_layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    band_layer_draw = ImageDraw.Draw(band_layer)
    band_layer_draw.rectangle([pad_left, pad_top, pad_right, pad_top + band_height], fill=(245, 158, 11, 255)) # Warm Gold
    img.paste(band_layer, (0, 0), mask=band_mask)
    draw = ImageDraw.Draw(img)

    # Spiral binding punch holes or 3 decorative dots on header
    dot_radius = int(size * 0.016)
    dot_y = pad_top + band_height // 2
    for i in range(4):
        dot_x = pad_left + int((pad_right - pad_left) * (0.2 + i * 0.2))
        draw.ellipse([dot_x - dot_radius, dot_y - dot_radius, dot_x + dot_radius, dot_y + dot_radius], fill=(255, 255, 255, 230))

    # 4. Notepad Ruled Lines
    line_start_x = pad_left + int(size * 0.07)
    line_end_x = pad_right - int(size * 0.07)
    line_color = (226, 232, 240, 255) # Soft slate
    line_width = max(2, int(size * 0.008))

    for line_idx in range(4):
        ly = pad_top + band_height + int((pad_bottom - (pad_top + band_height)) * (0.28 + line_idx * 0.20))
        draw.line([(line_start_x, ly), (line_end_x, ly)], fill=line_color, width=line_width)

    # 5. Bold "GP" Monogram
    # Try loading bold truetype font or draw crisp geometry
    try:
        font_path = "C:/Windows/Fonts/segoeuib.ttf"
        font = ImageFont.truetype(font_path, int(size * 0.24))
        gp_text = "GP"
        # Draw text shadow
        draw.text((pad_left + int(size * 0.095), pad_top + band_height + int(size * 0.045)), gp_text, font=font, fill=(30, 41, 59, 230))
    except Exception:
        # Fallback geometric G & P
        pass

    # 6. Golden Security Padlock / Shield Badge at bottom-right
    badge_cx = pad_right - int(size * 0.04)
    badge_cy = pad_bottom - int(size * 0.04)
    badge_r = int(size * 0.12)

    # Badge shadow & circle
    draw.ellipse([badge_cx - badge_r + 2, badge_cy - badge_r + 4, badge_cx + badge_r + 2, badge_cy + badge_r + 4], fill=(0, 0, 0, 80))
    draw.ellipse([badge_cx - badge_r, badge_cy - badge_r, badge_cx + badge_r, badge_cy + badge_r], fill=(16, 185, 129, 255)) # Emerald Green security
    draw.ellipse([badge_cx - badge_r, badge_cy - badge_r, badge_cx + badge_r, badge_cy + badge_r], outline=(255, 255, 255, 200), width=max(2, int(size * 0.01)))

    # Padlock graphic inside emerald circle
    lock_w = int(badge_r * 0.8)
    lock_h = int(badge_r * 0.65)
    lock_left = badge_cx - lock_w // 2
    lock_top = badge_cy - int(badge_r * 0.15)
    
    # Shackle (arc)
    shackle_r = int(lock_w * 0.32)
    shackle_cx = badge_cx
    shackle_top = lock_top - int(shackle_r * 1.3)
    draw.arc([shackle_cx - shackle_r, shackle_top, shackle_cx + shackle_r, shackle_top + shackle_r * 2], start=180, end=360, fill=(255, 255, 255, 255), width=max(2, int(size * 0.016)))
    
    # Body
    draw.rounded_rectangle([lock_left, lock_top, lock_left + lock_w, lock_top + lock_h], radius=int(size * 0.02), fill=(255, 255, 255, 255))
    
    # Keyhole
    draw.ellipse([badge_cx - int(size * 0.012), lock_top + int(lock_h * 0.28), badge_cx + int(size * 0.012), lock_top + int(lock_h * 0.52)], fill=(16, 185, 129, 255))

    return img

def create_round_logo(size=512):
    img = create_gp_notes_logo(size)
    mask = Image.new("L", (size, size), 0)
    mask_draw = ImageDraw.Draw(mask)
    margin = int(size * 0.04)
    mask_draw.ellipse([margin, margin, size - margin, size - margin], fill=255)
    round_img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    round_img.paste(img, (0, 0), mask=mask)
    return round_img

def main():
    base_res = "C:/notes/app/src/main/res"
    sizes = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }

    # Generate master 512x512
    master = create_gp_notes_logo(512)
    master_round = create_round_logo(512)

    # Save to web preview
    os.makedirs("C:/notes/web_preview/images", exist_ok=True)
    master.save("C:/notes/web_preview/images/gp_notes_logo.png", "PNG")
    print("Saved master logo to web_preview/images/gp_notes_logo.png")

    for folder, s in sizes.items():
        folder_path = os.path.join(base_res, folder)
        os.makedirs(folder_path, exist_ok=True)
        
        # Resample with high-quality Lanczos filter
        resized = master.resize((s, s), Image.Resampling.LANCZOS)
        resized.save(os.path.join(folder_path, "ic_launcher.png"), "PNG")

        resized_round = master_round.resize((s, s), Image.Resampling.LANCZOS)
        resized_round.save(os.path.join(folder_path, "ic_launcher_round.png"), "PNG")
        print(f"Saved {s}x{s} icons in {folder}")

if __name__ == "__main__":
    main()
