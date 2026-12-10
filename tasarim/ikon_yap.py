# -*- coding: utf-8 -*-
"""Mesai Ol simgesi: mor geçişli zemin + beyaz kronometre (mesai dilimi) + yeşil tik rozeti.
Çıktı: tasarim/ikon-1024.png, iOS AppIcon, Android mipmap'leri, Play 512 simgesi, uygulama içi logo."""
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
S = 4096  # 4 kat büyük çiz, sonra küçült


def renk_gecis(boy, renkler):
    kucuk = 256
    im = Image.new("RGB", (kucuk, kucuk))
    p = im.load()
    n = len(renkler) - 1
    for y in range(kucuk):
        for x in range(kucuk):
            t = (x + y) / (2 * (kucuk - 1))
            i = min(int(t * n), n - 1)
            f = t * n - i
            a, b = renkler[i], renkler[i + 1]
            p[x, y] = tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))
    return im.resize((boy, boy), Image.BICUBIC)


def golge(im, kutu, yaricap, u, renk=(0, 40, 40, 110), kay=(16, 26), bulanik=24):
    g = Image.new("RGBA", im.size, (0, 0, 0, 0))
    x0, y0, x1, y1 = kutu
    ImageDraw.Draw(g).rounded_rectangle((x0 + kay[0] * u, y0 + kay[1] * u, x1 + kay[0] * u, y1 + kay[1] * u), yaricap, fill=renk)
    im.alpha_composite(g.filter(ImageFilter.GaussianBlur(bulanik * u)))


def ciz():
    import math
    im = renk_gecis(S, [(124, 110, 255), (79, 70, 229), (40, 34, 120)]).convert("RGBA")
    u = S / 1024
    cx, cy, R = 470 * u, 480 * u, 330 * u
    # gölge + beyaz kadran
    g = Image.new("RGBA", im.size, (0, 0, 0, 0))
    ImageDraw.Draw(g).ellipse((cx - R + 14 * u, cy - R + 28 * u, cx + R + 14 * u, cy + R + 28 * u), fill=(10, 8, 60, 120))
    im.alpha_composite(g.filter(ImageFilter.GaussianBlur(26 * u)))
    d = ImageDraw.Draw(im)
    # üstte kronometre düğmesi
    d.rounded_rectangle((cx - 50 * u, cy - R - 70 * u, cx + 50 * u, cy - R + 10 * u), 22 * u, fill=(255, 255, 255, 255))
    d.ellipse((cx - R, cy - R, cx + R, cy + R), fill=(255, 255, 255, 255))
    # mesai dilimi (saat 5'ten 8'e mor dilim)
    R1 = R - 40 * u
    d.pieslice((cx - R1, cy - R1, cx + R1, cy + R1), -90 + 150, -90 + 240, fill=(196, 190, 255, 255))
    # saat çizgileri
    for i in range(12):
        a = math.radians(i * 30 - 90)
        r0, r1 = R - 34 * u, R - (80 if i % 3 == 0 else 60) * u
        d.line((cx + r0 * math.cos(a), cy + r0 * math.sin(a), cx + r1 * math.cos(a), cy + r1 * math.sin(a)),
               fill=(60, 52, 160, 255), width=int((18 if i % 3 == 0 else 10) * u))
    # akrep (8'e) ve yelkovan (12'ye)
    def kol(aci, boy, kal, renk):
        a = math.radians(aci - 90)
        d.line((cx, cy, cx + boy * math.cos(a), cy + boy * math.sin(a)), fill=renk, width=int(kal * u))
        d.ellipse((cx + boy * math.cos(a) - kal / 2 * u, cy + boy * math.sin(a) - kal / 2 * u, cx + boy * math.cos(a) + kal / 2 * u, cy + boy * math.sin(a) + kal / 2 * u), fill=renk)
    kol(240, 165 * u, 34, (40, 34, 120, 255))
    kol(0, 225 * u, 24, (79, 70, 229, 255))
    d.ellipse((cx - 30 * u, cy - 30 * u, cx + 30 * u, cy + 30 * u), fill=(40, 34, 120, 255))
    # yeşil tik rozeti (sağ alt)
    bx, by, BR = 742 * u, 752 * u, 168 * u
    g = Image.new("RGBA", im.size, (0, 0, 0, 0))
    ImageDraw.Draw(g).ellipse((bx - BR + 8 * u, by - BR + 20 * u, bx + BR + 8 * u, by + BR + 20 * u), fill=(10, 8, 60, 130))
    im.alpha_composite(g.filter(ImageFilter.GaussianBlur(18 * u)))
    d = ImageDraw.Draw(im)
    d.ellipse((bx - BR, by - BR, bx + BR, by + BR), fill=(255, 255, 255, 255))
    R2 = 138 * u
    yesil = renk_gecis(int(2 * R2), [(74, 222, 128), (22, 163, 74), (21, 128, 61)]).convert("RGBA")
    maske = Image.new("L", yesil.size, 0)
    ImageDraw.Draw(maske).ellipse((0, 0, yesil.size[0] - 1, yesil.size[1] - 1), fill=255)
    im.paste(yesil, (int(bx - R2), int(by - R2)), maske)
    d = ImageDraw.Draw(im)
    d.line((bx - 62 * u, by + 2 * u, bx - 16 * u, by + 50 * u, bx + 70 * u, by - 52 * u), fill=(255, 255, 255, 255), width=int(34 * u), joint="curve")
    return im

def yaz(im, boy, yol):
    os.makedirs(os.path.dirname(yol), exist_ok=True)
    im.resize((boy, boy), Image.LANCZOS).convert("RGB").save(yol, optimize=True)
    print(yol)


if __name__ == "__main__":
    im = ciz()
    yaz(im, 1024, os.path.join(KOK, "tasarim", "ikon-1024.png"))
    yaz(im, 1024, os.path.join(KOK, "iosApp", "Sources", "Assets.xcassets", "AppIcon.appiconset", "ikon-1024.png"))
    yaz(im, 512, os.path.join(KOK, "magaza", "play", "simge_512.png"))
    yaz(im, 256, os.path.join(KOK, "composeApp", "src", "commonMain", "composeResources", "drawable", "logo.png"))
    res = os.path.join(KOK, "composeApp", "src", "androidMain", "res")
    for ad, boy in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        yaz(im, boy, os.path.join(res, "mipmap-" + ad, "ic_launcher.png"))
