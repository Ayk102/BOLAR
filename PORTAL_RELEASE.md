# BOLAR — Orbital Torq · Web Portal Yayın Rehberi (itch.io & Newgrounds)

Bu dosya, **BOLAR — Orbital Torq** oyununu **itch.io** ve **Newgrounds** portallarına sıfır sorunla yüklemek için gereken dosyaları, embed ayarlarını ve kopyala-yapıştır mağaza metinlerini içerir.

> **Reklam & Gizlilik Durumu:** Web portallarında (`itch.io`, `Newgrounds`, `GitHub Pages`) AdMob reklamları ve uygulama içi satın alma düğmeleri otomatik olarak **%100 kapalı ve gizlidir**. `localStorage` üçüncü parti iframe engellerine (Safari/Brave/Gizli Mod) karşı korumalıdır; ok tuşları ve `Space` tuşu portal sayfasını kaydırmaz.

---

## 1. Yüklenecek Hazır Dosyalar

| Dosya | Kullanım |
|---|---|
| `dist/bolar-web.zip` | **Ana oyun paketi** (`index.html` doğrudan ZIP kök dizinindedir; `android/` ve `node_modules/` hariçtir). |
| `dist/itch-cover-630x500.jpg` | **itch.io Cover Image** (`630×500`, tam oranlı). |
| `og-cover.jpg` | Sosyal paylaşım / banner / Newgrounds yan görsel (`1200×630`). |
| `icon-512.png` | Newgrounds kare ikon (`512×512`). |

İleride `index.html` dosyasında değişiklik yaptığında ZIP paketini tek komutla yenileyebilirsin:

```bash
npm run web:zip
```

---

## 2. itch.io Yükleme & Embed Ayarları

1. **Create new project** sayfasını aç:
   - **Title:** `BOLAR — Orbital Torq`
   - **Project URL:** `bolar` (veya `bolar-orbital-torq`)
   - **Classification:** `Games`
   - **Kind of project:** **`HTML`**
   - **Pricing:** `No payments` veya `$0 or donate` *(önerilen: `$0 or donate` — tamamen ücretsiz oynanır, isteyen bağış bırakabilir)*
2. **Uploads:** `dist/bolar-web.zip` dosyasını yükle ve **`This file will be played in the browser`** kutusunu işaretle.
3. **Embed options:**
   - **Embed in page:** Seçili
   - **Viewport dimensions:** **`450` × `800`** *(oyunun doğal 9:16 dikey portre oranıyla birebir uyumlu)*
   - **Frame options:**
     - **Mobile friendly:** ✅ Açık
     - **Fullscreen button:** ✅ Açık
     - **Automatically start on page load:** ❌ Kapalı *(Önerilir — ilk tıklama ile Web Audio sesi sorunsuz açılır)*
     - **Enable scrollbars:** ❌ Kapalı
     - **SharedArrayBuffer support:** ❌ Kapalı *(gerekli değil)*
4. **Cover image:** `dist/itch-cover-630x500.jpg` dosyasını yükle.
5. **Genre:** `Action` (veya `Arcade`)
6. **Tags (en fazla 10):**
   `arcade`, `score-attack`, `physics`, `minimalist`, `singleplayer`, `mobile-friendly`, `endless`, `non-euclidean`, `fast-paced`, `short`
7. **Input methods:** `Mouse`, `Touchscreen`, `Keyboard`, `Gamepad`

---

## 3. Newgrounds Yükleme Ayarları

1. **Upload → Game → HTML5** bölümüne gir.
2. **ZIP File:** `dist/bolar-web.zip` yükle (`index.html` kök dizinde otomatik algılanır).
3. **Dimensions:** **`450` × `800`** (Aspect ratio kilidi açık).
4. **Input:** Mouse, Touch, Keyboard, Gamepad.
5. **Icon:** `icon-512.png`.
6. **Genre:** `Arcade` · **Tags:** `arcade`, `score-attack`, `physics`, `spherical-arena`, `minimalist`, `endless`, `boss-fight`, `mobile`.

---

## 4. Kopyala-Yapıştır Mağaza Metinleri (English — Portallar İçin Ana Metin)

### Short Description / Tagline (itch.io kısa açıklama)
> Sling a tethered thermal core across a seamless spherical arena, build mass, and release to detonate. Pure score-attack arcade.

### Full Description (English)

```markdown
**BOLAR — Orbital Torq** is a fast, pure **score-attack arcade** game set on a seamless, **non-Euclidean 2D spherical arena** with no walls and no corners.

Hold to steer your pilot and whip a physics-tethered core into a blazing orbit. Every kill feeds the core's mass—**release to detonate** a massive shockwave, shatter swarms, and chain combos across 5 escalating atmospheric phases and unique phase bosses.

### Pure Arcade Loop
- **Whip & Heat:** Build angular momentum to superheat the core—only a blazing core breaks armored targets and shields.
- **Feed & Detonate:** Stack mass to `4×` to arm the detonation, then **release** to unleash a radial blast. Push all the way to `12×` for a **Planetary Shockwave** that sweeps the entire sphere.
- **Boundless Spherical Arena:** Travel in any direction and wrap smoothly around a tiled geodesic globe—watch the top-right globe radar to read enemy clusters on the far side.
- **5 Unique Phase Bosses + APEX Loop:** Survive the opening rush to face 5 distinct bosses (**Warden, Leviathan, Eclipse, Bastion, Prism**) and enter the high-intensity **APEX** cycle.
- **Instant Restart, Zero Grind:** No upgrades, no meta-grind, no fluff—pure momentum, risk-reward detonation timing, and chasing your next personal best.

### Controls
- **Touch / Mouse:** Drag anywhere to steer & sling the core · **Release** at `4×+` mass to detonate.
- **Keyboard:** `WASD` / `Arrow Keys` to steer · `Space` to detonate · `P` / `Esc` to pause.
- **Gamepad:** Left Stick to steer · `A` / `RT` to detonate · `Start` to pause.
```

---

## 5. Kopyala-Yapıştır Türkçe Metinler (Sosyal Medya / Türkçe Paylaşım)

### Kısa Tanıtım
> Duvarı ve köşesi olmayan küresel bir arenada zincirli çekirdeği savur, alevlendir, kütle topla ve bırakıp patlat. Saf skor-odaklı arcade.

### Uzun Açıklama (Türkçe)

```markdown
**BOLAR — Orbital Torq**, duvarı ve köşesi olmayan, **Öklid dışı 2B küresel arena** üzerinde geçen hızlı ve **saf skor-odaklı bir arcade** oyunudur.

Basılı tutarak pilotu yönlendir, fizik zinciriyle bağlı çekirdeği yörüngeye savur ve alevlendir. Parçaladığın her düşman çekirdeğin kütlesini büyütür — `4×` eşiğine ulaştığında **parmağını/tuşu bırak ve patlat**. `12×` kütleye ulaşarak tüm küreyi süpüren **Gezegen Patlaması**nı tetikle!

### Öne Çıkanlar
- **Savur → Alevlendir → Bırak-Patlat:** Hızlı yörüngeyle alevlenen çekirdek zırhlı ve kalkanlı düşmanları kırar; doğru anda bırakmak tüm sürüyü siler.
- **Kesintisiz Küresel Arena:** Her yöne sonsuzca ilerleyebilen altıgen/beşgen küre yüzeyi ve sağ üstte tüm gezegeni gösteren saydam radar.
- **5 Özgün Faz Boss'u + APEX Döngüsü:** Her fazın kendine has atmosferi, tehditleri ve özgün boss'u; 5. fazdan sonra yüksek tempolu APEX döngüsü.
- **Tek Tıkla Anında Yeniden Başla:** Yükseltme bekleme yok, saf refleks, momentum ve rekor kırma odaklı arcade akışı.

### Kontroller
- **Dokunmatik / Fare:** Sürükleyerek yönlendir ve savur · `4×+` kütlede **bırak ve patlat**.
- **Klavye:** `WASD` / `Ok Tuşları` hareket · `Boşluk (Space)` patlat · `P` / `Esc` duraklat.
- **Gamepad:** Sol Çubuk hareket · `A` / `RT` patlat · `Start` duraklat.
```

---

## 6. Yayın Sonrası Küçük İpucu

Oyunu itch.io'da yayınladıktan sonra oyun içi **"Skoru Paylaş / Share Run"** bağlantısının doğrudan itch.io sayfanı göstermesini istersen, `index.html` içindeki şu satırı kendi itch.io adresinle güncelleyip `npm run web:zip` alman yeterli:

```js
const SHARE_URL = 'https://KULLANICI_ADIN.itch.io/bolar';
```
