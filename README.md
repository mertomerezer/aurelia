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

## Hareketli ekran önizlemeleri

<table>
  <tr>
    <th>Garsondan baristaya sipariş akışı</th>
    <th>Admin gün sonu raporu</th>
  </tr>
  <tr>
    <td><img src="docs/gifs/order-flow-preview.gif" alt="Masa seçimi, menü ve barista fiş ekranlarından sipariş akışı önizlemesi" width="100%" /></td>
    <td><img src="docs/gifs/daily-report-preview.gif" alt="Admin panelinden gün sonu raporu ekranına geçiş önizlemesi" width="100%" /></td>
  </tr>
</table>

<p align="center"><em>GIF’ler README’deki uygulama ekran görüntülerinden oluşturulmuş ekran turu önizlemeleridir.</em></p>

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

## Hızlı iş akışı

1. **Admin** ürünleri, masaları ve kullanıcı hesaplarını hazırlar.
2. **Garson** masayı seçer, sipariş alır ve gerekirse aynı masaya ek sipariş gönderir.
3. **Barista** sipariş ürünlerini tek tek hazırlar ve teslim edildi olarak işaretler.
4. **Garson**, masadaki açık ürünlerin tamamı teslim edilince ödemeyi alır; ardından masayı ayrı işlemle boşaltır.
5. **Admin**, gün sonu raporunda seçilen tarihin ödeme özetini görüntüler ve PDF oluşturur.

### Garsondan baristaya ve ödemeye sipariş akışı

```mermaid
flowchart LR
    A[Garson masa seçer] --> B[Ürünleri sepete ekler]
    B --> C[OrderStore siparişi gönderir]
    C --> D[OrderService siparişi kaydeder ve kuyruğa alır]
    D --> E[Barista ürünleri hazırlar]
    E --> F[Ürünler teslim edildi olarak işaretlenir]
    F --> G{Masadaki açık ürünlerin hepsi teslim edildi mi?}
    G -- Hayır --> F
    G -- Evet --> H[PaymentService ödemeyi kaydeder]
    H --> I[Garson masayı ayrı işlemle boşaltır]
```

## Teknolojiler

| Alan | Teknoloji |
| --- | --- |
| Programlama dili | Java 21 |
| Masaüstü arayüzü | JavaFX 21 |
| Arayüz stilleri | JavaFX CSS (`app.css`) |
| Derleme ve bağımlılık yönetimi | Maven |
| PDF oluşturma | Apache PDFBox |
| Kalıcılık | UTF-8 metin dosyaları |
| Veri yönetimi | Projeye özel bağlı listeler ve kuyruklar |

Arayüz, web sayfası yerine JavaFX’in kendi CSS özellikleriyle stillendirilir. Renk paletleri, yazı tipleri, boşluklar, kartlar ve buton görünümleri [`app.css`](frontend/src/main/resources/styles/app.css) içinde tanımlıdır; `MainApp` bu stylesheet’i JavaFX sahnesine yükler. Frontend, `frontend/pom.xml` içindeki Maven yapılandırmasıyla backend kaynaklarını da derlemeye dahil eder. `MainApp`, servisleri oluşturur, dosya yollarını belirler ve servisleri ilgili ekranlara aktarır. `MenuStore` ve `OrderStore`, JavaFX ekranlarının backend servislerini kullanmasını sağlar.

### Ekranlardan dosyalara mimari akış

```mermaid
flowchart LR
    subgraph UI[JavaFX ekranları]
        Login[LoginScreen]
        Admin[Admin ekranları]
        Waiter[Garson ekranları]
        Barista[BaristaOrdersScreen]
        Report[DailyReportScreen]
    end

    subgraph Bridge[Frontend bağlantıları]
        Main[MainApp]
        MenuStore[MenuStore]
        OrderStore[OrderStore]
    end

    subgraph Services[Backend servisleri]
        Auth[AuthService]
        Product[ProductService]
        Table[TableService]
        Order[OrderService]
        Payment[PaymentService]
        Daily[DailyReportService]
    end

    subgraph Persistence[Dosya ve çıktı işlemleri]
        UserFile[UserFileStore]
        ProductFile[ProductFileManager]
        TableFile[TableFileManager]
        OrderFile[OrderFileManager]
        PaymentFile[PaymentFileManager]
        PdfFile[DailyReportPdfFileManager]
    end

    Login --> Main --> Auth --> UserFile
    Admin --> MenuStore --> Product --> ProductFile
    Admin --> Table --> TableFile
    Waiter --> Table
    Waiter --> OrderStore --> Order --> OrderFile
    Barista --> OrderStore
    OrderStore --> Payment --> PaymentFile
    Payment --> Order
    Report --> Daily --> PaymentFile
    Daily --> Order
    Daily --> PdfFile
```

Ekranlar veriyi doğrudan dosyalara yazmaz. İşlem önce ilgili servise ve özel veri yapısına gider; dosyaya yazma işini persistence sınıfı yürütür. `MainApp` servisleri oluşturup ekranlara verir.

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

## Hızlı başlangıç ve çalıştırma

### Gereksinimler

- JDK 21
- Maven 3.9 veya uyumlu bir sürüm (3.9+ önerilir)
- JavaFX bağımlılıklarını Maven üzerinden indirebilmek için internet bağlantısı (ilk derlemede)

### Terminalden başlatma

1. Depoyu bilgisayarınıza alın ve proje kök dizinini terminalde açın.
2. Java ve Maven kurulumlarını kontrol edin:

```powershell
java -version
mvn -version
```

Java çıktısında 21 sürümünü görmelisiniz. Komutlar tanınmıyorsa JDK/Maven kurulumunu ve `PATH` ayarlarını kontrol edin.

3. Uygulamayı proje kök dizininden başlatın:

```powershell
mvn -f frontend/pom.xml clean javafx:run
```

Maven, JavaFX ve PDFBox bağımlılıklarını çözer, backend kaynaklarını frontend derlemesine ekler ve uygulamayı `app.AppLauncher` sınıfından başlatır. `clean` önceki derleme çıktısını silip temiz bir derleme yapar. Sonraki açılışlarda daha kısa komutu kullanabilirsiniz:

```powershell
mvn -f frontend/pom.xml javafx:run
```

IntelliJ IDEA kullanıyorsanız `frontend/pom.xml` dosyasını Maven projesi olarak açın veya Maven penceresinden yeniden yükleyin. Project SDK ve Maven Runner JRE için JDK 21 seçin; ardından Maven penceresindeki `javafx:run` hedefini çalıştırın. IDE “No JDK for module” uyarısı verirse modül SDK’sını da 21 olarak ayarlayın.

Giriş hesapları `data/users.txt` içindeki kullanıcı kayıtlarından yüklenir. Repodaki varsayılan Admin hesabı için kullanıcı adı `Admin`, parola `123` değeridir. Parola dosyada açık metin olarak değil, PBKDF2 yöntemiyle hashlenmiş biçimde saklanır.

> **Güvenlik uyarısı:** `Admin` / `123` yalnızca ilk kurulum ve demo içindir. Uygulamayı başkalarıyla paylaşmadan önce admin parolasını değiştirin; bu varsayılan parolayı gerçek veya ortak kullanılan ortamlarda bırakmayın.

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

## Branch ve PR akışı

Git geçmişindeki branch adları ve PR birleştirmelerine göre commit akışı aşağıdaki gibidir. Dalların ayrılması ve birleşmesi Git logundaki çizgiler gibi gösterilmiştir.

```mermaid
gitGraph LR:
    commit id: "Proje başlangıcı"
    branch dev
    checkout dev
    commit id: "İlk entegrasyon"

    branch "feature/table-service"
    commit id: "Table Service"
    checkout dev
    merge "feature/table-service" id: "PR #12"

    branch "featureorder-model"
    commit id: "Order modeli"
    checkout dev
    merge "featureorder-model" id: "PR #14"

    checkout main
    merge dev id: "PR #16"

    checkout dev
    branch "feature/user-model"
    commit id: "User modeli"
    checkout dev
    merge "feature/user-model" id: "PR #18"

    branch "feature/order-service"
    commit id: "Order servisi"
    checkout dev
    merge "feature/order-service" id: "PR #19"

    branch "feature/product-model"
    commit id: "Product modeli"
    checkout dev
    merge "feature/product-model" id: "PR #20"

    branch "feature/table-model"
    commit id: "Table modeli"
    checkout dev
    merge "feature/table-model" id: "PR #21"

    branch "feature/frontend"
    commit id: "Frontend"
    checkout dev
    merge "feature/frontend" id: "PR #22"

    branch "feature/payment-service"
    commit id: "Ödeme ve README"
    checkout dev
    merge "feature/payment-service" id: "PR #25"

    checkout main
    merge dev id: "PR #26"
```

`dev`, özellik branch’lerinin PR ile toplandığı entegrasyon branch’idir. Ödeme geliştirmeleri PR #25 ile `dev`'e, güncel `dev` ise PR #26 ile `main`'e birleştirilmiştir. PR #16 grafikte önceki bir `main` birleştirmesi olarak gösterilir. Mermaid GitGraph commit noktalarını ve branch çizgilerini git log görünümüne benzer biçimde gösterir.

### Katkı ve branch kuralları

1. Yeni çalışmaya başlamadan önce `dev` branch’ini güncelleyin ve ondan yeni bir branch açın.
2. Branch adını kısa ve amacını anlatır tutun: `feature/<özellik>`, `fix/<hata>` veya `docs/<dokümantasyon>`.
3. Her branch’te tek bir konuyu tamamlayın; commit mesajı değişikliği açıkça anlatsın.
4. Değişikliği `dev` branch’ine hedeflenen bir pull request ile gönderin. PR açıklamasında yapılanları ve elle doğrulanan akışları yazın; arayüz değişikliklerinde ekran görüntüsü ekleyin.
5. `target/`, kişisel deneme verileri ve makineye özel IDE dosyalarını PR’a eklemeyin. `main` yalnızca ekipçe onaylanan sürüm birleştirmeleri için kullanılır.

## Lisans

Bu depoda proje kodu için henüz bir `LICENSE` dosyası bulunmuyor; bu nedenle kodun yeniden kullanımı ve dağıtımı için açık bir lisans izni tanımlanmamıştır. Lisans eklenene kadar projeyi açık kaynak lisanslı kabul etmeyin. Depoda yer alan fontların lisansları ve bilinen görsel kaynakları aşağıdaki bölümde ayrıca belirtilmiştir.

## Görsel kaynakları ve lisanslar

- **Aurelia logosu:** `frontend/src/main/resources/images/` altındaki proje logosu.
- **Ürün fotoğrafları:** `data/products-image/` altındaki ürün görselleri proje ekibi tarafından uygulamaya eklenmiştir. Orijinal indirme bağlantıları repoda kayıtlı değildir; görselleri yeniden dağıtmadan önce kaynak ve kullanım koşullarını doğrulayın.
- **Uygulama ekran görüntüleri:** `docs/screenshots/` içindeki ekranlar proje ekibi tarafından uygulamadan alınmıştır.
- **Cormorant Garamond:** Cormorant Project Authors tarafından, SIL Open Font License 1.1 ile yayımlanmıştır. Lisans metni [`CormorantGaramond-OFL.txt`](frontend/src/main/resources/fonts/CormorantGaramond-OFL.txt) dosyasındadır.
- **Lato:** Łukasz Dziedzic / tyPoland tarafından, SIL Open Font License 1.1 ile yayımlanmıştır. Lisans metni [`Lato-OFL.txt`](frontend/src/main/resources/fonts/Lato-OFL.txt) dosyasındadır.
- **Noto Sans:** Noto Project Authors tarafından, SIL Open Font License 1.1 ile yayımlanmıştır. Lisans metni [`NotoSans-OFL.txt`](frontend/src/main/resources/fonts/NotoSans-OFL.txt) dosyasındadır.

Font lisans dosyaları font dosyalarıyla birlikte repoda tutulur.

<div align="center">
  <sub>Aurelia Roastery ekibi tarafından geliştirildi ☕</sub>
</div>
