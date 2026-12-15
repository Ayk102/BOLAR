# BOLAR — Android (Capacitor + AdMob + Play Billing) Kurulum & Yayın Rehberi

## 1. Günlük Geliştirme Akışı
Kök dizindeki `index.html` hem **GitHub Pages** hem de **Android** için tek kaynaktır. Oyunda değişiklik yaptığınızda Android projesini tek komutla güncelleyebilirsiniz:

```bash
npm run cap:sync
```

Bu komut `scripts/sync-web.mjs` ile güncel web dosyalarını `www/` klasörüne alır ve `npx cap sync android` ile `android/` içine aktarır.

---

## 2. Test APK Alma (2 Seçenek)

### Seçenek A — Android Studio Olmadan (GitHub Actions — 1 Tık)
1. GitHub deponuzda **Actions → Build Android APK (BOLAR) → Run workflow** butonuna tıklayın.
2. İşlem tamamlandığında `BOLAR-debug-apk` dosyasını indirip telefonunuza kurabilirsiniz.
3. Reklamlar **Google resmi Test ID'leri** ile açılır (hesap ban riski sıfırdır).

### Seçenek B — Yerel Android Studio (Önerilen Play Store Yayın Yolu)
1. [Android Studio](https://developer.android.com/studio) kurun (Java 21 JBR ve Android SDK dahili gelir).
2. Projeyi açın:
   ```bash
   npm run cap:sync
   npm run cap:open
   ```
3. Android Studio içinde Gradle senkronizasyonu bittikten sonra telefonunuzu bağlayıp **Run** (▶) ile doğrudan test edin.

---

## 3. Google Play Store Yayını Öncesi Değiştirilecek 3 Yer

> **Önemli:** Geliştirme boyunca Google'ın resmi test ID'leri aktif kalmalıdır. Yalnızca Play Store'a imzalı `.aab` yüklemeden önce aşağıdaki 3 yeri kendi hesap bilgilerinizle değiştirin:

1. **AdMob Uygulama Kimliği (App ID)** — `android/app/src/main/res/values/strings.xml`
   ```xml
   <string name="admob_app_id">ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY</string>
   ```
2. **AdMob Reklam Birimleri & Test Modu** — `index.html` (`AD_CONFIG`)
   - `testMode: false`
   - `android.interstitial`: kendi Geçiş (Interstitial) ID'niz
   - `android.rewarded`: kendi Ödüllü (Rewarded) ID'niz
3. **Google Play Console Ürün & Gizlilik Ayarları**
   - **Monetize → Products → One-time products** altında ürün kimliğini tam olarak **`bolar_remove_ads`** olarak oluşturun ve etkinleştirin.
   - **App content → Privacy policy** alanına şunu girin:
     `https://ayk102.github.io/BOLAR/privacy.html`
   - **Data safety / Advertising ID** formunda AdMob için `AD_ID` kullanımını (Advertising / Analytics) işaretleyin.
   - **Build → Generate Signed App Bundle / APK → Android App Bundle (.aab)** ile imzalı paketi oluşturun (`.jks` anahtar dosyanızı asla GitHub'a yüklemeyin — `.gitignore` tarafından korunur).
