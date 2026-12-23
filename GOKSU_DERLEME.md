# Bu fork hakkında

Bu depo, [ghorbelhamdi/buddy-android](https://github.com/ghorbelhamdi/buddy-android) projesinin bir fork'udur. Buddy'yi ben geliştirmedim. Asıl geliştirici Hamdi Ghorbel'dir ve proje Apache 2.0 lisansıyla yayınlanmaktadır.

Bu fork'un amacı, Buddy'yi açık kaynak kodundan kendim derleyip kendi anahtarımla imzalamak ve bu APK'yı paylaşmaktır. 2.9.1.1 sürümünden itibaren küçük eklemeler vardır, aşağıda listelenmiştir.

## Derlenen sürüm

| Bilgi | Değer |
|---|---|
| Sürüm | 2.9.1.2 (versionCode 56102) |
| Kaynak commit | `cba0dd17642475e7bfee8787cf55423b043179d5` (20.12.2026) |
| Çeşit | `github` (bu fork'un release'lerinden kendini günceller) |
| Paket adı | `app.buddy.assistant` |
| İmza sertifikası SHA-256 | `ed3b3c7bcf7d6a264a18f169236d09ecf51e3108b805c379322586ba1be4f285` |
| APK SHA-256 | release sayfasındaki `buddy.apk.sha256` |

## Asıl projeden farkları

- Güncellemeler asıl depodan değil bu fork'un son release'inden gelir (`Updates.java`). APK aynı anahtarla imzalı değilse Android kurmaz.
- `update_buddy` aracı, kullanıcı "Android penceresi olmadan kur" ayarını açtıysa Buddy'nin kendi onay kartını gösterir ve onaydan sonra güncellemeyi arka plan modunun yardımcısıyla kurar.
- `/root/.buddy/autostart.sh` dosyası varsa Buddy'nin hizmeti her başladığında çalıştırılır (`Autostart.java`). Dosya yoksa hiçbir şey olmaz.
- İlk açılışta kurulumdan önce beş ekranlık tanıtım (`TutorialActivity.java`, çizimleri `TourArt.java`). Ayarlar > Yedekleme ve hakkında bölümünden yeniden açılır.
- Kurulum rehberi (`OnboardingActivity.java`): adım çubuğu, telefon markasına göre erişilebilirlik adımları, indirme öncesi bağlantı ve yer kontrolü, Xiaomi/Samsung gibi telefonların ek pil ayarı, sonda eksiklerin listesi. Android 13 ve üstünde Geri artık rehberi kapatmaz, önceki adıma döner. Yeni metinler Türkçe ve İngilizcedir, diğer dillerde İngilizce görünür.
- Sürüm numarası: asıl sürüm + kendi sıra numaram (2.9.1.1). versionCode: asıl kod x 100 + sıra.
- Etiketlerde GitHub Actions derlemesi kapalı, release'ler elle imzalanır.

## Nasıl derlendi

- Android SDK platform 36, build-tools 36.0.0, NDK 27.2.12479018, OpenJDK 21
- Yerel kütüphaneler (proot, talloc, libandroid-shmem, pty yardımcısı, konuşma tanıma ve OpenCL yardımcıları) kaynaktan derlendi: `ANDROID_NDK_HOME=<ndk> native/build.sh`
- APK: `./gradlew assembleGithubRelease`, kendi anahtarımla imzalandı

## Kurmadan önce bilmen gerekenler

- **Resmî Buddy ile aynı anda kurulmaz.** Paket adı aynı ama imza farklı. Telefonda resmî Buddy varsa önce onu kaldırman gerekir.
- **Buddy Engine bu derlemede yok.** Telefonda Qwen4 çalıştıran motor yalnızca resmî GitHub APK'sında bulunur.
- **Güncelleme:** Buddy günde bir kez bu fork'un release'lerine bakar ve yeni sürüm varsa bildirir. Kurulum her zaman telefonda onaylanır.
- **Play Protect engelleyebilir.** Uygulama erişilebilirlik izni kullandığı için Play Protect kurulumu durdurabilir. Kurulum süresince Play Store > Play Protect > ayarlar > "Uygulamaları Play Protect ile tara" kapatılabilir, kurulumdan sonra tekrar açılmalıdır.
- **Erişilebilirlik izni gri görünürse:** Ayarlar > Uygulamalar > Buddy > sağ üstteki ⋮ > "Kısıtlanmış ayarlara izin ver", ardından erişilebilirlik iznini aç.
- Buddy, erişilebilirlik izniyle ekranda gördüğü her şeyi seçtiğin yapay zeka servisine gönderebilir. Bu izni verirken bunu bilerek ver.

## Lisanslar

- Buddy: Apache License 2.0 (`LICENSE`)
- PRoot: GPL-2.0 (`third_party/proot-LICENSE.txt`), kaynağı `third_party/proot` alt modülünde
- talloc ve libandroid-shmem: `third_party/` altındaki lisans dosyaları

## English

This is an unofficial fork of [ghorbelhamdi/buddy-android](https://github.com/ghorbelhamdi/buddy-android). It is based on commit `cba0dd1` (2.9.1) with small changes: updates come from this fork, `update_buddy` can install after a confirmation card, an optional start-up script runs with the service, and first-time users get a short tour and a clearer setup guide. The release APK is built from source (`github` flavor) and signed with my own key, so it cannot be installed over the official Buddy. All credit for Buddy goes to its original author.
