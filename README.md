# Medication Dial
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)

İlaç saatlerini tek bir kadranda takip etmeye yarayan bir web uygulaması. Kullanıcı dozunu onaylar, kaçırdığı dozda hatırlatma alır ve haftasını tek bakışta görür.

> **Durum:** Geliştirme aşamasında. Şu an kayıt olma, giriş ve çıkış çalışıyor. Ana sayfa (`/home`) henüz sabit örnek verilerle hazırlanmış bir tasarım; ilaç ekleme ve doz takibi daha yazılmadı.

## Özellikler

| Özellik | Durum |
| --- | --- |
| Kayıt olma (ad, soyad, e-posta, şifre) | ✅ Çalışıyor |
| E-posta ve şifre ile giriş / çıkış | ✅ Çalışıyor |
| Şifrelerin BCrypt ile saklanması | ✅ Çalışıyor |
| Kullanıcı rolleri (`USER`, `ADMIN`) | ✅ Var, kayıtta herkes `USER` olur |
| Ana sayfa: günlük plan, haftalık uyum, sıradaki doz | 🎨 Sadece tasarım (sabit veri) |
| İlaç ekleme, doz onaylama, 15 dk erteleme | ⏳ Planlanıyor |
| Kaçırılan doz hatırlatması | ⏳ Planlanıyor |
| Google ile giriş | ⏳ Butonu var, henüz çalışmıyor |

## Kullanılan teknolojiler

- Java 17
- Spring Boot 4.1 (Web MVC, Security, Data JPA, Validation)
- Thymeleaf (sayfalar sunucuda oluşturulur)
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
git clone https://github.com/Gulfem93/MedicationTracking.git
cd MedicationTracking
```

### 2. Veritabanını oluşturun

MySQL'de boş bir veritabanı açın:

```sql
CREATE DATABASE medicationtracking;
```

Tabloları elle oluşturmanıza gerek yok. Uygulama ilk açılışta `users` tablosunu kendisi oluşturur (`ddl-auto: update`).

### 3. Veritabanı bağlantısını ayarlayın

Bağlantı bilgileri `src/main/resources/application-{profil}.yml` (`dev` profili) dosyasında:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/medicationtracking
    username: root
    password: <MySQL şifreniz>
```

`username` ve `password` alanlarını kendi MySQL kullanıcınıza göre değiştirin.

### 4. Uygulamayı çalıştırın

```bash
mvn spring-boot:run
```

Ardından tarayıcıda [http://localhost:8080/signup](http://localhost:8080/signup) adresini açın, bir hesap oluşturun ve giriş yapın.

## Sayfalar

| Adres | Açıklama | Giriş gerekli mi? |
| --- | --- | --- |
| `/signup` | Kayıt formu | Hayır |
| `/login` | Giriş formu | Hayır |
| `/home` (ve `/`) | Ana sayfa | Evet |
| `/logout` (POST) | Çıkış yapar, `/login?logout` adresine döner | Evet |

Giriş yapmadan korumalı bir sayfaya gidilirse uygulama `/login` sayfasına yönlendirir.

## Proje yapısı

```
src/main/java/com/example/medicationdial/
├── config/
│   ├── PasswordConfig.java     # BCrypt şifre kodlayıcı
│   └── SecurityConfig.java     # Hangi sayfa kime açık, giriş/çıkış ayarları
├── controller/
│   ├── HomeController.java     # GET /, /home
│   ├── LoginController.java    # GET /login
│   └── SignupController.java   # GET ve POST /signup
├── data/
│   └── UsersData.java          # Formdan gelen kullanıcı verisi
├── enums/
│   └── UserRole.java           # USER, ADMIN
├── models/
│   └── UserModels.java         # "users" tablosu
├── repository/
│   └── UserRepository.java     # Veritabanı sorguları
└── services/
    └── UserService.java        # Kayıt + giriş için kullanıcı bulma

src/main/resources/
├── templates/                  # login.html, signup.html, home.html
├── static/css/                 # login.css, signup.css, home.css
├── application.yml             # Genel ayarlar (aktif profil: dev)
└── application-{profil}.yml         # Geliştirme ortamı: veritabanı bağlantısı
```

## Giriş nasıl çalışıyor?

Giriş işlemini Spring Security yapar. Controller'da `POST /login` metodu yoktur.

1. Login formu e-posta (`userEmail`) ve şifreyi (`userPassword`) `POST /login` adresine gönderir.
2. Spring Security, `UserService.loadUserByUsername` ile kullanıcıyı e-postasına göre bulur.
3. Formdaki şifre, veritabanındaki BCrypt ile şifrelenmiş değerle karşılaştırılır.
4. Doğruysa kullanıcı `/home` adresine, yanlışsa `/login?error` adresine yönlendirilir.

Kayıtta ise `SignupController`, formdaki bilgileri `UserService.register` metoduna verir. Bu metot aynı e-postayla başka kayıt olup olmadığına bakar, şifreyi BCrypt ile şifreler ve kullanıcıyı `USER` rolüyle kaydeder.
