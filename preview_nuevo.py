from PIL import Image, ImageDraw
import os

ROOT = r'C:\Users\juanf\Desktop\Agromovil'
RES = os.path.join(ROOT, 'composeApp', 'src', 'androidMain', 'res')
OUT = os.path.join(ROOT, 'preview_icono_nuevo.png')

# Componer como el launcher: background + foreground -> mascara
bg = Image.open(os.path.join(RES, 'mipmap-xxxhdpi', 'ic_launcher_background.png')).convert('RGBA')
fg = Image.open(os.path.join(RES, 'mipmap-xxxhdpi', 'ic_launcher_foreground.png')).convert('RGBA')
icono = Image.alpha_composite(bg, fg)
S = icono.width

legacy = Image.open(os.path.join(RES, 'mipmap-xxxhdpi', 'ic_launcher.png')).convert('RGBA')

SHEET = 1400
sheet = Image.new('RGB', (SHEET, 900), (24, 30, 27))
d = ImageDraw.Draw(sheet)
try:
    from PIL import ImageFont
    font = ImageFont.truetype('arial.ttf', 24)
except Exception:
    font = ImageFont.load_default()

def poner(img, x, y, tam, etiqueta):
    r = img.resize((tam, tam), Image.LANCZOS)
    sheet.paste(r, (x, y), r)
    d.text((x, y + tam + 12), etiqueta, fill=(230, 240, 234), font=font)

# 1) circulo (launcher tipico)
circ = icono.copy()
m = Image.new('L', (S, S), 0)
ImageDraw.Draw(m).ellipse([0, 0, S-1, S-1], fill=255)
circ.putalpha(m)
poner(circ, 60, 60, 400, 'Adaptive - mascara circular')

# 2) squircle
sq = icono.copy()
m2 = Image.new('L', (S, S), 0)
ImageDraw.Draw(m2).rounded_rectangle([0,0,S-1,S-1], radius=int(S*0.22), fill=255)
sq.putalpha(m2)
poner(sq, 540, 60, 400, 'Adaptive - squircle')

# 3) legacy redondeado (redimensionado al canvas de preview)
lg = legacy.resize((S, S), Image.LANCZOS)
m3 = Image.new('L', (S, S), 0)
ImageDraw.Draw(m3).rounded_rectangle([0,0,S-1,S-1], radius=int(S*0.20), fill=255)
lg.putalpha(m3)
poner(lg, 1020, 60, 400, 'Legacy Android <8')

# 4) el arte solo con transparencia (sin fondo)
arte = fg  # foreground ya tiene el arte con transparencia sobre canvas oscuro
# mejor: arte recortado? mostramos el legacy sin mascara sobre fondo gris para ver bordes
checker = Image.new('RGBA', (S, S), (60, 60, 60, 255))
# convertir legacy a tamaño S
lg2 = legacy.resize((S, S), Image.LANCZOS)
comp = Image.alpha_composite(checker, lg2)
m4 = Image.new('L', (S, S), 0)
ImageDraw.Draw(m4).rounded_rectangle([0,0,S-1,S-1], radius=int(S*0.20), fill=255)
comp.putalpha(m4)
poner(comp, 250, 480, 400, 'Detalle: esquinas redondeadas')

# 5) circulo del legacy
lgc = legacy.resize((S, S), Image.LANCZOS)
mc = Image.new('L', (S, S), 0)
ImageDraw.Draw(mc).ellipse([0,0,S-1,S-1], fill=255)
lgc.putalpha(mc)
poner(lgc, 700, 480, 400, 'Legacy - circulo')

sheet.save(OUT)
print('guardado:', OUT)
