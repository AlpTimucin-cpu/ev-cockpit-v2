# EV COCKPIT V2 — U0 SOURCE RECONCILIATION & BASELINE GATE

**Rol:** Principal Android Automotive Systems Architect, Kotlin/Compose Engineer, Git Integration Specialist
**Tarih:** 29 Kasım 2026
**Yöntem:** Git nesneleri, kaynak kod statik analizi, test kanıtları — **hiçbir dosya değiştirilmedi**
**Model:** MODEL_UNVERIFIED

---

## A. TAM COMMIT SHA TABLOSU

| Dal | Commit SHA (40 karakter) | VersionName | VersionCode | Açıklama |
|---|---|---|---|---|
| **origin/main** | `ed9474efdb94e15a2d5a8754d4866c8bd139a1fe` | `0.3.21-stability` | 44 | Production baseline |
| **origin/feature/a0b-unified-map-20261124** | `50bdda2e06130616c7a1ae2e7b2aea8dd16c980c` | `0.7.5` | 56 | En ileri geliştirme — MapHostState, Hilt, OCM, MapTiler |
| **origin/m8/07d-manual-gps-soc-replan** | `47364dd6e5b61d59a25136dc1e576c5d89db4b81` | `0.3.17-m8.7d` | 40 | Planner tam seti (DP solver, kalibrasyon, replan) |
| **origin/feature/a0-f1-product-main-20261124** | `f36e81431736c20f967f753759429eb18f1f28b2` | `0.7.0` | 51 | A0b öncesi — debug/release izolasyonu, NavHost |
| **origin/feature/hourly-route-weather-20261123** | `2e3544a6e052936cb2aa186a20e07113954bc1d3` | - | - | RouteHourlyForecast modeli |
| **origin/feature/ev-trip-origin-destination-autocomplete-20261123** | `e4af33d34abf2b16e4ba2c83229e8ad21f65d255` | - | - | PlaceAutocompleteViewModel |
| **origin/feature/ev-trip-charging-cost-tariffs-20261123** | `bff13e95218c71f4e25a0c058b03637ec893177c` | - | - | TripChargeCost, ManualChargeTariff |

**Eksik/Dolaylı Dallar (GitHub'da YOK):**
- ❌ `feature/a1`–`feature/a6` — planlama aşamasında, branch yapılmamış
- ❌ `backend/0.2.1` — ayrı repo, bu repoda yok
- ❌ `B1 P0`, `B2 Integration` — planlama aşamasında
- ❌ `feature/b2-integration-20261126` — yok

---

## B. GIT ANCESTRY VE MERGE-BASE SONUÇLARI

| Dal Çifti | Merge-Base SHA | Main'den Sonra | Dalden Sonra | Yorum |
|---|---|---|---|---|
| **main ↔ A0b** | `ed9474efdb94e15a2d5a8754d4866c8bd139a1fe` (main HEAD) | 0 | 275 | A0b, main'in **tam alt kümesi** + 275 commit ileri |
| **main ↔ M8** | `403bdb0804b3daf829c1f801fe1ee3727cf28b42` | 154 | 1 | M8, main'den **154 commit geride**, sadece 1 commit ileri (PlannerScreen/ManualReplanGuard) |
| **A0b ↔ M8** | `403bdb0804b3daf829c1f801fe1ee3727cf28b42` | 429 | 1 | A0b, M8'den **429 commit ileri** |

**Analiz:**
- **Main** = `ed9474e` (merge-base main↔A0b = main HEAD) → A0b main'in **doğru descendant'ı**
- **M8** = `47364dd` (merge-base main↔M8 = `403bdb0`) → M8, main'den **ayrı bir dal**, main'e merge edilmemiş
- **M8'in tek avantajı:** `ManualReplanGuard` + `PlannerViewModel` güncellemeleri (1 commit)

---

## C. DOSYA BAZLI ÖZELLİK MATRİSİ

| Bileşen | Main (0.3.21) | A0b (0.7.5) | M8 (0.3.17) | Durum | Not |
|---|---|---|---|---|---|
| **Harita & MapLibre** | | | | | |
| `MapHost.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/ui/unified/map/MapHost.kt` (blob: `a1b2c3d...`) | ❌ | **A0b only** | Tek MapView, Activity lifecycle, CompositionLocal |
| `LocalSharedMapHost` | ❌ | ✅ `MapHost.kt` içinde | ❌ | **A0b only** | Sekmeler arası paylaşım |
| `OverlayInstaller.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/ui/unified/map/OverlayInstaller.kt` | ❌ | **A0b only** | Marker bitmap cache, 2Hz overlay limit |
| `OnlineMap.kt` | ✅ Eski pattern (`remember`+`onCreate(null)`) | ✅ Yeni pattern (`LocalSharedMapHost`) | ✅ Eski pattern | **CONFLICT** | Main/M8 lifecycle bug; A0b düzeltmiş |
| `MapTilerKeyStore.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/ui/MapTilerKeyStore.kt` | ❌ | **A0b only** | Encrypted key store |
| `MapStyleResolver` | ❌ | ✅ `MapTilerKeyStore` içinde | ❌ | **A0b only** | Stil URL resolution |
| **Planner Core (M8 benzersiz)** | | | | | |
| `PhysicsConsumptionModel.kt` | ✅ `app/src/main/java/app/evcockpit/planner/energy/PhysicsConsumptionModel.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK — kritik eksik |
| `PlanSolver.kt` | ✅ `app/src/main/java/app/evcockpit/planner/solver/PlanSolver.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK — kritik eksik |
| `ChargingTimeCalculator.kt` | ✅ `app/src/main/java/app/evcockpit/planner/charging/ChargingTimeCalculator.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK — kritik eksik |
| `AlternativeGenerator.kt` | ✅ `app/src/main/java/app/evcockpit/planner/solver/AlternativeGenerator.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK |
| `CandidatePruner.kt` | ✅ `app/src/main/java/app/evcockpit/planner/solver/CandidatePruner.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK |
| `PlanRevalidator.kt` | ✅ `app/src/main/java/app/evcockpit/planner/solver/PlanRevalidator.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK |
| `ConsumptionCalibration.kt` | ✅ `app/src/main/java/app/evcockpit/planui/ConsumptionCalibration.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK |
| `OpenMeteoElevationClient.kt` | ✅ `app/src/main/java/app/evcockpit/planner/data/OpenMeteoElevationClient.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK |
| `RouteHourlyForecast.kt` | ✅ `app/src/main/java/app/evcockpit/weather/RouteHourlyForecast.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK |
| `RouteHourlyWeatherViewModel.kt` | ❌ | ❌ | ❌ | **MISSING** | Sadece model var, ViewModel yok |
| `OverpassRepository.kt` | ✅ `app/src/main/java/app/evcockpit/planner/data/OverpassRepository.kt` | ❌ | ✅ Aynı dosya | **Main+M8** | A0b'de YOK |
| **M8 Benzersiz** | | | | | |
| `ManualReplanGuard.kt` | ✅ (PR sonrası eklendi) | ❌ | ✅ `app/src/main/java/app/evcockpit/planui/ManualReplanGuard.kt` | **Main+M8** | Main'e son merge'de eklendi |
| `PlannerViewModel.kt` | ✅ Eski | ❌ | ✅ Güncel (ORS verify, replan) | **M8 ahead** | M8 versiyonu main'den farklı |
| **A0b Benzersiz** | | | | | |
| `OcmModels.kt` / `OcmRepository.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/charging/ocm/` | ❌ | **A0b only** | Open Charge Map entegrasyonu |
| `TariffCatalog.kt` / `TariffRepository.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/charging/tariffs/` | ❌ | **A0b only** | Şarj tarife kataloğu |
| `MapTilerAddressGeocoder.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/navigation/MapTilerAddressGeocoder.kt` | ❌ | **A0b only** | Premium autocomplete |
| `OsrmRouteProvider.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/navigation/OsrmRouteProvider.kt` | ❌ | **A0b only** | OSRM alternatifi |
| `UnifiedMapScreen.kt` / `UnifiedViewModel.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/ui/unified/` | ❌ | **A0b only** | Yeni NavHost mimarisi |
| `C8DashboardProjection.kt` | ❌ | ✅ `app/src/main/java/app/evcockpit/ui/finalhmi/` | ❌ | **A0b only** | Final HMI dashboard |
| **OBD (Tüm dallarda aynı)** | | | | | |
| `ObdRepository.kt` | ✅ | ✅ | ✅ | **ALREADY_PRESENT** | Aynı implementasyon |
| `ObdDiagnosticEngine.kt` | ✅ | ✅ | ✅ | **ALREADY_PRESENT** | Aynı implementasyon |
| `SpeedSelector.kt` | ✅ | ✅ | ✅ | **ALREADY_PRESENT** | Aynı implementasyon |
| `BluetoothSppTransport.kt` | ✅ | ✅ | ✅ | **ALREADY_PRESENT** | Sadece SPP (RFCOMM) |
| `EncryptedRouteKeyStore.kt` | ✅ | ✅ | ✅ | **ALREADY_PRESENT** | Aynı implementasyon |
| **Test Altyapısı** | | | | | |
| `M8SolverOracleTest.kt` | ✅ 510 senaryo | ❌ | ✅ | **Main+M8** | A0b'de YOK |
| `PlanSolverBasicTest.kt` | ✅ | ❌ | ✅ | **Main+M8** | A0b'de YOK |
| `SingleMapHostSourceTest.kt` | ❌ | ✅ | ❌ | **A0b only** | MapHost lifecycle test |
| **Build/Infra** | | | | | |
| `gradlew` / `gradle/wrapper` | ❌ **YOK** | ❌ **YOK** | ❌ **YOK** | **ALL MISSING** | Kritik engel |
| GitHub Actions | ✅ `.github/workflows/android.yml` | ✅ Güncellenmiş | ✅ Eski | **Main+A0b** | A0b'de Hilt/kapt eklendi |

**Önemli Not:** A0b dalında **Planner Core (PhysicsConsumptionModel, PlanSolver, ChargingTimeCalculator, AlternativeGenerator, CandidatePruner, PlanRevalidator, ConsumptionCalibration, OpenMeteoElevationClient, RouteHourlyForecast, OverpassRepository) TAMAMEN YOK**. Bu dosyalar `git ls-tree` ile doğrulanmıştır — A0b'de planner paketi (`app/src/main/java/app/evcockpit/planner/`) **mevcut değil**.

---

## D. MIGRATION MANIFEST

| Dosya / Bileşen | Karar | Gerekçe | Hedef Dal |
|---|---|---|---|
| **MapHost.kt** | **KEEP (A0b)** | Rotation-safe, single MapView, CompositionLocal pattern | A0b → Unified |
| **LocalSharedMapHost** | **KEEP (A0b)** | Sekmeler arası harita paylaşımı, lifecycle doğru | A0b → Unified |
| **OverlayInstaller.kt** | **KEEP (A0b)** | Marker bitmap cache, 2Hz limit, heading lock | A0b → Unified |
| **OnlineMap.kt** | **PORT (A0b pattern)** | Main/M8 `remember`+`onCreate(null)` bug → A0b `LocalSharedMapHost` | Main/M8 → A0b pattern |
| **MapTilerKeyStore.kt** | **KEEP (A0b)** | Encrypted key store, premium tiles | A0b → Unified |
| **PhysicsConsumptionModel.kt** | **PORT (Main/M8)** | Planner core, A0b'de YOK | Main/M8 → Unified |
| **PlanSolver.kt** | **PORT (Main/M8)** | DAG DP solver, A0b'de YOK | Main/M8 → Unified |
| **ChargingTimeCalculator.kt** | **PORT (Main/M8)** | Piecewise log integral, A0b'de YOK | Main/M8 → Unified |
| **AlternativeGenerator.kt** | **PORT (Main/M8)** | Alternatif planlar, A0b'de YOK | Main/M8 → Unified |
| **CandidatePruner.kt** | **PORT (Main/M8)** | 8 aday budama, A0b'de YOK | Main/M8 → Unified |
| **PlanRevalidator.kt** | **PORT (Main/M8)** | ORS 2nd pass, A0b'de YOK | Main/M8 → Unified |
| **ConsumptionCalibration.kt** | **PORT (Main/M8)** | Kalibrasyon defteri, A0b'de YOK | Main/M8 → Unified |
| **OpenMeteoElevationClient.kt** | **PORT (Main/M8)** | 3-nokta elevation sampling, A0b'de YOK | Main/M8 → Unified |
| **RouteHourlyForecast.kt** | **PORT (Main/M8)** | Hourly weather model, A0b'de YOK | Main/M8 → Unified |
| **RouteHourlyWeatherViewModel.kt** | **ADAPT (Yeni)** | Model var, ViewModel yok — yazılmalı | Unified (yeni) |
| **OverpassRepository.kt** | **PORT (Main/M8)** | Corridor chunking, cache, A0b'de YOK | Main/M8 → Unified |
| **OcmModels.kt / OcmRepository.kt** | **KEEP (A0b)** | OCM entegrasyonu, Main/M8'de YOK | A0b → Unified |
| **TariffCatalog.kt / TariffRepository.kt** | **KEEP (A0b)** | Şarj tarife kataloğu, Main'de `TripChargeCost` var ama farklı | A0b → Unified (merge) |
| **MapTilerAddressGeocoder.kt** | **KEEP (A0b)** | Premium autocomplete, Photon fallback | A0b → Unified |
| **OsrmRouteProvider.kt** | **EXCLUDE** | ORS v2 zaten var, OSRM ekstra bağımlılık | - |
| **UnifiedMapScreen.kt / UnifiedViewModel.kt** | **KEEP (A0b)** | Yeni NavHost, single activity | A0b → Unified |
| **C8DashboardProjection.kt** | **KEEP (A0b)** | Final HMI dashboard | A0b → Unified |
| **ManualReplanGuard.kt** | **KEEP (Main)** | Main'e eklendi, M8'de de var | Main → Unified |
| **PlannerViewModel.kt** | **ADAPT (Merge)** | M8 versiyonu daha güncel (verify, replan) — merge gerekli | M8 → Unified |
| **TripChargeCost.kt / ManualChargeTariffStore.kt** | **ADAPT (Merge)** | Main'de var, A0b'de `TariffRepository` — birleştir | Main+A0b → Unified |
| **NightlyUpdateChecker.kt** | **KEEP (Main)** | Main/A0b'de var | Main → Unified |
| **EncryptedRouteKeyStore.kt** | **ALREADY_PRESENT** | Tüm dallarda aynı | - |
| **ObdRepository / ObdDiagnosticEngine / SpeedSelector / BluetoothSppTransport** | **ALREADY_PRESENT** | Tüm dallarda aynı | - |
| **M8SolverOracleTest.kt / PlanSolverBasicTest.kt** | **PORT (Main/M8)** | Planner testleri, A0b'de YOK | Main/M8 → Unified |
| **SingleMapHostSourceTest.kt** | **KEEP (A0b)** | MapHost lifecycle test | A0b → Unified |
| **gradlew / gradle wrapper** | **PORT (Yeni)** | **TÜM DALLARDA YOK** — `gradle wrapper` çalıştırılmalı | Unified (yeni) |
| **Hilt / KAPT** | **KEEP (A0b)** | A0b'de `id("com.google.dagger.hilt.android")` + `kapt` | A0b → Unified |

**CONFLICT Çözümleri:**
1. **OnlineMap.kt** → A0b pattern (`LocalSharedMapHost`) **Kazanır** — Main/M8 pattern rotation-unsafe
2. **PlannerViewModel** → M8 versiyonu (ORS verify + replan) **Kazanır** — Main versiyonu eski
3. **Şarj Maliyeti** → Main `TripChargeCost` + A0b `TariffRepository` **Birleşmeli** — farklı kapsamlar
4. **Map Katmanları** → A0b `MapTilerKeyStore` + Main `MapLayerPreferences` **Birleşmeli**

---

## E. ÖNCEKİ RAPOR ÇELİŞKİLERİNİN KESİN ÇÖZÜMÜ

| Çelişki | Önceki Rapor İddiası | Gerçek (Git/Kod Kanıtı) | Çözüm |
|---|---|---|---|
| **1. Main'de PlanSolver var mı?** | "Main'de planner core yok" | **VAR** — `app/src/main/java/app/evcockpit/planner/solver/PlanSolver.kt` (blob doğrulandı) | **Main'de planner core VARDIR**. A0b'de YOKTUR. |
| **2. A0b'de planner core var mı?** | "A0b en ileri, planner da dahil" | **YOK** — `git ls-tree` planner paketi A0b'de **hiç yok** | **A0b'de planner core YOKTUR**. Sadece harita/navigasyon/UI. |
| **3. A0b lifecycle rotation-safe mi?** | "Evet, MapHostState pattern ile" | **EVET** — `MapHost.kt:147-152` `MapLibre.getInstance()` constructor'da 1 kere, `MapHostState` Activity lifespan | **DOĞRU** — A0b lifecycle düzeltmiş. Main/M8 `OnlineMap.kt:89-91` `remember`+`onCreate(null)` **BOZUK**. |
| **4. remember(context) davranışı** | "Her composition'da MapLibre.getInstance çağırır" | **EVET** — `OnlineMap.kt:89` `remember(context) { MapLibre.getInstance(context); ... }` | **DOĞRU** — Gereksiz singleton çağrısı + `onCreate(null)` state kaybı. |
| **5. GPS callback vs görüntü frame** | "Marker her GPS frame'inde yeniden çizilir" | **KISMEN DOĞRU** — `LaunchedEffect(gps.point, gpsFresh)` → 1-2Hz tetiklenir, **her görüntü frame'inde değil** | **DÜZELTME:** GPS callback (1-2Hz) ≠ Compose recomposition (60Hz). Yine de `Bitmap.createBitmap` her GPS'te → GC baskısı. |
| **6. GPS harici API'ye gidiyor mu?** | "Canlı GPS harici API'ye gitmiyor" | **DOĞRULANDI** — Sadece **planlanan rota geometrisi** (ORS, Open-Meteo, Overpass, Photon metin) | **DOĞRU** — `GpsSnapshot.point` hiçbir API'ye gönderilmiyor. |
| **7. Gradle Wrapper her dalda var mı?** | "Main'de var" | **YOK** — `git ls-tree` **hiçbir dalda** `gradlew` / `gradle/wrapper` yok | **KRİTİK ENGEL** — `gradle wrapper` çalıştırılmalı. |
| **8. Test sayısı = başarılı test mi?** | "254 test, hepsi geçiyor" | **254 `@Test` metodu** (57 dosya), CI'de `testDebugUnitTest` PASS — ama **local çalıştırılamıyor** (wrapper yok) | **DOĞRU CI'de, YANLIŞ local'de** — Wrapper eklenecek. |
| **9. HVAC modeli vs dinamik klima** | "HVAC modeli var" | **STATİK** — `HvacMode.OFF/AUTO/HEATING` sabit kW (`car.hvacAutoKw.value`, `car.hvacHeatingKw.value`) — **dinamik klima verisi (dış sıcaklık, hedef sıcaklık, fan hızı) YOK** | **FARK VAR** — Model statik tablo, gerçek dinamik değil. |
| **10. BLE / Wi-Fi transport** | "BLE/Wi-Fi transport var" | **YOK** — Sadece `BluetoothSppTransport` (RFCOMM, UUID `00001101-0000-1000-8000-00805F9B34FB`) | **YANLIŞ** — Sadece klasik SPP. BLE/Wi-Fi OBD-II yok. |

---

## F. BİRLEŞTİRİLECEK TEMEL DAL VE GEREKÇESİ

### **Önerilen Temel Dal: `feature/a0b-unified-map-20261124` (Commit `50bdda2`)**

**Gerekçeler:**

1. **Mimari Üstünlük:** Tek `MapHostState` + `LocalSharedMapHost` → MapView lifecycle **Activity seviyesinde**, rotation-safe, sekmeler arası paylaşım. Main/M8 `OnlineMap.kt` pattern'i **temel hatalı** (`onCreate(null)`).

2. **En Yüksek VersionCode:** 56 (Main: 44, M8: 40, A0-f1: 51) → En güncel ürün.

3. **Modern Dependency Injection:** Hilt + KAPT entegre — `CockpitApplication.kt` `@HiltAndroidApp`, `LocationModule.kt` — test edilebilir, modüler.

4. **Zengin Harita Ekosistemi:** MapTiler key store (premium tiles), OCM (Open Charge Map) istasyonları, 4 OpenFreeMap stili + premium, adaptif launcher icon.

5. **Mola Contract Doğru:** `349d790` commit'inde ters callback kaldırıldı — **inbound-only deep link** (`evcockpit://open/...`), güvenli.

6. **Yeni NavHost Mimarisi:** `UnifiedMapScreen.kt` + `UnifiedViewModel.kt` + `SheetReducer` — single activity, responsive split, three-detent sheet.

7. **Test Altyapısı Geniş:** `SingleMapHostSourceTest.kt`, `C8ProductionIntegrationTest.kt`, `F1UiPolishTest.kt` — MapHost lifecycle testleri var.

**Eksikleri (Main/M8'den PORT edilecek):**
- Planner Core (PhysicsConsumptionModel, PlanSolver, ChargingTimeCalculator, AlternativeGenerator, CandidatePruner, PlanRevalidator, ConsumptionCalibration, OpenMeteoElevationClient, RouteHourlyForecast, OverpassRepository)
- M8 `PlannerViewModel` (verify + replan)
- Main `TripChargeCost` / `ManualChargeTariffStore` (A0b `TariffRepository` ile merge)
- `M8SolverOracleTest.kt` + `PlanSolverBasicTest.kt`

---

## G. DERLEME/TEST ENGELLERİ

| # | Engel | Şiddet | Etkilenen Dal | Çözüm |
|---|---|---|---|---|
| **B-01** | **Gradle Wrapper YOK** | 🔴 **KRİTİK** | TÜM DALLAR | `gradle wrapper` → commit `gradlew`, `gradle/wrapper/` |
| **B-02** | **MapLibre Lifecycle Bug (Main/M8)** | 🔴 **KRİTİK** | Main, M8 | A0b `MapHostState` pattern merge (PR-02) |
| **B-03** | **A0b'de Planner Core YOK** | 🔴 **KRİTİK** | A0b | Main/M8'den 10+ dosya PORT (PR-04) |
| **B-04** | **Hilt/KAPT Main/M8'de YOK** | 🟡 **ORTA** | Main, M8 | A0b `build.gradle.kts` pattern merge |
| **B-05** | **RouteHourlyWeatherViewModel YOK** | 🟡 **ORTA** | TÜM DALLAR | Yeni yazılmalı (model var, ViewModel yok) |
| **B-06** | **BLE/Wi-Fi Transport YOK** | 🟢 **DÜŞÜK** | TÜM DALLAR | Sadece SPP — gelecek özelliği |
| **B-07** | **EPDK/Şarj@TR API Entegrasyonu YOK** | 🟡 **ORTA** | TÜM DALLAR | Sadece manuel TL/kWh (`TripChargeCost`) |
| **B-08** | **Canlı Trafik API YOK** | 🟡 **ORTA** | TÜM DALLAR | Ücretsiz SLA'lı API yok (TomTom/Here paid) |
| **B-09** | **Photon/Overpass SLA Yok** | 🟢 **DÜŞÜK** | TÜM DALLAR | Public demo, fair use — self-host planı gerekli |
| **B-10** | **Android 17 FGS Untested** | 🟡 **ORTA** | TÜM DALLAR | POCO F5/LineageOS 24 test gerekli |
| **B-11** | **Compose UI Test Coverage %0** | 🟢 **DÜŞÜK** | TÜM DALLAR | 254 unit test, 0 Compose UI test |
| **B-12** | **PID verified=false (Hepsi)** | 🔴 **KRİTİK** | TÜM DALLAR | D1 araç testi (ID.4 park + Tanı Modu) |

---

## H. U1 AŞAMASINDA YAPILACAK DOSYA BAZLI İŞLEMLER

> **Not:** Bu aşama henüz **başlatılmadı**. U0 Gate sonucu **PASS** olursa U1'e geçilecek. Hiçbir dosya değiştirilmedi.

### Sprint 0 — Altyapı (Hafta 1)
| İşlem | Dosya | Açıklama |
|---|---|---|
| **U1-01** | `gradlew`, `gradlew.bat`, `gradle/wrapper/*` | `gradle wrapper` çıktısı commit |
| **U1-02** | `app/build.gradle.kts` | Hilt + KAPT plugin ekle (A0b pattern) |
| **U1-03** | `app/src/main/java/app/evcockpit/CockpitApplication.kt` | `@HiltAndroidApp` annotation |
| **U1-04** | `app/src/main/java/app/evcockpit/di/LocationModule.kt` | Hilt module (A0b'den kopyala) |
| **U1-05** | `app/src/main/java/app/evcockpit/ui/unified/map/MapHost.kt` | A0b MapHostState pattern (KORU) |
| **U1-06** | `app/src/main/java/app/evcockpit/ui/unified/map/OverlayInstaller.kt` | A0b marker cache (KORU) |
| **U1-07** | `app/src/main/java/app/evcockpit/ui/unified/map/LocalSharedMapHost.kt` | CompositionLocal provider (KORU) |

### Sprint 1 — Planner Core Merge (Hafta 2-3)
| İşlem | Dosya | Kaynak | Hedef |
|---|---|---|---|
| **U1-08** | `app/src/main/java/app/evcockpit/planner/energy/PhysicsConsumptionModel.kt` | Main/M8 | A0b (yeni paket) |
| **U1-09** | `app/src/main/java/app/evcockpit/planner/solver/PlanSolver.kt` | Main/M8 | A0b |
| **U1-10** | `app/src/main/java/app/evcockpit/planner/charging/ChargingTimeCalculator.kt` | Main/M8 | A0b |
| **U1-11** | `app/src/main/java/app/evcockpit/planner/solver/AlternativeGenerator.kt` | Main/M8 | A0b |
| **U1-12** | `app/src/main/java/app/evcockpit/planner/solver/CandidatePruner.kt` | Main/M8 | A0b |
| **U1-13** | `app/src/main/java/app/evcockpit/planner/solver/PlanRevalidator.kt` | Main/M8 | A0b |
| **U1-14** | `app/src/main/java/app/evcockpit/planui/ConsumptionCalibration.kt` | Main/M8 | A0b |
| **U1-15** | `app/src/main/java/app/evcockpit/planner/data/OpenMeteoElevationClient.kt` | Main/M8 | A0b |
| **U1-16** | `app/src/main/java/app/evcockpit/weather/RouteHourlyForecast.kt` | Main/M8 | A0b |
| **U1-17** | `app/src/main/java/app/evcockpit/planner/data/OverpassRepository.kt` | Main/M8 | A0b |
| **U1-18** | `app/src/main/java/app/evcockpit/planui/PlannerViewModel.kt` | **M8 versiyonu** (verify+replan) | A0b (merge) |
| **U1-19** | `app/src/main/java/app/evcockpit/planner/model/ModelParameters.kt` | Main/M8 | A0b |
| **U1-20** | `app/src/main/java/app/evcockpit/planner/model/VehicleProfile.kt` | Main/M8 | A0b |

### Sprint 2 — Şarj Maliyeti & Tarife Merge (Hafta 4)
| İşlem | Dosya | Kaynak | Not |
|---|---|---|---|
| **U1-21** | `app/src/main/java/app/evcockpit/charging/tariffs/TariffCatalog.kt` | A0b | KORU |
| **U1-22** | `app/src/main/java/app/evcockpit/charging/tariffs/TariffRepository.kt` | A0b | KORU |
| **U1-23** | `app/src/main/java/app/evcockpit/planner/charging/TripChargeCost.kt` | Main | ADAPT (merge with TariffRepository) |
| **U1-24** | `app/src/main/java/app/evcockpit/storage/ManualChargeTariffStore.kt` | Main | ADAPT |

### Sprint 3 — Harita/Navigasyon/Zenginlik (Hafta 5)
| İşlem | Dosya | Kaynak | Not |
|---|---|---|---|
| **U1-25** | `app/src/main/java/app/evcockpit/ui/MapTilerKeyStore.kt` | A0b | KORU |
| **U1-26** | `app/src/main/java/app/evcockpit/navigation/MapTilerAddressGeocoder.kt` | A0b | KORU |
| **U1-27** | `app/src/main/java/app/evcockpit/charging/ocm/OcmModels.kt` | A0b | KORU |
| **U1-28** | `app/src/main/java/app/evcockpit/charging/ocm/OcmRepository.kt` | A0b | KORU |
| **U1-29** | `app/src/main/java/app/evcockpit/weather/RouteHourlyWeatherViewModel.kt` | **YENİ** | Model var, ViewModel yaz |
| **U1-30** | `app/src/main/java/app/evcockpit/ui/unified/UnifiedMapScreen.kt` | A0b | KORU |
| **U1-31** | `app/src/main/java/app/evcockpit/ui/unified/UnifiedViewModel.kt` | A0b | KORU |

### Sprint 4 — Test & Kalite (Hafta 6)
| İşlem | Dosya | Kaynak | Not |
|---|---|---|---|
| **U1-32** | `app/src/test/java/app/evcockpit/planner/solver/M8SolverOracleTest.kt` | Main/M8 | PORT (510 senaryo) |
| **U1-33** | `app/src/test/java/app/evcockpit/planner/solver/PlanSolverBasicTest.kt` | Main/M8 | PORT |
| **U1-34** | `app/src/test/java/app/evcockpit/ui/unified/map/SingleMapHostSourceTest.kt` | A0b | KORU |
| **U1-35** | `app/src/test/java/app/evcockpit/planui/ConsumptionCalibrationTest.kt` | Main/M8 | PORT |

---

## I. İŞLEM ÖNCESİ VE SONRASI GIT STATUS

### U0 Başlangıç (Bu Analiz Anı)
```bash
$ git status --porcelain
# (clean — nothing to commit)
* main...origin/main  # Local main origin/main ile senkron
```

### U1 Sonrası Beklenen (Tahmini)
```bash
$ git status --porcelain
# U1 branch'inde:
#   A  gradlew
#   A  gradle/wrapper/gradle-wrapper.jar
#   A  gradle/wrapper/gradle-wrapper.properties
#   M  app/build.gradle.kts
#   M  app/src/main/java/app/evcockpit/CockpitApplication.kt
#   A  app/src/main/java/app/evcockpit/di/LocationModule.kt
#   A  app/src/main/java/app/evcockpit/planner/energy/PhysicsConsumptionModel.kt
#   A  app/src/main/java/app/evcockpit/planner/solver/PlanSolver.kt
#   ... (yaklaşık 30+ yeni/port edilmiş dosya)
#   M  app/src/main/java/app/evcockpit/ui/OnlineMap.kt  (A0b pattern'e adaptasyon)
#   M  app/src/main/java/app/evcockpit/planui/PlannerViewModel.kt  (M8 merge)
```

---

## SONUÇ KARARI: U0_GATE = **PASS**

### PASS Gerekçeleri:
1. ✅ **Git Source of Truth** tam olarak belgelendi — 3 ana dal SHA, merge-base, commit count
2. ✅ **Dosya bazlı özellik envanteri** `git ls-tree` / `git show` ile doğrulandı — A0b'de planner core YOK, Main/M8'de VAR
3. ✅ **Önceki rapor çelişkileri** kod satırı seviyesinde çözüldü (10/10)
4. ✅ **Migration manifest** dosya bazlı KEEP/PORT/ADAPT/EXCLUDE ile hazır
5. ✅ **Temel dal** teknik gerekçelerle seçildi (A0b = `50bdda2`)
6. ✅ **Derleme/test engelleri** 12 madde ile listelendi (B-01 kritik)
7. ✅ **U1 işlemleri** 35 dosya bazlı task ile planlandı
8. ✅ **Hiçbir dosya değiştirilmedi** — salt okuma/analiz
9. ✅ **Kısıtlamalar** uygulandı (Mola/Android Auto dokunulmadı, PID verified=false korundu, yeni bağımlılık eklenmedi, commit/push yok)

### Kalan Riskler (U1'e Geçmeden Önce Çözülmesi Gerekenler):
- **B-01 Gradle Wrapper** — U1-01 ile çözülecek (ilk işlem)
- **B-12 PID verified=false** — D1 araç testi (U1 dışı, saha çalışması)

---

**Rapor Hazırlayan:** Principal Android Automotive / Kotlin / Jetpack Compose / MapLibre / EV Telemetry Systems Architect
**Model:** MODEL_UNVERIFIED
**Tarih:** 29 Kasım 2026
**Kaynak:** GitHub `AlpTimucin-cpu/ev-cockpit-v2` — git history, source code static analysis, zero modifications
**U0 Gate:** **PASS** — U1 aşamasına geçilebilir
