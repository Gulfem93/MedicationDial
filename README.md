# Medication Dial
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)

İlaç saatlerini tek bir kadranda takip etmeye yarayan bir web uygulaması. Kullanıcı dozunu onaylar, kaçırdığı dozda hatırlatma alır ve haftasını tek bakışta görür.

> **Durum:** Geliştirme aşamasında. Kayıt olma, giriş/çıkış ve ilaç ekleme çalışıyor. Ana sayfadaki günlük plan, haftalık uyum ve ilaç listesi henüz sabit örnek verilerle gösteriliyor; eklenen ilaçlar veritabanına kaydediliyor ama listede görünmüyor.

## Özellikler

| Özellik | Durum |
| --- | --- |
| Kayıt olma (ad, soyad, e-posta, şifre) | ✅ Çalışıyor |
| E-posta ve şifre ile giriş / çıkış | ✅ Çalışıyor |
| Şifrelerin BCrypt ile saklanması | ✅ Çalışıyor |
| Kullanıcı rolleri (`USER`, `ADMIN`) | ✅ Var, kayıtta herkes `USER` olur |
| Sol menü ve üst barda giriş yapan kullanıcının adı ve baş harfleri | ✅ Çalışıyor |
| İlaç ekleme paneli (ad, form, doz, renk, saatler, günler, onay aralığı, not, stok takibi) | ✅ Çalışıyor, ilaç kullanıcıya bağlı kaydedilir |
| Özel 404 ve 500 hata sayfaları | ✅ Çalışıyor |
| Ana sayfa: günlük plan, haftalık uyum, sıradaki doz, ilaç listesi | 🎨 Sadece tasarım (sabit veri) |
| Eklenen ilaçları listeleme, düzenleme, silme | ⏳ Planlanıyor |
| Doz onaylama, 15 dk erteleme | ⏳ Planlanıyor |
| Kaçırılan doz ve stok azaldı hatırlatması | ⏳ Planlanıyor |
| Google ile giriş | ⏳ Butonu var, henüz çalışmıyor |

## Kullanılan teknolojiler

- Java 17
- Spring Boot 4.1 (Web MVC, Security, Data JPA, Validation)
- Thymeleaf (sayfalar sunucuda oluşturulur, ortak parçalar `fragments/` altında)
- MySQL
- Lombok
- Maven

## Kurulum

### Gereksinimler

- JDK 17 veya üstü
- Maven 3.9 veya üstü
- Çalışan bir MySQL sunucusu (varsayılan: `localhost:3306`)

### 1. Projeyi indirin

```bash
git clone https://github.com/Gulfem93/MedicationDial.git
cd MedicationDial
```

### 2. Geliştirme profili yapılandırmasını oluşturun

`application.yml` içinde `dev` profili aktif. Spring Boot bu profilin ayarlarını `src/main/resources/application-{profil}.yml` dosyasından okur. `{profil}` yerine `dev` yazarak bu dosyayı oluşturun (veritabanı şifresi içerdiği için depoda yer almaz):

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/medicationdial?createDatabaseIfNotExist=true
    username: root
    password: <MySQL şifreniz>
```

`username` ve `password` alanlarını kendi MySQL kullanıcınıza göre değiştirin.

Veritabanını elle açmanıza gerek yok: `createDatabaseIfNotExist=true` sayesinde `medicationdial` veritabanı yoksa oluşturulur. Tablolar da ilk açılışta otomatik oluşur (`ddl-auto: update`).

### 3. Uygulamayı çalıştırın

```bash
mvn spring-boot:run
```

Ardından tarayıcıda [http://localhost:8080/signup](http://localhost:8080/signup) adresini açın, bir hesap oluşturun ve giriş yapın. İlaç eklemek için sol menüdeki **+Append Medication** butonunu kullanın.

## Sayfalar

| Adres | Açıklama | Giriş gerekli mi? |
| --- | --- | --- |
| `/signup` | Kayıt formu | Hayır |
| `/login` | Giriş formu | Hayır |
| `/home` (ve `/`) | Ana sayfa | Evet |
| `/addMedications` (GET) | Ana sayfayı, sağdan açılan "Yeni ilaç ekle" paneliyle gösterir | Evet |
| `/addMedications` (POST) | İlacı kaydeder, `/home?medicationAdded` adresine döner ("İlaç eklendi." bildirimi) | Evet |
| `/logout` (POST) | Çıkış yapar, `/login?logout` adresine döner | Evet |

Giriş yapmadan korumalı bir sayfaya gidilirse uygulama `/login` sayfasına yönlendirir. Olmayan bir adrese gidilirse `error/404.html`, sunucu hatasında `error/500.html` gösterilir.

## Veritabanı tabloları

| Tablo | İçerik |
| --- | --- |
| `users` | Kullanıcılar (ad, soyad, e-posta, BCrypt şifre, rol) |
| `medications` | İlaçlar; her ilaç `usersid` ile bir kullanıcıya bağlı |
| `medication_dose_times` | Bir ilacın günlük alım saatleri |
| `medication_days` | "Belirli günler" seçilen ilaçların günleri |

## Proje yapısı

```
src/main/java/com/example/medicationdial/
├── config/
│   ├── PasswordConfig.java          # BCrypt şifre kodlayıcı
│   └── SecurityConfig.java          # Hangi sayfa kime açık, giriş/çıkış ayarları
├── controller/
│   ├── AddMedicationController.java # GET ve POST /addMedications
│   ├── HomeController.java          # GET /, /home
│   ├── LoginController.java         # GET /login
│   ├── SignupController.java        # GET ve POST /signup
│   └── SidebarModelAdvice.java      # Kullanıcı adı, baş harfler ve tarihi her sayfaya ekler
├── data/
│   ├── MedicationData.java          # İlaç formundan gelen veri + doğrulama kuralları
│   └── UsersData.java               # Kayıt/giriş formundan gelen kullanıcı verisi
├── enums/
│   ├── IntakeTiming.java            # Aç karnına, tok karnına, yemekle, yatmadan önce
│   ├── MedicationColor.java         # İlaç rengi (teal, purple, yellow, blue, pink)
│   ├── MedicationDosageForm.java    # Tablet, kapsül, damla, şurup, krem
│   ├── ScheduleType.java            # Her gün, belirli günler, gerektiğinde
│   └── UserRole.java                # USER, ADMIN
├── models/
│   ├── MedicationModels.java        # "medications" tablosu
│   └── UserModels.java              # "users" tablosu
├── repository/
│   ├── MedicationRepository.java
│   └── UserRepository.java
└── services/
    ├── MedicationService.java       # İlacı giriş yapan kullanıcıya bağlayıp kaydeder
    └── UserService.java             # Kayıt + giriş için kullanıcı bulma

src/main/resources/
├── templates/
│   ├── auth/                        # login.html, signup.html
│   ├── pages/                       # home.html
│   ├── layout/                      # main.html
│   ├── fragments/                   # head, navbar, sidebar
│   │   └── medication/              # add-form.html (ilaç ekleme paneli), list.html
│   └── error/                       # 404.html, 500.html
├── static/
│   ├── css/                         # login, signup, home, addMedication, error
│   └── js/                          # addMedication.js (saat ekleme, gün seçimi vb.)
├── application.yml                  # Genel ayarlar (aktif profil: dev)
└── application-{profil}.yml              # Depoda yok, kendiniz oluşturursunuz (bkz. Kurulum)
```

## Giriş nasıl çalışıyor?

Giriş işlemini Spring Security yapar. Controller'da `POST /login` metodu yoktur.

1. Login formu e-posta (`userEmail`) ve şifreyi (`userPassword`) `POST /login` adresine gönderir.
2. Spring Security, `UserService.loadUserByUsername` ile kullanıcıyı e-postasına göre bulur.
3. Formdaki şifre, veritabanındaki BCrypt ile şifrelenmiş değerle karşılaştırılır.
4. Doğruysa kullanıcı `/home` adresine, yanlışsa `/login?error` adresine yönlendirilir.

Kayıtta ise `SignupController`, formdaki bilgileri `UserService.register` metoduna verir. Bu metot aynı e-postayla başka kayıt olup olmadığına bakar, şifreyi BCrypt ile şifreler ve kullanıcıyı `USER` rolüyle kaydeder.

## İlaç ekleme nasıl çalışıyor?

İlaç ekleme ayrı bir sayfa değildir; ana sayfanın üstünde sağdan açılan bir paneldir.

1. `GET /addMedications`, `pages/home.html`'i `showAddMedication` bayrağıyla döndürür; panel (`fragments/medication/add-form.html`) açık gelir. Formda örnek olarak 09:00 ve 21:00 saatleri hazır gelir.
2. Form `POST /addMedications` adresine gönderilir ve `MedicationData` üzerindeki kurallarla doğrulanır:
   - İlaç adı boş olamaz (en fazla 100 karakter).
   - "Gerektiğinde" dışındaki planlarda en az bir saat girilmeli.
   - "Belirli günler" seçildiyse en az bir gün seçilmeli.
   - Stok takibi açıksa eldeki miktar girilmeli.
3. Hata varsa panel, girilen değerler ve hata mesajlarıyla tekrar açılır.
4. Hata yoksa `MedicationService.create` ilacı giriş yapan kullanıcıya bağlar; boş saatleri atar, aynı saati tekrar kaydetmez ve saatleri sıralar. Ardından `/home?medicationAdded` adresine yönlendirir.
