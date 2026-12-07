"""Sanal telefonda uygulamayı açıp her ekranın görüntüsünü alır (GitHub Actions'ta çalışır)."""
import os, re, subprocess, sys, time

PAKET = "com.ozbereketbal.uygulama"
APK = "androidApp/build/outputs/apk/debug/androidApp-debug.apk"
CIKTI = "ekranlar"
os.makedirs(CIKTI, exist_ok=True)

def adb(*a, cikti=False):
    r = subprocess.run(["adb", *a], capture_output=True)
    return r.stdout if cikti else r.returncode

def bekle(sn):
    time.sleep(sn)

sayac = [0]
def foto(ad):
    sayac[0] += 1
    yol = f"{CIKTI}/{sayac[0]:02d}-{ad}.png"
    with open(yol, "wb") as f:
        f.write(adb("exec-out", "screencap", "-p", cikti=True))
    print("foto", yol, flush=True)

def ekran_boyutu():
    s = adb("shell", "wm", "size", cikti=True).decode()
    w, h = re.findall(r"(\d+)x(\d+)", s)[-1]
    return int(w), int(h)

W, H = ekran_boyutu()

def kaydir(oran=0.55):
    x = W // 2
    adb("shell", "input", "swipe", str(x), str(int(H * 0.78)), str(x), str(int(H * (0.78 - oran))), "450")
    bekle(1.8)

def yukari_kaydir():
    for _ in range(8):
        adb("shell", "input", "swipe", str(W // 2), str(int(H * 0.3)), str(W // 2), str(int(H * 0.85)), "200")
    bekle(1)

def dugumler():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("exec-out", "cat", "/sdcard/ui.xml", cikti=True).decode("utf8", "replace")
    return re.findall(r'<node [^>]*?(?:text|content-desc)="([^"]*)"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml), xml

def dokun(metin, tam=True, son=False):
    for _ in range(3):
        _, xml = dugumler()
        adaylar = []
        for m in re.finditer(r'<node ([^>]*)>', xml):
            nit = m.group(1)
            t = re.search(r' text="([^"]*)"', nit); d = re.search(r'content-desc="([^"]*)"', nit)
            b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', nit)
            degerler = [x.group(1) for x in (t, d) if x]
            if not b: continue
            if any((v == metin) if tam else (metin in v) for v in degerler):
                x1, y1, x2, y2 = map(int, b.groups())
                adaylar.append(((x1 + x2) // 2, (y1 + y2) // 2))
        if adaylar:
            x, y = adaylar[-1] if son else adaylar[0]
            adb("shell", "input", "tap", str(x), str(y))
            bekle(2)
            return True
        bekle(2)
    print("bulunamadı:", metin, flush=True)
    return False

def aciklamaya_dokun(parca):
    _, xml = dugumler()
    for m in re.finditer(r'<node ([^>]*)>', xml):
        nit = m.group(1)
        d = re.search(r'content-desc="([^"]*)"', nit)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', nit)
        if d and b and parca in d.group(1):
            x1, y1, x2, y2 = map(int, b.groups())
            if (y2 - y1) > 300:
                adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
                bekle(3)
                return True
    print("açıklama bulunamadı:", parca, flush=True)
    return False

def kaydirarak_dokun(metin, deneme=8):
    for _ in range(deneme):
        if dokun(metin):
            return True
        kaydir(0.4)
    return False

# Kurulum ve açılış
print("ekran", W, H, flush=True)
adb("install", "-r", APK)
adb("shell", "pm", "grant", PAKET, "android.permission.POST_NOTIFICATIONS")
adb("shell", "am", "start", "-n", f"{PAKET}/.MainActivity")
bekle(15)

# Vitrin
foto("vitrin")
for i in range(6):
    kaydir()
    foto(f"vitrin-{i+1}")

# Ballar
yukari_kaydir()
dokun("Ballar")
bekle(4)
foto("ballar")
for i in range(5):
    kaydir()
    foto(f"ballar-{i+1}")

# Tam ekran fotoğraf
yukari_kaydir()
kaydir(0.25)
if aciklamaya_dokun("Bal"):
    foto("galeri-1")
    adb("shell", "input", "swipe", str(int(W * 0.85)), str(H // 2), str(int(W * 0.15)), str(H // 2), "250")
    bekle(3)
    foto("galeri-2")
    adb("shell", "input", "swipe", str(int(W * 0.85)), str(H // 2), str(int(W * 0.15)), str(H // 2), "250")
    bekle(3)
    foto("galeri-3")
    adb("shell", "input", "keyevent", "4")
    bekle(2)

# Sepete ürün ekle
yukari_kaydir()
if kaydirarak_dokun("Sepete Ekle"):
    foto("sepete-eklendi")

# Fırsatlar
dokun("Fırsatlar")
bekle(3)
foto("firsatlar")
for i in range(4):
    kaydir()
    foto(f"firsatlar-{i+1}")

# Sepet
dokun("Sepet", son=True)
bekle(3)
foto("sepet")
for i in range(6):
    kaydir()
    foto(f"sepet-{i+1}")

print("bitti", flush=True)
