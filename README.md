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

Aurelia Roastery, bir kafenin günlük operasyonlarını tek bir JavaFX masaüstü uygulamasından yönetmek için geliştirilmiştir. Uygulama; kullanıcı girişini, menü ve ürünleri, masa durumlarını, sipariş hazırlığını, ödemeleri ve gün sonu raporlarını bir araya getirir.

Uygulama üç role göre çalışır: admin ürünleri, masaları ve kullanıcıları yönetir; garson masalara sipariş alır, teslimat ve hesap akışını yürütür; barista sipariş ürünlerinin hazırlık durumlarını günceller. Kalıcı veriler veritabanı yerine `data/` klasöründeki metin dosyalarında saklanır. Bellekteki kayıtlar ekip tarafından geliştirilen bağlı listeler ve kuyruklarla yönetilir.

## Uygulamayı geliştirenler

| Üye | GitHub | Sorumluluklar |
| --- | --- | --- |
| **Mert Ömer Ezer — Proje Lideri** | [@mertomerezer](https://github.com/mertomerezer) | Proje koordinasyonu, JavaFX arayüzü, masa yönetimi, ödeme akışı ve gün sonu raporu |
| **Halil Keleş** | [@keleshalil](https://github.com/keleshalil) | Menü/ürün yönetimi ve ürün dosyası işlemleri |
| **Emir Sadri Geçgil** | [@emirsadri](https://github.com/emirsadri) | Sipariş yönetimi ve barista hazırlık akışı |
| **Musa Tekin** | [@Musatekn](https://github.com/Musatekn) | Kullanıcı girişi, parola doğrulama ve rol izinleri |

## Kullanılan veri yapıları

Uygulama koleksiyon sınıfları yerine proje için yazılmış düğüm tabanlı listeler ve kuyruklar kullanır.

| Modül | Veri yapısı ve düğüm | Kullanım |
| --- | --- | --- |
| Menü/ürün | `ProductLinkedList` · `ProductNode` | Ürün ekleme, arama, güncelleme, silme, kategoriye göre filtreleme ve ad/fiyata göre sıralama |
| Masa | `CafeTableList` · `TableNode` | Masa ekleme, numarayla arama, doluluk güncelleme ve boş masayı silme |
| Sipariş | `OrderList` · `OrderListNode` | Sipariş ekleme, ID/masa/durum araması, açık siparişi bulma ve oluşturulma zamanına göre sıralama |
| Sipariş ürünleri | `OrderItemList` · `OrderItemNode` | Sipariş içindeki ürünleri ekleme, bulma ve silme; ürün toplamını hesaplama |
| Barista sipariş kuyruğu | `OrderQueue` · `OrderQueueNode` | Siparişleri FIFO düzeninde kuyruğa alma, sıradaki siparişi görme ve çıkarma |
| Barista ürün görevleri | `KitchenItemTaskQueue` · `KitchenItemTaskNode` | Hazırlanacak ürün görevlerini FIFO tutma; iptal edilen sipariş/ürün görevlerini kuyruktan çıkarma veya miktarı azaltma |
| Kullanıcı/rol | `UserLinkedList` · `UserNode` | Kullanıcı ekleme, kullanıcı adı/ID ile arama ve kullanıcı silme |
| Ödeme | `PaymentLinkedList` · `PaymentNode` | Ödeme kayıtlarını tutma ve ödeme ID’siyle arama |

Servis katmanı bu yapıları kullanır: `ProductService`, `TableService`, `OrderService`, `AuthService` ve `PaymentService`. Dosya okuma/yazma işlemleri ayrı persistence sınıflarındadır. JavaFX ekranları servisleri `MainApp` üzerinden alır; `MenuStore` ve `OrderStore` ürün/sipariş ekranlarıyla backend servisleri arasındaki frontend köprüleridir.

## Uygulama ekranları

### Giriş ve rol seçimi

<p align="center">
  <img src="docs/screenshots/login-page.png" alt="Aurelia giriş ve rol seçimi ekranı" width="86%" />
</p>

<p align="center"><em>Admin, garson ve barista için role özgü renk temaları</em></p>

<p align="center">
  <img src="docs/screenshots/login-admin-page.png" alt="Admin giriş ekranı" width="30%" />
  <img src="docs/screenshots/login-garson-page.png" alt="Garson giriş ekranı" width="30%" />
  <img src="docs/screenshots/login-barista-page.png" alt="Barista giriş ekranı" width="30%" />
</p>

### Garson: masa seçimi

<p align="center">
  <img src="docs/screenshots/table-page.png" alt="Garson masa seçimi ekranı" width="88%" />
</p>

<p align="center">Masaların doluluk durumunu gör, masa hesabını incele ve sipariş akışını başlat.</p>

### Garson: menü, sipariş ve hesap

<p align="center">
  <img src="docs/screenshots/menu-page.png" alt="Ürün fotoğraflarıyla menü ekranı" width="88%" />
</p>

<p align="center"><em>Ürün fotoğraflarını incele ve ürünleri sepete ekle</em></p>

<p align="center">
  <img src="docs/screenshots/receip-page.png" alt="Masa sipariş özeti ve hesap ekranı" width="82%" />
</p>

<p align="center">Önceki siparişleri ve masa hesabını görüntüle. Tüm ürünler teslim edilince ödeme al; masayı ayrı işlemle boşalt.</p>

### Barista: hazırlık kuyruğu

<p align="center">
  <img src="docs/screenshots/barista-page.png" alt="Barista sipariş kuyruğu" width="88%" />
</p>

<p align="center">Sipariş ürünlerini yeni, hazırlanıyor, hazır, teslim edildi veya iptal durumlarında takip et.</p>

### Admin: yönetim paneli

<p align="center">
  <img src="docs/screenshots/management-page.png" alt="Admin yönetim paneli" width="88%" />
</p>

<p align="center">Ürün, masa, kullanıcı ve gün sonu raporu modüllerine buradan ulaş.</p>

### Admin: ürün yönetimi ve fotoğraf seçimi

<p align="center">
  <img src="docs/screenshots/add-product-page.png" alt="Admin ürün yönetimi ekranı" width="88%" />
</p>

<p align="center">
  <img src="docs/screenshots/add-product-popup.png" alt="Ürün ekleme ve fotoğraf seçme penceresi" width="42%" />
</p>

<p align="center">Ürün adı, kategori, fiyat ve satış durumunu düzenle; JPG, JPEG veya PNG fotoğraf seç.</p>

### Admin: masa ve kullanıcı yönetimi

<p align="center">
  <img src="docs/screenshots/add-table-page.png" alt="Admin masa yönetimi" width="44%" />
  <img src="docs/screenshots/add-users-page.png" alt="Admin kullanıcı yönetimi" width="44%" />
</p>

<p align="center">
  <img src="docs/screenshots/add-table-popup.png" alt="Masa ekleme penceresi" width="30%" />
  <img src="docs/screenshots/add-users-popup.png" alt="Kullanıcı ekleme penceresi" width="30%" />
</p>

### Admin: gün sonu raporu

<p align="center">
  <img src="docs/screenshots/end-of-day-rep-page.png" alt="Gün sonu raporu ekranı" width="88%" />
</p>

<p align="center">Tarih seçerek o günün ödeme ve sipariş özetini incele, PDF raporu oluştur.</p>

## Özellikler

### Admin

- Ürün ekleme, düzenleme, silme ve satış durumunu değiştirme
- Ürün fotoğrafı seçme; fotoğrafı ürün ID’sine göre `data/products-image/` altında saklama
- Masa kayıtlarını ekleme ve silme
- Kullanıcı oluşturma, kullanıcı bilgilerini/rollerini güncelleme ve kullanıcı silme
- Seçilen tarihin gün sonu ödeme raporunu görüntüleme ve PDF dışa aktarma

### Garson

- Masaları ve doluluk durumlarını görüntüleme
- Masayı dolu/boş duruma getirme
- Masaya yeni sipariş veya ek sipariş oluşturma
- Önceki siparişleri, ürün durumlarını ve açık hesap toplamını görüntüleme
- Sipariş ürününü iptal etme; teslim edilmiş ürünleri takip etme
- Masadaki sipariş ürünleri teslim edilince ödeme alma; ödeme sonrası masayı ayrı olarak boşaltma

### Barista

- Masalara gelen siparişleri ve ürün bazındaki durumları görüntüleme
- Ürünleri tek tek hazırlanıyor, hazır ve teslim edildi durumlarına ilerletme
- İptal edilen ürünleri kuyruktan çıkarma

### Ödeme ve gün sonu raporu

- Ödeme yalnızca masadaki açık sipariş ürünleri teslim edildiğinde alınabilir.
- İptal edilmiş ürünler ödeme toplamına eklenmez.
- Ödeme kaydı masa numarası, tutar ve zaman bilgisini tutar; ödeme türü (nakit/kart) kaydedilmez.
- Ödeme alındığında ödeme kaydı `payments.txt` dosyasına, siparişlerin ödeme bağlantısı `orders.txt` dosyasına yazılır.
- Masa boşaltma, ödeme işleminden ayrı yürütülür.
- Gün sonu raporu seçilen günün ödeme kayıtlarından tahsilat toplamı, ödeme adedi ve ilgili sipariş adedini hesaplar; PDF olarak dışa aktarır.

## Teknolojiler

| Alan | Teknoloji |
| --- | --- |
| Programlama dili | Java 21 |
| Masaüstü arayüzü | JavaFX 21 |
| Derleme ve bağımlılık yönetimi | Maven |
| PDF oluşturma | Apache PDFBox |
| Kalıcılık | UTF-8 metin dosyaları |
| Veri yönetimi | Projeye özel bağlı listeler ve kuyruklar |

Frontend, `frontend/pom.xml` içindeki Maven yapılandırmasıyla backend kaynaklarını da derlemeye dahil eder. `MainApp`, servisleri oluşturur, dosya yollarını belirler ve servisleri ilgili ekranlara aktarır. `MenuStore` ve `OrderStore`, JavaFX ekranlarının backend servislerini kullanmasını sağlar.

## Verilerin saklanması

Uygulama verileri proje kökündeki `data/` klasöründe tutar. Açılışta dosyalar ilgili servisler tarafından özel veri yapılarına yüklenir; kullanıcı işlemleri önce bu yapılarda uygulanır, sonra ilgili dosyaya kaydedilir. Ürün fotoğrafları ürün ID’siyle adlandırılır.

| Dosya/klasör | Saklanan veri ve biçim |
| --- | --- |
| `data/products.txt` | Virgülle ayrılmış ürün ID’si, ad, kategori, fiyat ve satış durumu |
| `data/users.txt` | Sekmeyle ayrılmış kullanıcı ID’si, Base64 kodlu kullanıcı adı/görünen ad, rol ve kodlanmış parola özeti; parola özeti PBKDF2 ile üretilir |
| `data/tables.txt` | Her satırda `masaNo,doluMu` biçiminde masa kaydı |
| `data/orders.txt` | `ORDER`, `ITEM` ve `TASK` kayıtlarıyla sipariş, sipariş ürünü ve hazırlık görevleri |
| `data/payments.txt` | `ÖDEME|id|masaNo|tutar|tarih-saat` biçiminde ödeme kayıtları |
| `data/products-image/` | Ürün ID’siyle eşleşen `.jpg`, `.jpeg` veya `.png` ürün fotoğrafları |
| `data/reports/` | Oluşturulan gün sonu PDF raporları |

Örnek dosya adları uygulama açıldığında/yazma işlemleri yapılınca oluşturulabilir. Masa dosyası yoksa masa listesi boş başlar; ürün dosyası yoksa menü boş başlar. Kullanıcı girişi için `data/users.txt` içinde en az bir geçerli kullanıcı kaydı bulunmalıdır. Uygulama verileri kullandıkça bu dosyaları günceller. `data/` içindeki kişisel veya deneme verilerini paylaşmadan önce kontrol edin.

## Çalıştırma

### Gereksinimler

- JDK 21
- Maven 3.9 veya uyumlu bir sürüm
- JavaFX bağımlılıklarını Maven üzerinden indirebilmek için internet bağlantısı (ilk derlemede)

### Terminalden başlatma

Komutu repository kök dizininde çalıştırın:

```powershell
mvn -f frontend/pom.xml clean javafx:run
```

Maven, JavaFX bağımlılıklarını ve `frontend/pom.xml` tarafından backend kaynakları için eklenen kaynak klasörünü kullanarak uygulamayı derler ve `app.AppLauncher` sınıfından başlatır. `clean` önceki derleme çıktısını silip temiz bir derleme yapar. Daha sonraki çalıştırmalarda isterseniz `clean` olmadan şu komutu kullanabilirsiniz:

```powershell
mvn -f frontend/pom.xml javafx:run
```

IDE üzerinden açarken Maven projesi olarak `frontend/pom.xml` dosyasını yükleyin ve modül için JDK 21 seçin. Maven JavaFX eklentisinin `javafx:run` hedefini çalıştırın; `MainApp` sınıfını modül yoluna elle eklemek gerekmez.

İlk giriş bilgileri `data/users.txt` içindeki kullanıcı kayıtlarına bağlıdır. Yeni/temiz bir çalışma kopyasında bu dosyada geçerli bir kullanıcı yoksa giriş yapılamaz; uygulama için bir admin kaydı oluşturulmalıdır.

## Proje yapısı

```text
.
├── backend/src/
│   ├── auth/         # Rol ve izin kuralları
│   ├── model/        # Ürün, masa, sipariş, ödeme, rapor ve kullanıcı modelleri
│   ├── persistence/  # Metin dosyası ve PDF işlemleri
│   ├── service/      # İş kuralları ve uygulama servisleri
│   └── structures/   # Özel bağlı listeler, kuyruklar ve düğümler
├── frontend/
│   ├── pom.xml       # JavaFX, PDFBox ve backend kaynak bağlantısı
│   └── src/main/
│       ├── java/app/
│       │   ├── menu/     # Ürün ekranlarının MenuStore bağlantısı
│       │   ├── orders/   # Sipariş ekranlarının OrderStore bağlantısı
│       │   ├── screens/  # JavaFX ekranları
│       │   └── ui/       # Ortak arayüz bileşenleri
│       └── resources/
│           ├── fonts/
│           ├── images/
│           └── styles/
├── data/             # Çalışma zamanı verileri ve ürün görselleri
└── docs/screenshots/ # README uygulama ekran görüntüleri
```

<div align="center">
  <sub>Aurelia Roastery ekibi tarafından geliştirildi ☕</sub>
</div>
