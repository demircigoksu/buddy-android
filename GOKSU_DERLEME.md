# Bu fork hakkında

Bu depo, [ghorbelhamdi/buddy-android](https://github.com/ghorbelhamdi/buddy-android) projesinin bir fork'udur. Buddy'yi ben geliştirmedim. Asıl geliştirici Hamdi Ghorbel'dir ve proje Apache 2.0 lisansıyla yayınlanmaktadır.

Bu fork'un amacı, Buddy'yi açık kaynak kodundan kendim derleyip kendi anahtarımla imzalamak ve bu APK'yı paylaşmaktır. Uygulamanın koduna dokunulmamıştır.

## Derlenen sürüm

| Bilgi | Değer |
|---|---|
| Sürüm | 2.3.14 (versionCode 212) |
| Kaynak commit | `1c2ea7f2b8f6be663ab67f57ebf8bb91743ea0ec` (19.11.2026) |
| Çeşit | `fdroid` (uygulama kendi kendini GitHub'dan güncellemez) |
| Paket adı | `app.buddy.assistant` |
| İmza sertifikası SHA-256 | `ed3b3c7bcf7d6a264a18f169236d09ecf51e3108b805c379322586ba1be4f285` |
| APK SHA-256 | `ef2cc4b68804a52d0d7fe48f3cb910cfb0dbfe087be0ff3f7518aeb4e30c13cb` |

Yaptığım tek değişiklik bu dosyayı eklemektir.

## Nasıl derlendi

- Android SDK platform 36, build-tools 36.0.0, NDK 27.2.12479018, OpenJDK 21
- Yerel kütüphaneler (proot, talloc, libandroid-shmem, pty yardımcısı) kaynaktan derlendi: `ANDROID_NDK_HOME=<ndk> native/build.sh`
- APK: `./gradlew assembleFdroidRelease`, kendi anahtarımla imzalandı

## Kurmadan önce bilmen gerekenler

- **Resmî Buddy ile aynı anda kurulmaz.** Paket adı aynı ama imza farklı. Telefonda resmî Buddy varsa önce onu kaldırman gerekir.
- **Güncellemeler otomatik gelmez.** Yeni sürüm çıktığında bu fork'tan yeni bir release yayınlanması gerekir.
- **Play Protect engelleyebilir.** Uygulama erişilebilirlik izni kullandığı için Play Protect kurulumu durdurabilir. Kurulum süresince Play Store > Play Protect > ayarlar > "Uygulamaları Play Protect ile tara" kapatılabilir, kurulumdan sonra tekrar açılmalıdır.
- **Erişilebilirlik izni gri görünürse:** Ayarlar > Uygulamalar > Buddy > sağ üstteki ⋮ > "Kısıtlanmış ayarlara izin ver", ardından erişilebilirlik iznini aç.
- Buddy, erişilebilirlik izniyle ekranda gördüğü her şeyi seçtiğin yapay zeka servisine gönderebilir. Bu izni verirken bunu bilerek ver.

## Lisanslar

- Buddy: Apache License 2.0 (`LICENSE`)
- PRoot: GPL-2.0 (`third_party/proot-LICENSE.txt`), kaynağı `third_party/proot` alt modülünde
- talloc ve libandroid-shmem: `third_party/` altındaki lisans dosyaları

## English

This is an unofficial fork of [ghorbelhamdi/buddy-android](https://github.com/ghorbelhamdi/buddy-android). The source code is unchanged (commit `1c2ea7f`); the only addition is this file. The release APK is built from source (`fdroid` flavor) and signed with my own key, so it cannot be installed over the official Buddy. All credit for Buddy goes to its original author.
