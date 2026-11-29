# EV COCKPIT V2 — U1 PLANNER MIGRATION MANIFEST

**Rol:** Principal Android Automotive Systems Architect, Senior Kotlin/Compose Engineer
**Tarih:** 29 Kasım 2026
**Branch:** `feature/u1-unified-baseline-20261129` (base: A0b `50bdda2`)
**Hedef:** EV Cockpit 0.8.0 Unified Baseline
**Model:** MODEL_UNVERIFIED

---

## AMAÇ

Bu manifest, Main (0.3.21) ve M8 (0.3.17-m8.7d) dallarındaki **Planner Core** bileşenlerinin A0b tabanlı unified baseline'e taşınması için kaynak commit, dosya yolu, bağımlılıklar ve entegrasyon yöntemini belgelemektir.

**Bu aşamada HIÇBİR DOSYA TAŞINMAMIŞTIR.** Sadece planlama belgelendirilmiştir.

---

## KAYNAK DALLAR VE COMMITLER

| Dal | Commit SHA | Version | Planner Core Durumu |
|---|---|---|---|
| **origin/main** | `ed9474efdb94e15a2d5a8754d4866c8bd139a1fe` | 0.3.21-stability | **TAM** — Tüm planner core mevcut |
| **origin/m8/07d-manual-gps-soc-replan** | `47364dd6e5b61d59a25136dc1e576c5d89db4b81` | 0.3.17-m8.7d | **TAM + EK** — PlannerViewModel güncel (verify/replan) |
| **A0b (base)** | `50bdda2e06130616c7a1ae2e7b2aea8dd16c980c` | 0.7.5 | **YOK** — `planner/` paketi mevcut değil |

---

## MIGRATION MANIFEST — DOSYA BAZLI

### 1. ENERJİ MODELİ

| Bileşen | Kaynak Dal | Kaynak Dosya Yolu | Hedef Dosya Yolu | Bağımlılıklar | Entegrasyon Yöntemi |
|---|---|---|---|---|---|
| `PhysicsConsumptionModel.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/energy/PhysicsConsumptionModel.kt` | `app/src/main/java/app/evcockpit/planner/energy/PhysicsConsumptionModel.kt` | `ModelParameters`, `VehicleProfile`, `HvacMode` | **PORT** — Aynen kopyala, paket oluştur |
| `ModelParameters.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/model/ModelParameters.kt` | `app/src/main/java/app/evcockpit/planner/model/ModelParameters.kt` | — | **PORT** — Aynen kopyala |
| `VehicleProfile.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/model/VehicleProfile.kt` | `app/src/main/java/app/evcockpit/planner/model/VehicleProfile.kt` | `SourcedValue`, `SourcedCurve`, `ModelParameters` | **PORT** — Aynen kopyala |

### 2. SOLVER CORE

| Bileşen | Kaynak Dal | Kaynak Dosya Yolu | Hedef Dosya Yolu | Bağımlılıklar | Entegrasyon Yöntemi |
|---|---|---|---|---|---|
| `PlanSolver.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/solver/PlanSolver.kt` | `app/src/main/java/app/evcockpit/planner/solver/PlanSolver.kt` | `ModelParameters`, `ChargingTimeCalculator`, `CandidatePruner`, `RouteEnergyPrefix`, `PlanRequest`, `PlanResult` | **PORT** — Aynen kopyala |
| `ChargingTimeCalculator.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/charging/ChargingTimeCalculator.kt` | `app/src/main/java/app/evcockpit/planner/charging/ChargingTimeCalculator.kt` | `ModelParameters`, `ChargingCurvePoint` | **PORT** — Aynen kopyala |
| `RouteEnergyPrefix.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/solver/RouteEnergyPrefix.kt` | `app/src/main/java/app/evcockpit/planner/solver/RouteEnergyPrefix.kt` | `PhysicsConsumptionModel`, `VehicleProfile`, `NavigationRoute` | **PORT** — Aynen kopyala |
| `AlternativeGenerator.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/solver/AlternativeGenerator.kt` | `app/src/main/java/app/evcockpit/planner/solver/AlternativeGenerator.kt` | `PlanSolver`, `ChargerCandidate`, `BackupCandidate` | **PORT** — Aynen kopyala |
| `CandidatePruner.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/solver/CandidatePruner.kt` | `app/src/main/java/app/evcockpit/planner/solver/CandidatePruner.kt` | `ModelParameters`, `ChargerCandidate`, `PreferredNetworks` | **PORT** — Aynen kopyala |
| `PlanRevalidator.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/solver/PlanRevalidator.kt` | `app/src/main/java/app/evcockpit/planner/solver/PlanRevalidator.kt` | `PlanSolver`, `OrsRouteProvider`, `RouteProfileAssembler` | **PORT** — Aynen kopyala |

### 3. ŞARJ & VERİ

| Bileşen | Kaynak Dal | Kaynak Dosya Yolu | Hedef Dosya Yolu | Bağımlılıklar | Entegrasyon Yöntemi |
|---|---|---|---|---|---|
| `OverpassRepository.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/data/OverpassRepository.kt` | `app/src/main/java/app/evcockpit/planner/data/OverpassRepository.kt` | `PublicOverpassTransport`, `ChargerCache`, `CorridorChunker`, `ChargerFilter` | **PORT** — Aynen kopyala |
| `CorridorChunker.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/data/CorridorChunker.kt` | `app/src/main/java/app/evcockpit/planner/data/CorridorChunker.kt` | `DouglasPeucker`, `RouteProjectionEstimator` | **PORT** — Aynen kopyala |
| `OpenMeteoElevationClient.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/data/OpenMeteoElevationClient.kt` | `app/src/main/java/app/evcockpit/planner/data/OpenMeteoElevationClient.kt` | `BoundedResponseReader` | **PORT** — Aynen kopyala |
| `RouteProfileAssembler.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/route/RouteProfileAssembler.kt` | `app/src/main/java/app/evcockpit/planner/route/RouteProfileAssembler.kt` | `OpenMeteoElevationClient`, `NavigationRoute` | **PORT** — Aynen kopyala |
| `PreferredNetworks.kt` | main / M8 | `app/src/main/java/app/evcockpit/planner/charging/PreferredNetworks.kt` | `app/src/main/java/app/evcockpit/planner/charging/PreferredNetworks.kt` | — | **PORT** — Aynen kopyala |

### 4. KALİBRASYON & UI

| Bileşen | Kaynak Dal | Kaynak Dosya Yolu | Hedef Dosya Yolu | Bağımlılıklar | Entegrasyon Yöntemi |
|---|---|---|---|---|---|
| `ConsumptionCalibration.kt` | main / M8 | `app/src/main/java/app/evcockpit/planui/ConsumptionCalibration.kt` | `app/src/main/java/app/evcockpit/planui/ConsumptionCalibration.kt` | `PlanRequest`, `RouteEnergyPrefix` | **PORT** — Aynen kopyala |
| `RouteHourlyForecast.kt` | main / M8 | `app/src/main/java/app/evcockpit/weather/RouteHourlyForecast.kt` | `app/src/main/java/app/evcockpit/weather/RouteHourlyForecast.kt` | — | **PORT** — Aynen kopyala |
| `TripChargeCost.kt` | main | `app/src/main/java/app/evcockpit/planner/charging/TripChargeCost.kt` | `app/src/main/java/app/evcockpit/planner/charging/TripChargeCost.kt` | `ManualChargeTariff` | **MERGE** — A0b `TariffRepository` ile birleştir |
| `ManualChargeTariffStore.kt` | main | `app/src/main/java/app/evcockpit/storage/ManualChargeTariffStore.kt` | `app/src/main/java/app/evcockpit/storage/ManualChargeTariffStore.kt` | `TripChargeCost`, `DataStore` | **MERGE** — A0b `TariffRepository` ile birleştir |

### 5. PLANNER VIEWMODEL (M8 ÖZEL)

| Bileşen | Kaynak Dal | Kaynak Dosya Yolu | Hedef Dosya Yolu | Bağımlılıklar | Entegrasyon Yöntemi |
|---|---|---|---|---|---|
| `PlannerViewModel.kt` | **M8** | `app/src/main/java/app/evcockpit/planui/PlannerViewModel.kt` | `app/src/main/java/app/evcockpit/planui/PlannerViewModel.kt` | `RouteProfileAssembler`, `OverpassRepository`, `OrsRouteProvider`, `EncryptedRouteKeyStore`, `OrsViaRouteAdapter`, `CustomChargerStore`, `ManualReplanGuard` | **MERGE (M8 wins)** — M8 versiyonu daha güncel (ORS verify + replanFromCurrentGps) |
| `ManualReplanGuard.kt` | main / M8 | `app/src/main/java/app/evcockpit/planui/ManualReplanGuard.kt` | `app/src/main/java/app/evcockpit/planui/ManualReplanGuard.kt` | — | **PORT** — Main'e zaten eklendi |

### 6. TEST ALTYAPISI

| Bileşen | Kaynak Dal | Kaynak Dosya Yolu | Hedef Dosya Yolu | Not |
|---|---|---|---|---|
| `M8SolverOracleTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/solver/M8SolverOracleTest.kt` | `app/src/test/java/app/evcockpit/planner/solver/M8SolverOracleTest.kt` | 510 senaryo, regresyon kapısı |
| `PlanSolverBasicTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/solver/PlanSolverBasicTest.kt` | `app/src/test/java/app/evcockpit/planner/solver/PlanSolverBasicTest.kt` | Temel solver testleri |
| `PhysicsConsumptionModelTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/energy/PhysicsConsumptionModelTest.kt` | `app/src/test/java/app/evcockpit/planner/energy/PhysicsConsumptionModelTest.kt` | Enerji modeli testleri |
| `ConsumptionCalibrationTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planui/ConsumptionCalibrationTest.kt` | `app/src/test/java/app/evcockpit/planui/ConsumptionCalibrationTest.kt` | Kalibrasyon testleri |
| `PreferredNetworksTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/charging/PreferredNetworksTest.kt` | `app/src/test/java/app/evcockpit/planner/charging/PreferredNetworksTest.kt` | Tercih ağı testleri |
| `TripChargeCostTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/charging/TripChargeCostTest.kt` | `app/src/test/java/app/evcockpit/planner/charging/TripChargeCostTest.kt` | Şarj maliyeti testleri |
| `RouteRevalidationTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/solver/RouteRevalidationTest.kt` | `app/src/test/java/app/evcockpit/planner/solver/RouteRevalidationTest.kt` | ORS revalidation testleri |
| `OverpassParserTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/data/OverpassParserTest.kt` | `app/src/test/java/app/evcockpit/planner/data/OverpassParserTest.kt` | Overpass parser testleri |
| `OverpassNetworkLogicTest.kt` | main / M8 | `app/src/test/java/app/evcockpit/planner/data/OverpassNetworkLogicTest.kt` | `app/src/test/java/app/evcockpit/planner/data/OverpassNetworkLogicTest.kt` | Corridor chunking testleri |

---

## BAĞIMLILIK GRAFİ (PORT SIRASI)

```
ModelParameters.kt (kök)
    ↓
VehicleProfile.kt
    ↓
PhysicsConsumptionModel.kt
    ↓
RouteEnergyPrefix.kt
    ↓
ChargingTimeCalculator.kt
    ↓
CandidatePruner.kt
    ↓
PlanSolver.kt
    ↓
AlternativeGenerator.kt
    ↓
PlanRevalidator.kt
    ↓
PlannerViewModel.kt (M8 versiyonu)
    ↓
ConsumptionCalibration.kt
    ↓
TripChargeCost.kt + TariffRepository (merge)
```

**Paralel port edilebilirler:** `OverpassRepository`, `CorridorChunker`, `OpenMeteoElevationClient`, `RouteProfileAssembler`, `PreferredNetworks`, `RouteHourlyForecast`

---

## A0B'DE MEVCUT OLANLAR (KORUNMALI)

| Bileşen | Dosya Yolu | Not |
|---|---|---|
| `MapHost.kt` | `app/src/main/java/app/evcockpit/ui/unified/map/MapHost.kt` | **KEEP** — Rotation-safe lifecycle |
| `OverlayInstaller.kt` | `app/src/main/java/app/evcockpit/ui/unified/map/OverlayInstaller.kt` | **KEEP** — Marker cache, 2Hz limit |
| `LocalSharedMapHost` | `app/src/main/java/app/evcockpit/ui/unified/map/MapHost.kt` | **KEEP** — CompositionLocal provider |
| `MapTilerKeyStore.kt` | `app/src/main/java/app/evcockpit/ui/MapTilerKeyStore.kt` | **KEEP** — Encrypted key store |
| `OcmModels.kt` / `OcmRepository.kt` | `app/src/main/java/app/evcockpit/charging/ocm/` | **KEEP** — OCM entegrasyonu |
| `TariffCatalog.kt` / `TariffRepository.kt` | `app/src/main/java/app/evcockpit/charging/tariffs/` | **KEEP** — Şarj tarife kataloğu |
| `UnifiedMapScreen.kt` / `UnifiedViewModel.kt` | `app/src/main/java/app/evcockpit/ui/unified/` | **KEEP** — Yeni NavHost |
| `C8DashboardProjection.kt` | `app/src/main/java/app/evcockpit/ui/finalhmi/` | **KEEP** — Final HMI |
| `MapTilerAddressGeocoder.kt` | `app/src/main/java/app/evcockpit/navigation/MapTilerAddressGeocoder.kt` | **KEEP** — Premium autocomplete |
| `SingleMapHostSourceTest.kt` | `app/src/test/java/app/evcockpit/ui/unified/map/` | **KEEP** — Lifecycle test (path fix gerekli) |

---

## ÇAKIŞMA ÇÖZÜMLEMELERİ

| Çakışma | Kaynak A (A0b) | Kaynak B (Main/M8) | Karar | Gerekçe |
|---|---|---|---|---|
| **Şarj Maliyeti** | `TariffRepository` (remote + local catalog) | `TripChargeCost` + `ManualChargeTariffStore` (manual entry) | **MERGE** | `TariffRepository` remote catalog için; `TripChargeCost` manuel entry + plan expense için — birleşik `ChargeCostEngine` oluştur |
| **PlannerViewModel** | Yok | Main (eski) + M8 (güncel: verify + replan) | **M8 WINS** | M8 versiyonu `verifySelectedStops()`, `replanFromCurrentGps()` içeriyor |
| **OnlineMap** | `LocalSharedMapHost` pattern | `remember(context)` + `onCreate(null)` (buggy) | **A0b WINS** | A0b rotation-safe, single MapView |
| **Map Katmanları** | `MapTilerKeyStore` + 4 OpenFreeMap | `MapLayerPreferences` (4 stil) | **MERGE** | `MapTilerKeyStore` premium için, `MapLayerPreferences` OpenFreeMap için |

---

## YENİ YAZILMASI GEREKENLER (A0b'de YOK)

| Bileşen | Açıklama | Bağımlılık |
|---|---|---|
| `RouteHourlyWeatherViewModel.kt` | `RouteHourlyForecast` modelini UI'ya bağlayan ViewModel — saatlik sıcaklık/rüzgâr/yağış(route progress'a göre) | `RouteHourlyForecast`, `NavigationRoute`, `PlannerViewModel` |
| `ChargeCostEngine.kt` (yeni) | `TariffRepository` + `TripChargeCost` birleşik motoru — operatör bazlı fiyat + manuel entry + plan expense | `TariffRepository`, `TripChargeCost`, `ManualChargeTariffStore` |

---

## KABUL KRİTERLERİ (U2 SPRINT 1 İÇİN)

| Kriter | Ölçüm |
|---|---|
| **Tüm planner core dosyaları** A0b'ye port edildi | 17 dosya kopyalandı/merge edildi |
| **Derleme başarılı** | `./gradlew.bat :app:assembleDebug` exit code 0 |
| **Unit testler PASS** | 353+ test (Mevcut 350 + Planner Core testleri) |
| **M8SolverOracleTest** 510 senaryo PASS | Regresyon kapısı |
| **PlannerViewModel** M8 versiyonu entegre edildi | `verifySelectedStops`, `replanFromCurrentGps` çalışıyor |
| **OnlineMap** A0b pattern kullanıyor | `LocalSharedMapHost` — rotation test geçiyor |
| **Şarj maliyeti** birleşik motor çalışıyor | Manuel entry + remote catalog + plan expense |
| **Korunan dosyalar** değişmedi | `git diff` boş (PID, Mola, Android Auto, DriveMode, Passenger) |

---

## RİSKLER VE BAĞIMLILIKLAR

| Risk | Etki | Azaltım |
|---|---|---|
| PlannerViewModel M8 bağımlılıkları (OrsViaRouteAdapter, CustomChargerStore) A0b'de yok | Derleme hatası | Bu sınıfları da port et veya PlannerViewModel'da optional yap |
| `OverpassRepository` → `PublicOverpassTransport` A0b'de yok | Derleme hatası | Transport sınıfını port et |
| `EncryptedRouteKeyStore` zaten A0b'de var | — | Paylaşılabilir |
| Test kaynak dizini (`user.dir`) CI vs local farklı | `SingleMapHostSourceTest` fail | Path normalize et (test kodu düzeltme) |
| AGP 8.10.1 + Kotlin 2.0.21 + Hilt 2.57.1 uyumluluğu | KAPT warnings | `@JvmStatic` / generated code uyumu test et |

---

## U2 SPRINT 1 PLANI (ÖNERİLEN)

| Hafta | İşlemler | Çıktı |
|---|---|---|
| **1** | ModelParameters, VehicleProfile, PhysicsConsumptionModel, RouteEnergyPrefix, ChargingTimeCalculator | Temel fizik motoru derleniyor |
| **2** | CandidatePruner, PlanSolver, AlternativeGenerator, PlanRevalidator, PlannerViewModel (M8) | Solver çalışıyor, UI bağlandı |
| **3** | OverpassRepository, CorridorChunker, OpenMeteoElevationClient, RouteProfileAssembler, PreferredNetworks | Veri pipeline'ı çalışıyor |
| **4** | ConsumptionCalibration, RouteHourlyForecast, TripChargeCost+TariffRepository merge, RouteHourlyWeatherViewModel (yeni) | Kalibrasyon + hava + maliyet |
| **5** | Test portları (M8SolverOracleTest vb.), SingleMapHostSourceTest fix, entegrasyon testleri | 353+ test PASS |
| **6** | Lint temizleme, release build doğrulama, U2_GATE | U2_GATE = PASS |

---

## DURUM ÖZETİ

| Kategori | Durum |
|---|---|
| **Manifest Tamamlandı** | ✅ |
| **Kaynak Commitler Doğrulandı** | ✅ |
| **Dosya Yolları Eşleştirildi** | ✅ |
| **Bağımlılık Grafi Çıkarıldı** | ✅ |
| **Çakışmalar Çözüldü** | ✅ |
| **Port Edilecek Dosyalar Listelendi** | ✅ (17 main + 10 test + 2 merge + 1 yeni) |
| **Gerçek Port İşlemi** | ⏳ U2 Sprint 1'de başlayacak |

---

**Rapor Hazırlayan:** Principal Android Automotive / Kotlin / Jetpack Compose / MapLibre / EV Telemetry Systems Architect
**Model:** MODEL_UNVERIFIED
**Tarih:** 29 Kasım 2026
**Branch:** `feature/u1-unified-baseline-20261129`
**Base Commit:** `50bdda2e06130616c7a1ae2e7b2aea8dd16c980c`
**Dosya:** `docs/U1_PLANNER_MIGRATION_MANIFEST.md`
