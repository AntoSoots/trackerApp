# TrackerApp — IoT & Tervise Jälgimise Rakendus

> **Professionaalne, turvaline ja modulaarne IoT ja terviseandmete jälgimisrakendus**
> Märts 2026 | Versioon 1.0.0

## 📋 Sisukord

- [Ülevaade](#ülevaade)
- [Arhitektuur](#arhitektuur)
- [Tehnoloogiad](#tehnoloogiad)
- [Andmevoo diagramm](#andmevoo-diagramm)
- [Süsteemi arhitektuur](#süsteemi-arhitektuur)
- [Alustamine (Arendus)](#alustamine-arendus)
- [Tootmiskeskkond (Docker)](#tootmiskeskkond-docker)
- [Seadmepluginad](#seadmepluginad)
- [Uue seadme lisamine](#uue-seadme-lisamine)
- [Keelte lisamine](#keelte-lisamine)
- [API dokumentatsioon](#api-dokumentatsioon)
- [Turvalisus](#turvalisus)
- [Arenduse tegevuskava](#arenduse-tegevuskava)

---

## Ülevaade

**TrackerApp** on täielikult modulaarne IoT ja tervise jälgimise rakendus, mis ühendab:

- 🏃 **Tervisejälgimine** — HUAWEI Watch GT5 Pro andmete lugemine Google Health Connect (Android) ja Apple HealthKit (iOS) kaudu
- 🍖 **BBQ Monitor** — Inkbird ISC-028BW Bluetooth termomeetri temperatuuriandmete reaalajas jälgimine
- 🤖 **Tehisintellekti mootori** — anomaaliate tuvastamine, tervise nõustamine ja BBQ "seisaku" (stall) faasi ennustamine
- 🌍 **Täielik lokaliseering** — Eesti ja inglise keele tugi
- 🔒 **Kõrgturvalisus** — OWASP Top 10 järgimine, OAuth2/OpenID Connect autentimine

### Peamised võimalused

| Funktsioon | Kirjeldus |
|-----------|-----------|
| Südame löögisageduse monitor | Reaalajas HR ja HRV jälgimine, tahhükardia/bradükardia hoiatused |
| BBQ seisaku tuvastamine | Temperatuuriplateau automaatne tuvastamine, lõpuaja ennustamine |
| Modulaarne pluginate süsteem | Uue seadme lisamine ilma põhikoodi muutmata |
| WebSocket teavitused | Reaalajas AI teavitused STOMP/WebSocket kaudu |
| Eesti keel | Täielik ET/EN lokaliseering i18next abil |

---

## Arhitektuur

TrackerApp järgib **heksagonaalset arhitektuuri** (Ports & Adapters) koos **pluginate süsteemiga** seadmete lisamiseks.

### Kõrgetasemeline ülevaade

```
┌─────────────────────────────────────────────────────────────┐
│                    Mobiilirakendus (Expo/RN)                 │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │  Armatuurlaud│  │   Tervis    │  │    BBQ Monitor      │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
│  ┌─────────────────────────────────────────────────────┐     │
│  │           Seadmepluginad (DevicePlugin IF)          │     │
│  │  HuaweiGT5ProPlugin    │    InkbirdISC028BWPlugin   │     │
│  └─────────────────────────────────────────────────────┘     │
└─────────────────────────────┬───────────────────────────────┘
                              │ HTTPS + JWT Bearer
                              ▼
┌─────────────────────────────────────────────────────────────┐
│              Taustarakendus (Spring Boot 4 / Java 25)        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐   │
│  │/api/health   │  │ /api/bbq     │  │  WebSocket/STOMP │   │
│  └──────────────┘  └──────────────┘  └──────────────────┘   │
│  ┌──────────────────────────────────────────────────────┐    │
│  │              AI Arutlusmootor                        │    │
│  │  HealthReasoningEngine  │  BbqReasoningEngine        │    │
│  └──────────────────────────────────────────────────────┘    │
│  ┌──────────────────────────────────────────────────────┐    │
│  │              Seadmepluginad (Backend)                │    │
│  │  HuaweiGT5ProPlugin     │  InkbirdISC028BWPlugin     │    │
│  └──────────────────────────────────────────────────────┘    │
└──────────┬───────────────────────────┬──────────────────────┘
           │                           │
           ▼                           ▼
┌──────────────────┐         ┌─────────────────────┐
│   TimescaleDB    │         │   Keycloak (OAuth2)  │
│  (PostgreSQL +   │         │   /realms/trackerapp │
│  ajaread.)       │         └─────────────────────┘
└──────────────────┘
```

---

## Tehnoloogiad

| Kiht | Tehnoloogia | Versioon |
|------|-------------|----------|
| Mobiilirakendus | React Native + Expo | ~55.0.9 |
| Mobiili keel | TypeScript | ~5.8.0 |
| Olekuhaldus | Zustand | ^5.0.0 |
| Andmepäringud | TanStack Query | ^5.0.0 |
| Lokaliseering | i18next + react-i18next | ^24.0.0 |
| Taustarakendus | Spring Boot | 4.0.5 |
| JVM | Java | 25 |
| Andmebaas | TimescaleDB (PostgreSQL) | pg16 |
| Autentimine | Keycloak (OAuth2/OIDC) | 26.0 |
| Sõnumivahendus | RabbitMQ (STOMP) | 4.x |
| Konteineriseerimine | Docker + Docker Compose | latest |

---

## Andmevoo diagramm

```mermaid
flowchart TD
    A[HUAWEI GT5 Pro] -->|Health Connect / HealthKit| B[Mobiilirakendus]
    C[Inkbird ISC-028BW] -->|Bluetooth BLE| D[Home Assistant / Tuya Cloud]
    D -->|REST API| E[Backend API]
    B -->|POST /api/health/readings\nJWT Bearer| E
    E -->|Salvesta| F[(TimescaleDB\nHypertable)]
    E -->|Analüüsi| G{AI Arutlusmootor}
    G -->|Tervisestsenaarium 1\nHR/HRV kõrvalekalle| H[HealthReasoningEngine]
    G -->|BBQ stsenaarium 2\nSeisaku tuvastamine| I[BbqReasoningEngine]
    H -->|AiInsight| J[AlertService]
    I -->|AiInsight| J
    J -->|WebSocket STOMP\n/topic/alerts| B
    B -->|Kuva teavitus| K[Kasutaja]
    F -->|Päring| E
    E -->|GET /api/health/insights| B
```

---

## Süsteemi arhitektuur

```mermaid
C4Context
    title TrackerApp — Süsteemi kontekst

    Person(user, "Kasutaja", "Kasutab mobiilirakendust tervise ja BBQ jälgimiseks")

    System(mobile, "TrackerApp Mobiil", "React Native + Expo\nAndmete kuvamine ja seadmete haldamine")

    System_Ext(healthConnect, "Google Health Connect\n/ Apple HealthKit", "Platvorm terviseandmete jaoks")
    System_Ext(huawei, "HUAWEI GT5 Pro", "Kantav terviseseade")
    System_Ext(inkbird, "Inkbird ISC-028BW", "BBQ termomeeter")
    System_Ext(homeAssistant, "Home Assistant\n/ Tuya Cloud", "IoT integratsioon")

    System_Boundary(backend, "TrackerApp Taustarakendus") {
        System(api, "Spring Boot API", "REST API + WebSocket")
        System(ai, "AI Mootor", "Anomaaliate tuvastamine")
        SystemDb(db, "TimescaleDB", "Ajaread andmebaas")
        System(auth, "Keycloak", "OAuth2 / OIDC")
    }

    Rel(user, mobile, "Kasutab")
    Rel(mobile, healthConnect, "Loeb andmeid")
    Rel(huawei, healthConnect, "Sünkroniseerib")
    Rel(inkbird, homeAssistant, "BLE andmed")
    Rel(homeAssistant, api, "REST API")
    Rel(mobile, api, "HTTPS + JWT")
    Rel(mobile, auth, "OAuth2 login")
    Rel(api, db, "JDBC")
    Rel(api, ai, "Analüüs")
    Rel(ai, mobile, "WebSocket teavitused")
```

---

## Pluginate arhitektuur

```mermaid
classDiagram
    class DevicePlugin {
        <<interface>>
        +getDeviceId() String
        +getDeviceName() String
        +fetchReadings() List~DeviceReading~
        +isAvailable() boolean
    }

    class DevicePluginRegistry {
        -plugins Map~String, DevicePlugin~
        +getPlugin(deviceId) Optional~DevicePlugin~
        +getAllPlugins() List~DevicePlugin~
        +getAvailablePlugins() List~DevicePlugin~
    }

    class HuaweiGT5ProPlugin {
        +getDeviceId() "HUAWEI_GT5_PRO"
        +fetchReadings() List~DeviceReading~
        +createReading(type, value, unit) DeviceReading
    }

    class InkbirdISC028BWPlugin {
        -dataSource String
        +getDeviceId() "INKBIRD_ISC028BW"
        +fetchReadings() List~DeviceReading~
        +createProbeReading(probe, temp) DeviceReading
    }

    class ReasoningEngine {
        <<interface>>
        +getScenarioId() String
        +supports(reading) boolean
        +analyze(readings, language) Optional~AiInsight~
    }

    class HealthReasoningEngine {
        +getScenarioId() "HEALTH_MONITOR"
        +analyze(readings, lang) Optional~AiInsight~
    }

    class BbqReasoningEngine {
        +getScenarioId() "BBQ_MONITOR"
        +analyze(readings, lang) Optional~AiInsight~
    }

    DevicePlugin <|.. HuaweiGT5ProPlugin
    DevicePlugin <|.. InkbirdISC028BWPlugin
    DevicePluginRegistry o-- DevicePlugin
    ReasoningEngine <|.. HealthReasoningEngine
    ReasoningEngine <|.. BbqReasoningEngine
```

---

## Alustamine (Arendus)

### Eeltingimused

- Java 25 (soovituslikult [SDKMAN](https://sdkman.io/): `sdk install java 25-tem`)
- Node.js 22+ ja npm/pnpm
- Docker ja Docker Compose
- Git

### 1. Andmebaas (arenduseks)

```bash
# Käivita ainult TimescaleDB arenduseks
docker compose up -d timescaledb keycloak

# Oota kuni andmebaas on valmis
docker compose logs -f timescaledb
```

### 2. Taustarakendus

```bash
cd backend

# Kopeeri keskkonna muutujad
cp .env.example .env  # Muuda vajalikud väärtused

# Käivita Maven wrapper
./mvnw spring-boot:run

# Rakendus käivitub aadressil: http://localhost:8080
# Tervisekontroll: http://localhost:8080/actuator/health
```

### 3. Mobiilirakendus

```bash
cd frontend

# Installi sõltuvused
npm install

# Käivita Expo arenduserver
npx expo start

# Skaneeri QR-koodi Expo Go rakendusega
# Või vajuta:
#   a - Android emulaator
#   i - iOS simulaator
#   w - veebibrauser
```

### Keskkonna muutujad (backend)

Loo fail `backend/.env` (ära lisa Git'i!):

```env
TIMESCALEDB_URL=jdbc:postgresql://localhost:5432/trackerdb
TIMESCALEDB_USER=trackeruser
TIMESCALEDB_PASSWORD=dev_password_changeme
OAUTH2_ISSUER_URI=http://localhost:8180/realms/trackerapp
OAUTH2_JWK_SET_URI=http://localhost:8180/realms/trackerapp/protocol/openid-connect/certs
HA_URL=http://homeassistant.local:8123
HA_TOKEN=your_ha_long_lived_token
INKBIRD_SOURCE=home-assistant
```

### Keskkonna muutujad (frontend)

Loo fail `frontend/.env.local`:

```env
EXPO_PUBLIC_API_URL=http://localhost:8080
```

---

## Tootmiskeskkond (Docker)

### Kiirkäivitus

```bash
# 1. Kopeeri keskkonna muutujate näidisfail
cp .env.example .env

# 2. Muuda paroolid failis .env (KOHUSTUSLIK!)
nano .env

# 3. Käivita kõik teenused
docker compose up -d

# 4. Jälgi logisid
docker compose logs -f backend

# 5. Kontrolli, kas kõik töötab
docker compose ps
```

### Teenuste aadressid

| Teenus | URL | Kirjeldus |
|--------|-----|-----------|
| Backend API | http://localhost:8080 | Spring Boot REST API |
| Keycloak Admin | http://localhost:8180/admin | Identiteedihaldur |
| RabbitMQ Admin | http://localhost:15672 | Sõnumivahenduslogi |

### Keycloak seadistamine (esimene käivitus)

```bash
# Ava Keycloak admin konsool
open http://localhost:8180/admin

# 1. Logi sisse (admin / admin_changeme)
# 2. Loo uus realm: "trackerapp"
# 3. Loo klient: "trackerapp-mobile" (public client)
# 4. Loo klient: "trackerapp-backend" (confidential client)
# 5. Seadista redirect URIs: trackerapp://* ja exp://*
```

### Docker Compose teenuste graafik

```mermaid
graph LR
    TimescaleDB --> |terve| Keycloak
    TimescaleDB --> |terve| RabbitMQ
    Keycloak --> |käivitunud| Backend
    RabbitMQ --> |terve| Backend
    Backend --> |terve| Mobiil[Mobiilirakendus]
```

---

## Seadmepluginad

### HUAWEI Watch GT5 Pro

**Andmete kogumise meetod:** Google Health Connect (Android) / Apple HealthKit (iOS)

| Mõõtik | Tüüp | Ühik |
|--------|------|------|
| Südame löögisagedus | `HEART_RATE` | bpm |
| HRV | `HRV` | ms |
| Vere hapnikusisaldus | `SPO2` | % |
| Sammud | `STEPS` | sammu/päev |
| Stressitase | `STRESS` | 0-100 |

**Seadistus:**
```yaml
# android/app/src/main/AndroidManifest.xml
<uses-permission android:name="android.permission.health.READ_HEART_RATE" />
<uses-permission android:name="android.permission.health.READ_HEART_RATE_VARIABILITY" />
```

### Inkbird ISC-028BW

**Andmete kogumise meetod:** Home Assistant (eelistatud) või Tuya Cloud SDK

| Mõõtik | Tüüp | Ühik |
|--------|------|------|
| Anduri 1 temperatuur | `TEMPERATURE_PROBE_1` | °C |
| Anduri 2 temperatuur | `TEMPERATURE_PROBE_2` | °C |
| (kuni 6 andurit) | ... | °C |

**Home Assistant seadistus:**

```yaml
# configuration.yaml (Home Assistant)
sensor:
  - platform: inkbird
    scan_interval: 300
    devices:
      - mac: "XX:XX:XX:XX:XX:XX"
        name: inkbird_bbq
```

**Backend `.env` seadistus:**

```env
INKBIRD_SOURCE=home-assistant
HA_URL=http://192.168.1.100:8123
HA_TOKEN=eyJ0eXAiOiJKV1QiLCJhbGc...
INKBIRD_PROBE_COUNT=2
```

---

## Uue seadme lisamine

TrackerApp kasutab **pluginate arhitektuuri** — uue seadme lisamine on lihtne ja ei nõua põhikoodi muutmist.

### Samm 1: Loo backendi plugin

```java
// src/main/java/com/trackerapp/plugin/mynewdevice/MyNewDevicePlugin.java
package com.trackerapp.plugin.mynewdevice;

import com.trackerapp.plugin.DevicePlugin;
import com.trackerapp.plugin.DeviceReading;
import org.springframework.stereotype.Component;
import java.util.List;

@Component  // Spring leiab selle automaatselt!
public class MyNewDevicePlugin implements DevicePlugin {

    @Override
    public String getDeviceId() { return "MY_NEW_DEVICE"; }

    @Override
    public String getDeviceName() { return "Minu Uus Seade"; }

    @Override
    public List<DeviceReading> fetchReadings() {
        // Implementeeri andmete lugemine siia
        return List.of();
    }

    @Override
    public boolean isAvailable() { return true; }
}
```

### Samm 2: Loo fronendi plugin

```typescript
// frontend/src/plugins/MyNewDevicePlugin.ts
import { DevicePlugin, DeviceReading } from './DevicePlugin';

export class MyNewDevicePlugin implements DevicePlugin {
  readonly deviceId = 'MY_NEW_DEVICE';
  readonly deviceName = 'Minu Uus Seade';

  async isAvailable(): Promise<boolean> { return true; }

  async fetchReadings(): Promise<DeviceReading[]> {
    // Implementeeri platvormi-spetsiifiline lugemine
    return [];
  }
}
```

### Samm 3 (valikuline): Lisa uus AI arutlusmootor

```java
@Component
public class MyDeviceReasoningEngine implements ReasoningEngine {
    @Override
    public String getScenarioId() { return "MY_DEVICE_MONITOR"; }

    @Override
    public boolean supports(DeviceReading reading) {
        return "MY_NEW_DEVICE".equals(reading.deviceId());
    }

    @Override
    public Optional<AiInsight> analyze(List<DeviceReading> readings, String language) {
        // Implementeeri anomaaliate tuvastamine
        return Optional.empty();
    }
}
```

**See ongi kõik!** Spring Boot avastab uue plugina automaatselt `@Component` annotatsiooni kaudu.

---

## Keelte lisamine

### Samm 1: Lisa tõlkefail

```bash
# Loo uus keelefail (nt prantsuse keel)
cp frontend/src/i18n/locales/en.json frontend/src/i18n/locales/fr.json
# Tõlgi kõik väärtused prantsuse keelde
```

### Samm 2: Registreeri keel i18n konfiguratsioonis

```typescript
// frontend/src/i18n/index.ts
import fr from './locales/fr.json';

const resources = {
  en: { translation: en },
  et: { translation: et },
  fr: { translation: fr },  // Lisa siia
};

export const supportedLanguages = ['en', 'et', 'fr'];  // Lisa siia
```

### Samm 3: Lisa backendi AI mootoris

```java
// Näide HealthReasoningEngine.java-s
private AiInsight buildHighHrInsight(String language) {
    return switch (language) {
        case "et" -> new AiInsight(SCENARIO_ID, WARNING, "Eesti tekst...", "Soovitus...", Instant.now());
        case "fr" -> new AiInsight(SCENARIO_ID, WARNING, "Texte français...", "Suggestion...", Instant.now());
        default   -> new AiInsight(SCENARIO_ID, WARNING, "English text...", "Suggestion...", Instant.now());
    };
}
```

---

## API dokumentatsioon

### Tervise API

```
POST /api/health/readings          Andmete sisestamine Health Connectist
GET  /api/health/readings?metric=  Lugemine mõõtiku järgi
GET  /api/health/insights?lang=et  AI analüüs (ET/EN)
```

**Näide — andmete sisestamine:**

```bash
curl -X POST http://localhost:8080/api/health/readings \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"metricType": "HEART_RATE", "value": 72, "unit": "bpm"}'
```

### BBQ API

```
POST /api/bbq/sessions/{id}/readings          Temperatuuri sisestamine
GET  /api/bbq/sessions/{id}/readings?probe=1  Anduri andmed
GET  /api/bbq/sessions/{id}/insights?lang=et  AI seisaku analüüs (ET/EN)
```

**Näide — BBQ seansi loomine:**

```bash
curl -X POST http://localhost:8080/api/bbq/sessions/my-session-1/readings \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"probeIndex": 1, "temperatureCelsius": 68.5}'
```

### WebSocket (STOMP)

```
ws://localhost:8080/ws

Tellimine:
  /topic/alerts          Kõik teavitused
  /user/queue/alerts     Kasutaja-spetsiifilised teavitused
```

---

## Turvalisus

TrackerApp järgib **OWASP Top 10** standardeid:

| OWASP | Kaitse |
|-------|--------|
| A01 Broken Access Control | OAuth2 JWT + Spring Security, rollipõhine juurdepääs |
| A02 Cryptographic Failures | HTTPS kohustuslik, secrets .env failides |
| A03 Injection | JPA parameetriseeritud päringud, @Valid validatsioon |
| A04 Insecure Design | Pluginate eraldamine, Defense in Depth |
| A05 Security Misconfiguration | Keycloak, aktuaatori endpointide piiramine |
| A06 Vulnerable Components | Sõltuvuste regulaarne uuendamine |
| A07 Auth Failures | Keycloak brute-force kaitse, JWT lühike eluiga |
| A09 Logging Failures | Spring Actuator + struktureeritud logimine |

### Paroolide haldamine

⚠️ **TÄHTIS:** Muuda kõik vaikimisi paroolid enne tootmiskäivitust!

```bash
# .env fail (ÄRA lisa Git'i!)
TIMESCALEDB_PASSWORD=tugevParool123!
KEYCLOAK_ADMIN_PASSWORD=AdminParool456!
RABBITMQ_PASS=RabbitParool789!
```

---

## Arenduse tegevuskava (Märts 2026)

```mermaid
gantt
    title TrackerApp — Arendustegevuskava Q2 2026
    dateFormat  YYYY-MM-DD
    section Sprint 1 (Valmis)
    Projekti bootstrap           :done, 2026-03-01, 7d
    Backend plugin arhitektuur   :done, 2026-03-01, 7d
    Frontend scaffolding         :done, 2026-03-01, 7d
    Docker Compose setup         :done, 2026-03-01, 7d
    section Sprint 2
    Keycloak integratsioon       :active, 2026-03-08, 7d
    Health Connect Android       :2026-03-08, 7d
    HealthKit iOS                :2026-03-15, 7d
    section Sprint 3
    Home Assistant Inkbird        :2026-03-22, 7d
    WebSocket reaalaeg           :2026-03-22, 7d
    section Sprint 4
    AI mootori täiustamine       :2026-04-01, 14d
    Graafiku visualiseerimine    :2026-04-01, 14d
    section Release
    Beta testimine               :2026-04-15, 14d
    Tootmiskäivitus              :milestone, 2026-05-01, 0d
```

---

## Projekti struktuur

```
trackerApp/
├── README.md                    # See fail (eesti keeles)
├── docker-compose.yml           # Tootmis-Docker Compose
├── .gitignore
├── backend/                     # Spring Boot 4 / Java 25
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/trackerapp/
│       ├── TrackerAppApplication.java
│       ├── config/
│       │   ├── SecurityConfig.java      # OAuth2/JWT + OWASP
│       │   ├── TimescaleDBConfig.java   # Andmebaasi konfiguratsioon
│       │   └── WebConfig.java          # WebSocket/STOMP
│       ├── plugin/
│       │   ├── DevicePlugin.java        # Plugina liides
│       │   ├── DevicePluginRegistry.java
│       │   ├── DeviceReading.java
│       │   ├── huawei/
│       │   │   └── HuaweiGT5ProPlugin.java
│       │   └── inkbird/
│       │       └── InkbirdISC028BWPlugin.java
│       ├── ai/
│       │   ├── ReasoningEngine.java     # AI liides
│       │   ├── AiInsight.java
│       │   ├── HealthReasoningEngine.java
│       │   └── BbqReasoningEngine.java
│       ├── model/
│       ├── repository/
│       ├── service/
│       └── controller/
├── frontend/                    # React Native + Expo + TypeScript
│   ├── package.json
│   ├── tsconfig.json
│   ├── app.json
│   ├── app/
│   │   ├── _layout.tsx
│   │   └── (tabs)/
│   │       ├── index.tsx        # Armatuurlaud
│   │       ├── health.tsx       # Tervise monitor
│   │       └── bbq.tsx          # BBQ monitor
│   └── src/
│       ├── i18n/                # ET + EN tõlked
│       ├── plugins/             # Seadmepluginad
│       ├── services/            # API kliendid
│       ├── store/               # Zustand olek
│       └── types/               # TypeScript tüübid
└── docker/
    └── timescaledb/
        └── init.sql             # TimescaleDB hüpertabelid
```

---

## Litsents

MIT Litsents — vaata `LICENSE` faili.

---

*TrackerApp — Loodud ❤️ kasutades React Native, Spring Boot ja TimescaleDB*