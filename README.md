<div align="center">
  <img src="frontend/src/main/resources/images/aurelia-logo.jpeg" alt="Aurelia Roastery logosu" width="150" />
  <h1>Aurelia Roastery</h1>
  <p><strong>Kafenin masa, menü ve sipariş akışlarını tek bir masaüstü uygulamasında yönetin.</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Java-21-b58b42?style=flat-square" alt="Java 21" />
    <img src="https://img.shields.io/badge/JavaFX-21-718c75?style=flat-square" alt="JavaFX 21" />
    <img src="https://img.shields.io/badge/Build-Maven-8a6952?style=flat-square" alt="Maven" />
    <img src="https://img.shields.io/badge/Storage-Text%20files-c8ad68?style=flat-square" alt="Dosya tabanlı saklama" />
  </p>
</div>

---

## Proje hakkında

Aurelia Roastery, bir kafenin günlük operasyonlarını yönetmek için geliştirilen JavaFX masaüstü uygulamasıdır. Admin ürünleri, masaları ve kullanıcıları yönetir; garson masalara sipariş alır ve hesap işlemlerini yürütür; barista siparişlerin hazırlık durumunu takip eder.

Uygulama verileri veritabanı yerine dosyalarda saklar. Ekip tarafından geliştirilen bağlı listeler ve kuyruklar, uygulamanın veri yönetiminde kullanılır.

## Ekranlar

<details>
  <summary><strong>Giriş ve rol seçimi</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/login-page.png" alt="Aurelia giriş ve rol seçimi ekranı" width="85%" />
  </p>
  <p align="center"><em>Admin, garson ve barista giriş ekranları</em></p>
  <p align="center">
    <img src="docs/screenshots/login-admin-page.png" alt="Admin giriş ekranı" width="32%" />
    <img src="docs/screenshots/login-garson-page.png" alt="Garson giriş ekranı" width="32%" />
    <img src="docs/screenshots/login-barista-page.png" alt="Barista giriş ekranı" width="32%" />
  </p>
</details>

<details>
  <summary><strong>Garson: masa seçimi</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/table-page.png" alt="Garson masa seçimi ekranı" width="90%" />
  </p>
  <p align="center">Masaların doluluk durumunu gör, masayı seç ve sipariş akışını başlat.</p>
</details>

<details>
  <summary><strong>Garson: menü, sipariş ve hesap</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/menu-page.png" alt="Ürün görselleriyle menü ekranı" width="90%" />
  </p>
  <p align="center"><em>Ürünleri menüden seçip sepete ekle</em></p>
  <p align="center">
    <img src="docs/screenshots/receip-page.png" alt="Masa sipariş özeti ve hesap ekranı" width="90%" />
  </p>
  <p align="center">Önceki siparişleri ve masa hesabını görüntüle; teslimat sonrası ödeme al ve masayı boşalt.</p>
</details>

<details>
  <summary><strong>Barista: hazırlık kuyruğu</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/barista-page.png" alt="Barista sipariş kuyruğu" width="90%" />
  </p>
  <p align="center">Sipariş ürünlerinin durumlarını yeni, hazırlanıyor, hazır, teslim edildi veya iptal olarak takip et.</p>
</details>

<details>
  <summary><strong>Admin: yönetim paneli</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/management-page.png" alt="Admin yönetim paneli" width="90%" />
  </p>
  <p align="center">Ürün, masa, kullanıcı ve gün sonu raporu modüllerine buradan ulaş.</p>
</details>

<details>
  <summary><strong>Admin: ürün yönetimi ve fotoğraf seçimi</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/add-product-page.png" alt="Admin ürün yönetimi ekranı" width="90%" />
  </p>
  <p align="center">
    <img src="docs/screenshots/add-product-popup.png" alt="Ürün ekleme ve fotoğraf seçme penceresi" width="75%" />
  </p>
  <p align="center">Ürün bilgilerini düzenle, fotoğraf seç ve menü kartlarında göster.</p>
</details>

<details>
  <summary><strong>Admin: masa ve kullanıcı yönetimi</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/add-table-page.png" alt="Admin masa yönetimi" width="48%" />
    <img src="docs/screenshots/add-users-page.png" alt="Admin kullanıcı yönetimi" width="48%" />
  </p>
  <p align="center">
    <img src="docs/screenshots/add-table-popup.png" alt="Masa ekleme penceresi" width="40%" />
    <img src="docs/screenshots/add-users-popup.png" alt="Kullanıcı ekleme penceresi" width="40%" />
  </p>
</details>

<details>
  <summary><strong>Admin: gün sonu raporu</strong></summary>
  <br />
  <p align="center">
    <img src="docs/screenshots/end-of-day-rep-page.png" alt="Gün sonu raporu ekranı" width="90%" />
  </p>
  <p align="center">Günlük ödeme ve sipariş özetini görüntüle, PDF raporu oluştur.</p>
</details>

## Özellikler

- Role göre giriş ve erişim kontrolü
- Ürün ekleme, düzenleme, silme ve fotoğraf seçimi
- Masa ekleme/silme ve garson tarafından doluluk yönetimi
- Masaya sipariş ekleme, açık hesabı ve önceki siparişleri görüntüleme
- Barista için ürün bazında hazırlık kuyruğu ve durum takibi
- Teslim edilmiş siparişler için ödeme alma
- Gün sonu raporu görüntüleme ve PDF dışa aktarma
- Kullanıcı ve rol yönetimi
- Verileri dosyalarda kalıcı saklama

## Teknolojiler

| Alan | Teknoloji |
| --- | --- |
| Dil | Java 21 |
| Masaüstü arayüzü | JavaFX 21 |
| Derleme ve bağımlılıklar | Maven |
| PDF raporu | Apache PDFBox |
| Kalıcılık | Metin dosyaları |
| Veri yönetimi | Projeye özel bağlı listeler ve kuyruklar |

## Çalıştırma

Gerekli olanlar: **JDK 21** ve **Maven**.

Proje kök dizininde uygulamayı başlat:

```powershell
mvn -f frontend/pom.xml javafx:run
```

## Verilerin saklanması

Uygulama dosyaları `data/` klasöründe tutar. Ürün fotoğrafları ürün ID’siyle adlandırılarak `data/products-image/` içine yazılır.

| Dosya/klasör | İçerik |
| --- | --- |
| `data/products.txt` | Ürün ve menü kayıtları |
| `data/users.txt` | Kullanıcılar ve roller |
| `data/tables.txt` | Masa numaraları ve doluluk durumları |
| `data/orders.txt` | Sipariş ve ürün durumları |
| `data/payments.txt` | Ödeme kayıtları |
| `data/reports/` | Oluşturulan raporlar |
| `data/products-image/` | Menüde gösterilen ürün fotoğrafları |

## Proje yapısı

```text
.
├── backend/src/
│   ├── auth/         # İzin kuralları
│   ├── model/        # Ürün, masa, sipariş, ödeme ve kullanıcı modelleri
│   ├── persistence/  # Dosya ve PDF işlemleri
│   ├── service/      # İş kuralları
│   └── structures/   # Projeye özel veri yapıları
├── frontend/src/main/
│   ├── java/app/
│   │   ├── menu/     # Menü bağlantısı
│   │   ├── orders/   # Sipariş ve ödeme bağlantısı
│   │   ├── screens/  # JavaFX ekranları
│   │   └── ui/       # Ortak arayüz bileşenleri
│   └── resources/
│       ├── fonts/
│       ├── images/
│       └── styles/
├── data/
└── docs/screenshots/
```

## Ekip

| Üye | GitHub | Katkı alanı |
| --- | --- | --- |
| Mert Ömer Ezer (Proje Lideri) | [@mertomerezer](https://github.com/mertomerezer) | Proje koordinasyonu, JavaFX arayüzü ve masa yönetimi |
| Halil Keleş | [@keleshalil](https://github.com/keleshalil) | Menü/ürün yönetimi ve dosya işlemleri |
| Emir Sadri Geçgil | [@emirsadri](https://github.com/emirsadri) | Sipariş yönetimi ve barista akışı |
| Musa Tekin | [@Musatekn](https://github.com/Musatekn) | Kullanıcı girişi ve rol izinleri |

<div align="center">
  <sub>Aurelia Roastery ekibi tarafından geliştirildi ☕</sub>
</div>
