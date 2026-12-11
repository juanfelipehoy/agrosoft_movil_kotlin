from PIL import Image, ImageDraw, ImageFilter
import os
from collections import deque
import numpy as np

ROOT = r'C:\Users\juanf\Desktop\Agromovil'
ARTE = os.path.join(ROOT, 'icono movil', 'icono_agro.jpeg')
RES = os.path.join(ROOT, 'composeApp', 'src', 'androidMain', 'res')

arte = Image.open(ARTE).convert('RGB')
W, H = arte.size
arr = np.asarray(arte).astype(np.int16)

# 1) Fondo blanco: solo se vuelve transparente lo que es casi blanco Y
#    esta conectado con el borde (flood fill). Asi no se come nada del arte.
cerca_blanco = arr.min(axis=2) > 215
visitado = np.zeros((H, W), dtype=bool)
cola = deque()
for x in range(W):
    for y in (0, H - 1):
        if cerca_blanco[y, x] and not visitado[y, x]:
            visitado[y, x] = True
            cola.append((y, x))
for y in range(H):
    for x in (0, W - 1):
        if cerca_blanco[y, x] and not visitado[y, x]:
            visitado[y, x] = True
            cola.append((y, x))

while cola:
    y, x = cola.popleft()
    for ny, nx in ((y-1,x),(y+1,x),(y,x-1),(y,x+1)):
        if 0 <= ny < H and 0 <= nx < W and cerca_blanco[ny, nx] and not visitado[ny, nx]:
            visitado[ny, nx] = True
            cola.append((ny, nx))

alpha = np.where(visitado, 0, 255).astype(np.uint8)
alpha_img = Image.fromarray(alpha, 'L').filter(ImageFilter.GaussianBlur(1.0))
arte_rgba = arte.convert('RGBA')
arte_rgba.putalpha(alpha_img)
bbox = arte_rgba.getchannel('A').getbbox()
print('arte bbox:', bbox)

# 2) Fondo adaptive: verde casi negro con degradado sutil (contrasta con el arte)
def fondo(size):
    img = Image.new('RGB', (size, size))
    d = ImageDraw.Draw(img)
    top, bot = (10, 26, 18), (3, 10, 7)
    for y in range(size):
        t = y / (size - 1)
        c = tuple(int(top[i] + (bot[i] - top[i]) * t) for i in range(3))
        d.line([(0, y), (size, y)], fill=c)
    return img.convert('RGBA')

def arte_en_canvas(canvas, frac):
    lado = int(canvas * frac)
    a = arte_rgba.resize((lado, lado), Image.LANCZOS)
    capa = Image.new('RGBA', (canvas, canvas), (0, 0, 0, 0))
    capa.paste(a, ((canvas - lado) // 2, (canvas - lado) // 2), a)
    return capa

def mascara_redondeada(size, frac=0.20):
    m = Image.new('L', (size, size), 0)
    ImageDraw.Draw(m).rounded_rectangle(
        [0, 0, size - 1, size - 1], radius=int(size * frac), fill=255
    )
    return m

DENS = {'mdpi': 1.0, 'hdpi': 1.5, 'xhdpi': 2.0, 'xxhdpi': 3.0, 'xxxhdpi': 4.0}

for nombre, f in DENS.items():
    d = os.path.join(RES, f'mipmap-{nombre}')
    os.makedirs(d, exist_ok=True)

    # Adaptive: fondo + arte como foreground (~80% del canvas, dentro de zona segura)
    c = int(108 * f)
    fondo(c).save(os.path.join(d, 'ic_launcher_background.png'))
    arte_en_canvas(c, 0.80).save(os.path.join(d, 'ic_launcher_foreground.png'))

    # Legacy 48dp: arte completo con esquinas redondeadas
    c48 = int(48 * f)
    icono = arte_rgba.resize((c48, c48), Image.LANCZOS)
    icono.putalpha(mascara_redondeada(c48, 0.20))
    icono.save(os.path.join(d, 'ic_launcher.png'))
    icono.save(os.path.join(d, 'ic_launcher_round.png'))
    print(nombre, 'ok')
