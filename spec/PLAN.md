# Plan Implementacji PillStack - TDD & Architektura Heksagonalna

**Diagnostyka wysyłki przypomnień Push (✅ DONE)**
- Po każdym slocie logowane są łączne liczby użytkowników, subskrypcji, wysyłek zakończonych sukcesem/błędem oraz użytkowników bez subskrypcji
- Błędy grupowane są według typu wyjątku; endpointy i identyfikatory użytkowników nie trafiają do logów
- Testy obejmują brak subskrypcji oraz mieszaną wysyłkę zakończoną sukcesem i błędem
- Zaktualizowano `SPEC.md` i instrukcję sprawdzania logów produkcyjnych

**Akcje i nawigacja powiadomień slotowych (✅ DONE)**
- Push przypomnienia niesie klucz slotu; kliknięcie treści otwiera `/slot/morning` lub `/slot/evening`
- Akcje „Weź”/„Pomiń” z service workera wywołują odpowiednie API batcha z ciasteczkami sesji; przy błędzie otwierają ekran slotu
- Web Push ustawia `Urgency.HIGH`; worker ustawia `requireInteraction` i znacznik czasu jako best effort. Żaden standard webowy nie gwarantuje pozycji powiadomienia w centrum iOS, a iOS może nie pokazać akcji
- Testy helperów frontendowych oraz testy metadanych przypomnienia backendu; frontendowy build i lint przechodzą
- Zaktualizowano `SPEC.md` i instrukcję testu push

**Zamykanie formularza z animacją i blokada poziomego przewijania (✅ DONE)**
- Po dodaniu leku formularz zamyka się animacją, a karta leku pojawia się na liście z animacją; błędy zapisu nie zamykają formularza
- Animacje respektują ustawienie ograniczenia ruchu; ręczne zamknięcie formularza również jest animowane
- Pola formularzy używają tekstu 16 px, aby zapobiec auto-zoomowi iOS; poziomy overflow jest ucinany bez ograniczania przewijania pionowego
- Testy regresyjne dashboardu i formularza; `npm run test -- --run` (43 testy), `npm run lint` i `npm run build` przechodzą
- Zaktualizowano wymagania UX w `SPEC.md`

**Poprawka etykiety „Inna liczba” (✅ DONE)**
- Zmieniono etykietę i nazwę dostępną przy niestandardowym uzupełnianiu zapasu; zaktualizowano test widoku i wymaganie FR-10b

**Kroczące logowanie remember-me i blokada overscroll (✅ DONE)**
- Każde uwierzytelnione żądanie odnawia 30-dniowy remember-me cookie; podpisany czas pierwotnego logowania wymusza ponowne logowanie po 180 dniach, także po restarcie backendu
- Wylogowanie usuwa znacznik maksymalnego czasu, a ciasteczka zachowują `HttpOnly`, `SameSite=Lax` i konfigurację `Secure`
- `overscroll-behavior-y: none` zatrzymuje przeciąganie poza górną i dolną krawędź bez blokowania zwykłego scrollowania
- Testy rotacji, limitu absolutnego, odporności znacznika na modyfikację i etykiety; `:backend:test`, 43 testy frontendowe, lint i build przechodzą
- Zaktualizowano `SPEC.md` (FR-1c, FR-1d, NFR-S10)

**Spójna lista leków slotu i animacja statusu w miejscu akcji (✅ DONE)**
- Leki slotu renderują się we wspólnym panelu z separatorami zamiast osobnych kart
- Po udanej akcji wybrany przycisk rozwija się w status w tym samym obszarze; TAKE zielony, SKIP szary; animacja zmienia szerokość bez skalowania tekstu i trwa 600 ms
- Testy sprawdzają układ listy, położenie/status akcji oraz zachowanie tego samego przycisku w animacji; 46 testów frontendowych, lint i build przechodzą
- Zaktualizowano `SPEC.md` (FR-9a, NFR-S10)

## Status Migracji

**Polskie nazwy slotów i przypomnienia o 09:00 / 21:00 (✅ DONE)**
- Historia tłumaczy `Morning`/`Evening` również w opisach starszych zdarzeń; push używa tytułów „Rano” i „Wieczór”; klucze API pozostają bez zmian
- Przypomnienia dawek działają domyślnie o 09:00 i 21:00 `Europe/Warsaw`; nowa konfiguracja używa tych godzin, a istniejąca domyślna 08:00/20:00 zostanie zaktualizowana bez nadpisywania godzin niestandardowych
- Codzienny alert niskiego zapasu pozostaje o 12:00
- Testy harmonogramu, tytułu push, aktualizacji domyślnych godzin i spolszczenia historii; testy frontendowe (38) i backendowe przechodzą
- Pełny frontendowy build i lint przechodzą
- Zaktualizowano `SPEC.md` i `PRODUCTION_GUIDE.md`

**Stały przycisk „Wróć” na ekranie historii (frontend ✅, dokumentacja ✅)**
- Przejrzano frontend: znaleziono dwa przyciski „Wróć” — na ekranie slotu i historii; przycisk slotu był już przypięty do lewego górnego rogu
- Przypięto przycisk historii do lewego górnego rogu i dodano odstęp nad treścią
- Test `AuditLogView.test.tsx` weryfikuje pozycję stałą i odstęp treści; testy i lint przechodzą
- Zaktualizowano `SPEC.md` (FR-14a, widok 6.3)

**Uproszczenie widoku slotu i blokada obu akcji po zdarzeniu (frontend ✅, dokumentacja ✅)**
- `SlotPage`: pokazuje nazwę slotu, skonfigurowaną godzinę oraz listę nazw leków z dawkowaniem; usunięto zapasy/dni, datę i historię dnia
- Po dzisiejszym TAKE albo SKIP obie akcje są zastąpione pełnoszerokim statusem wariantu 1 z godziną; usunięto „Weź ponownie”/„Weź mimo to”/„Pomiń ponownie”; wyświetlany jest najnowszy status dla slotu
- Przycisk „Wróć" jest stale przyklejony do lewego górnego rogu ekranu; dodatkowy odstęp chroni nagłówek slotu przed zasłonięciem
- Testy `SlotPage.test.tsx` obejmują oddzielny wiersz nawigacji, dawkowanie bez zapasu oraz zastąpienie obu przycisków po TAKE/SKIP; testy i lint przechodzą
- Zaktualizowano `SPEC.md` (FR-9a, widok 6.2)

**Historia dodania/edycji leku i dni zapasu (w trakcie — backend ✅, frontend ✅, dokumentacja ✅)**
- Backend: dodano typ zdarzenia `CREATE`; tworzenie leku zapisuje zdarzenie audytu, edycja (`EDIT`) zapisuje zdarzenie z opisem zmiany zapasu, a `PURCHASE` nadal zapisuje każde zwiększenie zapasu
- API: `MedicationResponse.daysRemaining` zwraca pełne dni zapasu na podstawie sumy dawek slotowych; `null`, jeśli lek nie ma dawkowania; typy frontendowe wygenerowane ponownie z OpenAPI
- Frontend: historia rozróżnia „Dodanie leku”, „Edycja”, „Zwiększenie zapasu” i „Powiadomienie”; dashboard i strona slotu pokazują, na ile dni wystarczy zapas (≤14 dni wyróżnione)
- Testy: testy use case'ów tworzenia/edycji, kontrolera API, historii i widoków; `./gradlew build`, `npm run lint`, `npm run test -- --run` (36 testów) i `npm run build` przechodzą
- Zaktualizowano `SPEC.md` (FR-9c, FR-10c)

**Czytelna lista leków i codzienny alert uzupełnienia zapasu (w trakcie implementacji)**
- Frontend: karty leków z pełną, niezacinaną nazwą; dawka/opakowanie, sloty, zapas i dni mają oddzielne wiersze; niski zapas wyróżniony; brak dawkowania pokazuje wyjaśnienie
- Backend: codzienny próg `daysRemaining <= 60`; jeden zbiorczy Push per konto i subskrypcja, sortowany od najpilniejszego, do trzech nazw plus liczba pozostałych; brak harmonogramu pomijany; zdarzenie audytu zbiorcze
- Scheduler: codziennie o 12:00 `Europe/Warsaw`; kliknięcie push nawiguje do dashboardu
- Testy: `LowStockAlertServiceTest`, `LowStockAlertSchedulerTest`, testy karty listy; pełny build i testy wymagają końcowej weryfikacji
- Zaktualizowano `SPEC.md` (FR-12)

**Poprawki UX: walidacja, Dawka/Opakowanie, edycja, zbiorcze zapasy, kontekst dnia (✅ DONE)**
- Backend: migracja `V2__medication_details.sql` (`dose`, `package_size`); pola w `Medication`, `CreateMedicationCommand`, `CreateMedicationRequest`, `MedicationResponse`, `MedicationEntity`/`MedicationMapper`; nowy `UpdateMedicationUseCase` + `PUT /api/medications/{id}` z kontrolą właściciela i unikalności nazwy
- Frontend: współdzielony `MedicationForm` (wszystkie pola od razu, „Dawka", „Opakowanie (szt.)", puste/`0` w slotach = nieplanowane); edycja inline w `MedicationList`; jeden przycisk „Uzupełnij zapasy" z chipem `+1 opak.`, „Inna ilość", zbieraniem zmian dla wielu leków i jednym „Zapisz zmiany" (podsumowanie bez sumy tabletek); `SlotPage` z kontekstem dnia, statusem z audytu i sekcją „Dziś w tym slocie"
- Testy TDD: `MedicationTest`, `UpdateMedicationUseCaseTest`, `MedicationControllerTest`, `AddMedicationForm.test.tsx`, `MedicationList.test.tsx`, `SlotPage.test.tsx`, `App.test.tsx`; zaktualizowano `api-types.ts`; `npm run lint`, `npm run test -- --run` i `./gradlew build` przechodzą
- Zaktualizowano `SPEC.md` (FR-6a–6c, FR-9a–9b, FR-10b, NFR-S10, makiety)

**Spolszczenie UI, układ dashboardu i favicon (✅ DONE)**
- Frontend: pełne spolszczenie widoków (dashboard, lista leków, formularz, slot, historia, stany ładowania/puste/błędy); klucze slotów API (`Morning/Evening`) bez zmian
- Dashboard: lista leków jako główna sekcja; formularz dodawania zwijany pod „+ Dodaj lek”; jednorazowe/rzadkie akcje (powiadomienia/wyloguj/historia) przeniesione do dyskretnego paska na dole
- Favicon/ikony: dodano `favicon.svg`, podpięto w `index.html`, odświeżono SVG/PNG ikon PWA
- Testy: zaktualizowano testy frontendu do polskich etykiet; `npm run test -- --run` i `:frontend:build` przechodzą

**Logowanie hasłem właściciela bez maila (✅ DONE)**
- Powód: rezygnacja z zewnętrznego dostawcy poczty (SendGrid) upraszcza produkcję do jednej usługi Railway + PostgreSQL
- Backend: `OwnerPasswordAuthenticator` (BCrypt z `PILLSTACK_OWNER_PASSWORD`), `InvalidPasswordException`, `POST /api/auth/login` przyjmuje `{"password":"..."}` i ustawia sesję + 30-dniowe remember-me
- Usunięto cały przepływ magic link, e-maili, `TokenCleanupScheduler`, zależność `sendgrid-java` i wymagane zmienne `SENDGRID_*` / `PILLSTACK_BASE_URL`
- Frontend: `LoginPage` z polem hasła i obsługą błędu 401; usunięto `VerifyPage` i trasę `/auth/verify`
- Testy: `OwnerPasswordAuthenticatorTest`, `AuthControllerTest`, `LoginPage.test.tsx`; zaktualizowano testySPA/produkcyjne; `./gradlew build` przechodzi

**Migracja Java → Kotlin (✅ DONE - Commit: 7aece8a)**
- Zmigrowaniu wszystkich komponentów z Java do Kotlin
- Przełączenie z Java 25 na Java 21 (ze względu na kompatybilność z Kotlin 2.1.0)
- Użycie Kotlin data classes zamiast Java records
- Zaktualizowano testy architektoniczne do obsługi zależności Kotlina

**Usunięcie modułu szablonowego `issues` (✅ DONE)**
- Powód: encja `@Table(name = "issues")` była wciąż skanowana przez `BackendApplication`, ale nie istniała w migracji Flyway V1 → `ddl-auto: validate` blokował start aplikacji
- Usunięto: `backend/src/main/java/com/github/pigeon/issues/**` oraz `backend/src/test/java/com/github/pigeon/issues/**`
- Zawężono `@EntityScan` i `@EnableJpaRepositories` w `BackendApplication.java` do pakietu `info.adamdziedzic.pillstack`
- Dodano test regresji `BackendApplicationSmokeTest` (start aplikacji z walidacją schematu)
- Usunięto z `ArchitectureTest.java` reguły dotyczące nieistniejących już kontrolerów i fasad `com.github.pigeon.issues`
- Weryfikacja: `./gradlew build` przechodzi (testy architektury PillStack bez zmian)

**Rozwiązanie konfliktu beanów e-mail (✅ DONE)**
- Powód: `ConsoleEmailAdapter` był `@Component` z `@ConditionalOnMissingBean`, który nie widział jeszcze beana z `SendGridConfiguration` → przy `SENDGRID_API_KEY` istniały dwa beany `SendEmailPort`
- Usunięto `SendGridConfiguration.kt`; `SendGridProperties` i wszystkie definicje beanów przeniesiono do nowej `EmailConfiguration.kt`
- `sendGridEmailAdapter` zależy od `@ConditionalOnProperty("pillstack.sendgrid.api-key")`, `consoleEmailAdapter` zależy od `@ConditionalOnMissingBean(SendEmailPort::class)`
- Usunięto adnotacje `@Component`/`@ConditionalOnMissingBean` z `ConsoleEmailAdapter`
- Dodano test regresji `BackendApplicationWithSendGridSmokeTest` (start aplikacji z kluczem SendGrid, dokładnie jeden `SendEmailPort` typu `SendGridEmailAdapter`)
- Weryfikacja: testy startu aplikacji z kluczem i bez klucza przechodzą, `./gradlew build` przechodzi

**SPA fallback w gotowym JARze (✅ DONE)**
- Powód: w zbudowanym JARze `/login`, `/auth/verify`, `/slot/morning`, `/audit-log` zwracały 404 (history fallback istniał tylko w Vite)
- Dodano `com.github.pigeon.web.SpaWebConfiguration` z `WebMvcConfigurer.addViewControllers()` mapującym trasy SPA na bezwzględny `forward:/index.html`
- W `WebSecurityConfiguration` trasy SPA są `permitAll` (klient sam przekierowuje niezalogowanych do `/login`); `/api/**` pozostaje `authenticated`
- Dodano test regresji `SpaRoutingTest` (profil `prod`): deep-linki forwardują do `/index.html`, niezalogowany `GET /api/medications` dostaje 403
- Dodano `SpaDeepLinkIntegrationTest` (prawdziwy serwer HTTP + frontend na classpath testów): wykrył, że względny `forward:index.html` powodował 404 i nieskończony forward (StackOverflowError) dla `/slot/morning`
- Weryfikacja: `./gradlew build` przechodzi, deep-linki zwracają HTML z gotowego JAR-a

**Naprawa Dockerfile (✅ DONE)**
- Powód: `openjdk:25-jdk` nie istnieje na Docker Hub (404), a `COPY build/libs/*.jar` kopiował dwa jar-y (boot + `-plain`)
- Zmiana na `eclipse-temurin:25-jre` (najnowsze LTS zgodnie z decyzją), jawną nazwę `medicine-cabinet.jar`, użytkownika nie-root, `EXPOSE 8080`
- `.dockerignore` wyklucza `**/*-plain.jar`, `.git`, `**/node_modules` i niepotrzebne katalogi `build/` (kontekst zmniejszony z ~934 MB do ~91 MB)
- Zaktualizowano `PRODUCTION_GUIDE.md` (jawna nazwa jar-a i obraz bazowy)
- Weryfikacja: `docker build -t pillstack:verify .` zakończony sukcesem; kontener uruchomiony z `SPRING_PROFILES_ACTIVE=dev` ma Javę 25 LTS, `/actuator/health` = UP, `/login` = 200 (deep-link SPA działa w kontenerze)

**Wieloetapowy Dockerfile (✅ DONE)**
- Powód: obraz kopiował JAR z hosta, więc Railway/Docker wymagał wcześniejszego `./gradlew build`; brak jawnego toolchainu frontendu powodował konflikt JVM 21 (backend) vs 25 (obraz budujący)
- Dockerfile buduje teraz JAR w etapie `eclipse-temurin:21-jdk`, a uruchamia go na `eclipse-temurin:25-jre`
- `frontend/build.gradle.kts` ma jawny toolchain 21, a `settings.gradle.kts` stałą `rootProject.name = "medicine-cabinet"` (powtarzalna nazwa JAR-a niezależnie od katalogu)
- `.dockerignore` wyklucza `**/.gradle`, `**/node_modules`, `**/build` i `screenshots`
- Zaktualizowano `PRODUCTION_GUIDE.md` (rozdział 3.4 i konfiguracja frontendu bez `VITE_VAPID_PUBLIC_KEY`)
- Weryfikacja: `docker build -t pillstack:verify .` przechodzi, kontener startuje w profilu `prod` z H2, `/actuator/health` = UP; pełny `./gradlew build` zielony

**Normalizacja DATABASE_URL (✅ DONE)**
- Powód: `application-prod.yaml` używało `${DATABASE_URL}` bez prefiksu `jdbc:`, którego wymaga Hikari; Railway dostarcza `postgresql://…`
- Zmiana na `${DATABASE_JDBC_URL:jdbc:${DATABASE_URL}}` – opcjonalna zmiana pozwala nadpisać URL (np. dla schematu `postgres://…`)
- Dodano `ProductionDatabaseUrlTest` (profil `prod`, bez bazy): sprawdza prefiks dla URL-a Railway oraz pierwszeństwo `DATABASE_JDBC_URL`
- Zaktualizowano `PRODUCTION_GUIDE.md` i `SPEC.md` (NFR-S5)
- Weryfikacja: `./gradlew build` przechodzi

**Domyślne sloty dla nowego użytkownika (✅ DONE)**
- Powód: `MagicLinkService.generateLink()` tworzyło `AppUser` bez `TimeSlotConfiguration`; `GET /api/slots` zwracało 404, strona slotu pokazywała „Unknown slot", a `DoseReminderService` nie widział nowego użytkownika
- Wstrzyknięto `TimeSlotConfigurationRepository` do `MagicLinkService` i do beana w `PillStackConfiguration`
- Przy rejestracji nowego użytkownika zapisywana jest konfiguracja domyślna; istniejący użytkownik nie jest nadpisywany (obecnie stare domyślne godziny są migrowane przy starcie)
- Dodano testy jednostkowe (TDD: RED na brakującym parametrze konstruktora → GREEN), zaktualizowano `SPEC.md` (FR-4)
- Weryfikacja: `./gradlew build` przechodzi

**Izolacja danych w endpointsie stock (✅ DONE)**
- Powód: IDOR – `POST /api/medications/{id}/stock` nie pobierał `Principal`, a serwis aktualizował lek znaleziony po ID bez sprawdzenia właściciela (potwierdzone realnym żądaniem: zmiana cudzego zapasu 29 → 1028)
- `AddStockCommand` zawiera teraz `userId`; `MedicationController` przekazuje `UserId.fromString(principal.name)`; serwis odrzuca cudzy lek tym samym `IllegalArgumentException` co nieistniejący (`404`)
- Testy TDD: RED na brakujący parametr konstruktora, GREEN po implementacji; dodany test odrzucenia cudzego leku bez `save()` i bez zdarzenia audytowego; test kontrolera sprawdza `userId` w komendzie
- Zaktualizowano `SPEC.md` (NFR-S8)
- Weryfikacja: `./gradlew build` przechodzi; realna próba ataku dwoma użytkownikami na działającym JARze zwraca 404 i nie zmienia zapasu

**Naprawa rejestracji push i ikon PWA (✅ DONE)**
- Powód: `GET /api/push/vapid-key` zwraca `{"publicKey":"…"}`, ale klient czytał odpowiedź przez `.text()` i przekazywał cały JSON do `pushManager.subscribe()` – rejestracja powiadomień zawsze kończyła się wyjątkiem
- Zmiana w `PushNotificationToggle.tsx`: `.json<{ publicKey: string }>()` i przekazanie `publicKey`
- Test jednostkowy (TDD: RED na starym kodzie, GREEN po zmianie) sprawdza argument `applicationServerKey`
- Ikony: wygenerowane z istniejącego SVG pliki `pwa-icon-192.png`, `pwa-icon-512.png` i `apple-touch-icon.png`; manifest Vite używa PNG, `index.html` wskazuje `apple-touch-icon.png` i favikony PillStack
- Zaktualizowano `PRODUCTION_GUIDE.md` (VAPID tylko w backendzie, wymagania iOS) oraz `SPEC.md` (FR-3)
- Weryfikacja: testy frontendu, pełny build i zawartość zbudowanego manifestu

**Trwałe logowanie w PWA (✅ DONE)**
- Powód: `JSESSIONID` był sesyjny i istniał tylko w pamięci backendu; zamknięcie PWA lub restart serwera wymagało ponownego logowania
- `WebSecurityConfiguration` rejestruje `TokenBasedRememberMeServices` z 30-dniowym tokenem HMAC (klucz `PILLSTACK_REMEMBER_ME_KEY`) oraz wbudowany `LogoutFilter` dla `POST /api/auth/logout`
- `AuthController.verify` wydaje cookie remember-me; `UsernamePasswordAuthenticationToken` przenosi jako „password" identyfikator użytkownika (postsynthetic `UserDetailsService` w konfiguracji)
- Dodano `LogoutButton` w Dashboard (czyści cache React Query i wraca do `/login`)
- Testy TDD: RED na brak `loginSuccess` w verify i na brak komponentu, GREEN po implementacji; zaktualizowano `SPEC.md` (FR-1c)
- Weryfikacja: testy backendu i frontendu, pełny build, realne HTTP z cookie remember-me po restarcie backendu

**Strefa czasowa powiadomień (✅ DONE)**
- Powód: cron 8:00/20:00 działał w domyślnej strefie serwera (UTC na Railway), więc w Polsce powiadomienia przychodziły ok. 10:00/22:00 latem
- `@Scheduled` w `DoseReminderScheduler` ma teraz `zone = "Europe/Warsaw"` dla obu slotów
- Test jednostkowy (TDD: RED na brak strefy, GREEN po zmianie) sprawdza adnotację obu metod
- `PRODUCTION_GUIDE.md`: zamiast „8:00/20:00 UTC" podano `Europe/Warsaw`
- Pozostaje otwarte: harmonogram nadal nie czyta indywidualnych `TimeSlotConfiguration` użytkownika (wybrano minimalną zmianę)

**Twardnienie ciasteczek (✅ DONE)**
- Powód: `JSESSIONID` i `remember-me` miały tylko `HttpOnly`; brakowało `Secure` i `SameSite`
- `WebSecurityConfiguration` dodaje `ServletContextInitializer` dla ciasteczka sesyjnego oraz `setCookieCustomizer` dla `remember-me`: `Secure` i `SameSite=Lax`, gdy `pillstack.cookies.secure` jest włączone
- `application.yaml`: domyślnie `false` (lokalny HTTP działa); `application-prod.yaml`: `true` z możliwością nadpisania przez `PILLSTACK_COOKIES_SECURE`
- Test TDD (RED na brak nowych metod i flag, GREEN po implementacji) sprawdza oba ciasteczka; zaktualizowano `SPEC.md` (FR-1d) i przewodnik produkcyjny
- CSRF pozostaje wyłączone – `SameSite` jest tylko częściową ochroną, pełne CSRF wymagałoby odrębnej zmiany w frontendzie
- Weryfikacja: pełny build oraz realne `Set-Cookie` z JAR-a z włączonym `Secure`

**Aktualizacja zależności frontendu (✅ DONE)**
- Powód: `npm audit --omit=dev` raportował 9 podatności produkcyjnych (1 critical, 7 high, 1 moderate)
- `npm audit fix` oraz `npm update` (bez zmian łamiących) zaktualizowały `frontend/package-lock.json`; `package.json` bez zmian
- `npm audit --omit=dev` → 0 podatności; pełny `npm audit` → 4 moderate wyłącznie w narzędziach dev (`glob`, `minimatch`, `vite-plugin-pwa`, `workbox-build`), których naprawa wymaga obniżenia `vite-plugin-pwa` do 1.1.0 – odłożone jako decyzja
- Weryfikacja: 30 testów frontendu, `npm run lint`, `npm run build` i pełny `./gradlew build` przechodzą
- Zaktualizowano `SPEC.md` (NFR-S9)

**Jedno konto właściciela (✅ DONE)**
- Powód: `MagicLinkService.generateLink` zakładał konto i domyślne sloty dla każdego nieznanego adresu, więc samo logowanie tworzyło użytkowników
- `MagicLinkService` tylko szuka istniejącego użytkownika; nieznany e-mail kończy się bez wysyłki i bez zapisu, a kontroler nadal zwraca tę samą odpowiedź
- Nowy `OwnerAccountInitializer` przy starcie tworzy konto z `PILLSTACK_OWNER_EMAIL` (lub używa istniejącego) i uzupełnia sloty 08:00/20:00; ID jest zgodne z danymi seedowanymi w dev
- `application.yaml` ma domyślny adres dev, `application-prod.yaml` wymaga `PILLSTACK_OWNER_EMAIL`
- Zmiana `PILLSTACK_OWNER_EMAIL` przemianowuje istniejące konto (po adresie, stałym ID albo jedynemu kontu), zamiast zakładać nowe i tracić dane
- Testy TDD: RED na zakładanie konta dla nieznanego adresu, brak inicjalizatora i zmianę adresu właściciela; GREEN po implementacji
- `PillStackDataSeederConfiguration` działa tylko poza profilem `prod`, więc produkcja nie dostaje przykładowych leków; test w `SpaRoutingTest` pilnuje pustej listy leków
- Zaktualizowano `SPEC.md` (FR-2) i przewodnik produkcyjny
- Weryfikacja: pełny build oraz realne HTTP w profilach `dev` i `prod` (nieznany e-mail bez maila; właściciel dostaje link i może się zweryfikować; po restarcie konto istnieje; produkcja ma pustą listę leków)

## Architektura Pakietów

Struktura pakietów dla `info.adamdziedzic.pillstack`:

```
info.adamdziedzic.pillstack/
  ├── domain/                 # Czysta logika biznesowa (niezależna od Springa)
  │   ├── model/              # Agregaty, Value Objects (Medication, Dosage)
  │   └── port/               # Interfejsy (Ports)
  │       ├── in/             # Input Ports (Use Cases np. TakeDoseUseCase)
  │       └── out/            # Output Ports (Repository interfaces)
  ├── application/            # Implementacja Input Ports (Serwisy aplikacyjne)
  └── infrastructure/         # Adaptery (technologia)
      ├── adapter/
      │   ├── persistence/    # Adapter bazy danych (JPA, Mappery)
      │   └── web/            # Adapter REST API (Kontrolery, DTO)
      └── configuration/      # Konfiguracja Springa (Beany)
```

## Faza 1: Domenowy Rdzeń (TDD od wewnątrz na zewnątrz)

*Zaczynamy od czystej domeny, bez frameworków. Testy definiują zachowanie logiki biznesowej.*

### 1.1. Setup Pakietów i ArchUnit ✅ DONE
- **TDD/Test:** Napisz test `ArchitectureTest` w `backend/src/test/java/info/adamdziedzic/pillstack/`, który definiuje reguły heksagonalne:
  - Pakiet `domain` nie może zależeć od `infrastructure` ani `application`
  - Pakiet `application` może zależeć tylko od `domain`
  - Pakiet `infrastructure` może zależeć od `domain` i `application`
- **Impl:** Utwórz strukturę katalogów `info/adamdziedzic/pillstack/{domain,application,infrastructure}`
- **Weryfikacja:** Test ArchUnit przechodzi (nawet dla pustych pakietów)
- **Commit:** d6f8f2a

### 1.2. Model Domenowy: Medication (Stan) ✅ DONE
- **TDD/Test:** Utwórz `MedicationTest` (Unit test w `backend/src/test/`)
  - Test: `shouldInitializeWithStock` - sprawdza tworzenie leku z nazwą i początkowym stanem
  - Test: `shouldRequirePositiveStock` - sprawdza walidację ujemnego stanu
- **Impl:** Stwórz klasę `Medication` w `domain/model` (preferowany `record` lub klasa z prywatnymi polami)
- **Weryfikacja:** Testy przechodzą
- **Commit:** c976dbd

### 1.3. Model Domenowy: Logika Zmniejszania Stanu ✅ DONE
- **TDD/Test:** Rozszerz `MedicationTest`:
  - Test: `shouldReduceStockWhenTakingDose` - sprawdza zmniejszanie stanu
  - Test: `shouldThrowExceptionWhenStockWouldBeNegative` - sprawdza rzucanie wyjątku przy próbie przekroczenia stanu
- **Impl:** Dodaj metodę biznesową `decreaseStock(int amount)` do `Medication`
- **Weryfikacja:** Wszystkie testy logiki biznesowej przechodzą
- **Commit:** a62a836

### 1.4. Model Domenowy: TimeSlot & Dosage (Value Objects) ✅ DONE
- **TDD/Test:** Utwórz `TimeSlotTest` i `DosageTest`:
  - Test: `shouldCreateValidTimeSlot` - sprawdza tworzenie slotu z nazwą i godziną
  - Test: `shouldRejectInvalidHour` - walidacja godzin (0-23)
  - Test: `shouldCreateDosageWithQuantity` - sprawdza tworzenie dawki
- **Impl:** Stwórz Value Objects `TimeSlot` i `Dosage` w `domain/model`
- **Weryfikacja:** Testy niezmienności (immutability) i walidacji przechodzą
- **Commit:** bc35077

### 1.5. Model Domenowy: Mapowanie Dawkowania ✅ DONE
- **TDD/Test:** Rozszerz `MedicationTest`:
  - Test: `shouldStoreDosagePerTimeSlot` - sprawdza przechowywanie mapy dawkowania
  - Test: `shouldCalculateDailyConsumption` - sprawdza sumowanie dawek dziennych
- **Impl:** Dodaj do `Medication` mapę `Map<TimeSlot, Dosage>` i metodę `calculateDailyConsumption()`
- **Weryfikacja:** Testy przechodzą
- **Commit:** abad5da

## Faza 2: Porty i Aplikacja (TDD z Mockami)

*Implementujemy warstwę Use Case, mockując porty wyjściowe.*

### 2.1. Porty Wyjściowe (Output Ports) ✅ DONE
- **Impl:** Zdefiniuj interfejs `MedicationRepository` w `domain/port/out`:
  - Metody: `save(Medication)`, `findById(MedicationId)`, `findAll()`, `findAllByUserId(UserId)`
- **Weryfikacja:** Kod kompiluje się (brak testów dla samych interfejsów)
- **Commit:** 78105c3

### 2.2. Use Case: Tworzenie Leku ✅ DONE
- **TDD/Test:** Utwórz `CreateMedicationUseCaseTest` (używając Mockito):
  - Test: `shouldSaveMedicationToRepository` - mockuje repozytorium, weryfikuje wywołanie `save()`
  - Test: `shouldReturnCreatedMedication` - sprawdza zwracany obiekt
- **Impl:**
  - Stwórz interfejs `CreateMedicationUseCase` w `domain/port/in`
  - Stwórz implementację `MedicationManagementService` w `application/`
- **Weryfikacja:** Testy jednostkowe serwisu przechodzą
- **Commit:** 7e008f0

### 2.3. Use Case: Przyjmowanie Dawek (Akcja Grupowa) ✅ DONE
- **TDD/Test:** Utwórz `TakeDoseBatchUseCaseTest`:
  - Test: `shouldDecreaseStockForAllMedicationsInSlot` - mockuje repo, sprawdza logikę operacji grupowej
  - Test: `shouldSkipMedicationsWithInsufficientStock` - pomija leki z niewystarczającym stanem (zamiast rzucania wyjątku)
  - Test: `shouldTakeDoseFromSufficientAndSkipInsufficient` - bierze tylko z wystarczającym stanem
  - Test: `shouldOnlyProcessMedicationsWithDosageForGivenTimeSlot` - filtrowanie leków
  - Test: `shouldReturnEmptyListWhenNoMedicationsForTimeSlot` - przypadek brzegowy
- **Impl:**
  - Stwórz interfejs `TakeDoseBatchUseCase` w `domain/port/in`
  - Dodaj implementację w `MedicationManagementService`
  - **Uwaga:** Operacja grupowa pomija leki z niewystarczającym stanem zamiast failować całą grupę
- **Weryfikacja:** Testy przechodzą
- **Commit:** 1998d1a, 9918f75 (zmiana zachowania: skip zamiast throw)

> **UWAGA:** `TakeDoseBatchUseCase` jest podstawą akcji "Weź" na stronie slotu. W Fazie 5.5 dodany zostanie `SkipDoseBatchUseCase` dla akcji "Pomiń".

### 2.4. Use Case: Dodawanie Zapasu ✅ DONE
- **TDD/Test:** Utwórz `AddStockUseCaseTest`:
  - Test: `shouldIncreaseStockBySpecifiedAmount` - sprawdza dodawanie zapasu
  - Test: `shouldThrowExceptionWhenMedicationNotFound` - obsługa braku leku
  - Test: `shouldHandleAddingZeroStock` - przypadek brzegowy (0)
  - Test: `shouldRejectNegativeStockAddition` - walidacja ujemnej wartości
- **Impl:**
  - Stwórz interfejs `AddStockUseCase` w `domain/port/in`
  - Dodaj metodę `increaseStock` do modelu Medication
  - Dodaj implementację w `MedicationManagementService`
- **Weryfikacja:** Testy przechodzą
- **Commit:** 6c9ab75

## Faza 3: Adapter Persystencji (Integracyjne TDD)

*Implementujemy prawą stronę heksagonu (Adapter Sterowany).*

### 3.1. Test Integracyjny Repozytorium
- **TDD/Test:** Utwórz `MedicationPersistenceAdapterTest` z `@DataJpaTest`:
  - Test: `shouldSaveAndLoadMedication` - zapisuje i odczytuje encję
  - Test: `shouldFindAllMedicationsForUser` - filtrowanie po użytkowniku
  - Test: `shouldMapDomainEntityCorrectly` - sprawdza mapper
- **Impl:**
  - Stwórz `MedicationEntity` (JPA) w `infrastructure/adapter/persistence`
  - Stwórz `SpringDataMedicationRepository` (interface extends JpaRepository)
  - Stwórz `MedicationPersistenceAdapter` implementujący port `MedicationRepository`
  - Zaimplementuj mapper (Entity <-> Domain)
- **Weryfikacja:** Test integracyjny z bazą H2 przechodzi

### 3.2. Encja TimeSlotConfiguration
- **TDD/Test:** Utwórz `TimeSlotConfigurationPersistenceTest`:
  - Test: `shouldSaveAndLoadTimeSlotConfiguration` - sprawdza persystencję konfiguracji
- **Impl:**
  - Stwórz `TimeSlotConfigurationEntity` i odpowiedni adapter
  - Stwórz port `TimeSlotConfigurationRepository`
- **Weryfikacja:** Testy integracyjne przechodzą

## Faza 4: Adapter Webowy (TDD od zewnątrz do wewnątrz) ✅ DONE

*Implementujemy lewą stronę heksagonu (Adapter Sterujący).*

### 4.1. Test Akceptacyjny: Lista Leków
- **TDD/Test:** Utwórz `MedicationControllerTest` (`@WebMvcTest`):
  - Test: `GET_medications_shouldReturnEmptyList` - zwraca 200 OK z pustą listą
  - Test: `GET_medications_shouldReturnAllUserMedications` - zwraca leki użytkownika
- **Impl:**
  - Stwórz `MedicationController` w `infrastructure/adapter/web`
  - Stwórz DTO: `MedicationResponse`
  - Wstrzyknij (zmockowany w teście) Use Case
- **Weryfikacja:** Test kontrolera przechodzi

### 4.2. Test Akceptacyjny: Tworzenie Leku
- **TDD/Test:** Rozszerz `MedicationControllerTest`:
  - Test: `POST_medications_shouldCreateMedication` - zwraca 201 Created
  - Test: `POST_medications_shouldValidateRequest` - zwraca 400 dla nieprawidłowych danych
- **Impl:**
  - Stwórz DTO: `CreateMedicationRequest`
  - Dodaj endpoint POST w kontrolerze
  - Dodaj walidację Jakarta Validation
- **Weryfikacja:** Testy API przechodzą

### 4.3. Test Akceptacyjny: Akcja Dawki ✅ DONE
- **TDD/Test:** Utwórz `DoseActionControllerTest`:
  - Test: `POST_actions_takeBatch_shouldReturn200` - sukces akcji
  - Test: `POST_actions_takeBatch_shouldReturn409OnInsufficientStock` - konflikt stanu
- **Impl:**
  - Stwórz `DoseActionController`
  - Stwórz DTO: `TakeDoseBatchRequest`
  - Endpoint: `POST /api/actions/take-batch`
- **Weryfikacja:** Testy przechodzą

> **UWAGA:** Endpoint grupowy `POST /api/actions/take-batch` jest używany przez frontend. W Fazie 5.5 zostanie dodany `POST /api/actions/skip-batch` dla akcji "Pomiń".

### 4.4. Konfiguracja i Łączenie (E2E Smoke Test)
- **TDD/Test:** Utwórz `PillStackApplicationSmokeTest` (`@SpringBootTest`):
  - Test: `contextLoads` - sprawdza, czy kontekst wstaje
  - Test: `fullFlowIntegrationTest` - pełny przepływ: create -> take -> verify stock
- **Impl:**
  - Utwórz klasę konfiguracyjną `PillStackConfiguration` w `infrastructure/configuration`
  - Zdefiniuj beany domenowe (np. `@Bean MedicationManagementService`)
- **Weryfikacja:** Aplikacja uruchamia się, pełny przepływ działa

### 4.5. Aktualizacja ArchUnit
- **Test:** Rozszerz `ArchitectureTest` o reguły specyficzne dla PillStack:
  - Kontrolery muszą być w pakiecie `..infrastructure.adapter.web..`
  - Kontrolery muszą być package-private
  - Serwisy aplikacyjne muszą implementować porty z `domain.port.in`
- **Weryfikacja:** Testy architektoniczne przechodzą

## Faza 5: Frontend (UI sterowane testami)

### 5.1. Generowanie Typów API
- **Zadanie:** Uruchomienie `npm run generate-types` w `frontend/`
- **Weryfikacja:** Plik `api-types.ts` zawiera typy dla Medication

### 5.2. Dashboard UI - Lista Leków
- **TDD/Test:** Utwórz `MedicationList.test.tsx`:
  - Test: `shouldDisplayEmptyState` - wyświetla komunikat, gdy brak leków
  - Test: `shouldDisplayMedicationList` - wyświetla listę z danymi
- **Impl:**
  - Stwórz komponent `MedicationList.tsx`
  - Użyj React Query do pobrania danych
- **Weryfikacja:** Testy komponentów przechodzą

### 5.3. Dashboard UI - Nawigacja do Slotów ✅ DONE (wymaga przebudowy → Faza 5.5)
- **Uwaga:** Pierwotnie zaimplementowano przycisk "Weź Wszystko" (operacja grupowa). Wymaga przebudowy na widoki per-slot z przyciskami "Weź" / "Pomiń".
- **Commit:** 66e0dfd (oryginalna implementacja operacji grupowej — do przebudowy)

### 5.4. Formularz Dodawania Leku
- **TDD/Test:** Utwórz `AddMedicationForm.test.tsx`:
  - Test: `shouldValidateRequiredFields` - walidacja formularza
  - Test: `shouldSubmitValidForm` - wysyłka danych
- **Impl:**
  - Stwórz komponent z React Hook Form + Zod
  - Podpięcie do mutation
- **Weryfikacja:** Testy przechodzą

### 5.5. Przebudowa UX: Grupowe Akcje Slotowe Weź/Pomiń na Stronach Slotów
*Zastępuje pojedynczy "Weź Wszystko" oddzielnymi stronami Rano/Wieczór, każda z dwoma przyciskami grupowymi: "Weź" — przyjmij cały slot, oraz "Pomiń" — pomiń cały slot.*

#### 5.5.1. Backend: Use Case SkipDoseBatch ✅ DONE
- **TDD/Test:** Utwórz `SkipDoseBatchUseCaseTest`:
  - Test: `shouldReturnSkippedMedicationsForSlot` - zwraca leki z dawką w danym slocie bez zmiany stanu
  - Test: `shouldReturnEmptyListWhenNoMedicationsForSlot` - przypadek brzegowy
- **Impl:**
  - Stwórz interfejs `SkipDoseBatchUseCase` w `domain/port/in`
  - Stwórz komendę `SkipDoseBatchCommand` (userId, slotName, hour)
  - Dodaj implementację w `MedicationManagementService` — zwraca listę leków w slocie bez modyfikacji stanu
- **Weryfikacja:** Testy przechodzą

#### 5.5.2. Backend: Endpoint skip-batch ✅ DONE
- **TDD/Test:** Rozszerz `DoseActionControllerTest`:
  - Test: `POST_actions_skipBatch_shouldReturn200` - sukces akcji skip
  - Test: `POST_actions_skipBatch_shouldReturn200WithEmptyList` - brak leków w slocie
- **Impl:**
  - Dodaj endpoint `POST /api/actions/skip-batch` w `DoseActionController`
  - Stwórz DTO: `SkipDoseBatchRequest` (analogiczne do `TakeDoseBatchRequest`)
- **Weryfikacja:** Testy WebMvc przechodzą

#### 5.5.3. Frontend: Routing (TanStack Router) ✅ DONE
- **TDD/Test:** Utwórz testy nawigacji:
  - Test: `shouldNavigateToMorningSlot` - kliknięcie "Rano" prowadzi do `/slot/morning`
  - Test: `shouldNavigateToEveningSlot` - kliknięcie "Wieczór" prowadzi do `/slot/evening`
- **Impl:**
  - Zainstaluj i skonfiguruj TanStack Router
  - Stwórz trasy: `/` (dashboard), `/slot/morning`, `/slot/evening`
- **Weryfikacja:** Testy nawigacji przechodzą

#### 5.5.4. Frontend: Strona Slotu z Grupowymi Akcjami Weź/Pomiń ✅ DONE
- **TDD/Test:** Utwórz `SlotPage.test.tsx`:
  - Test: `shouldDisplayMedicationsForSlot` - wyświetla leki danego slotu
  - Test: `shouldCallTakeBatchOnTakeClick` - kliknięcie "Weź" wywołuje POST /api/actions/take-batch
  - Test: `shouldCallSkipBatchOnSkipClick` - kliknięcie "Pomiń" wywołuje POST /api/actions/skip-batch
  - Test: `shouldUpdateStockOptimistically` - optymistyczna aktualizacja po "Weź"
- **Impl:**
  - Stwórz komponent `SlotPage.tsx` z listą leków w slocie i dwoma przyciskami grupowymi: "Weź" / "Pomiń"
  - React Query mutations dla take-batch i skip-batch
  - Optymistyczna aktualizacja stanu po "Weź"
  - Leki z niewystarczającym stanem mają wizualne ostrzeżenie (ale nie blokują przycisku — operacja grupowa pomija je automatycznie)
- **Weryfikacja:** Testy komponentów przechodzą

#### 5.5.5. Frontend: Usunięcie starego "Weź Wszystko" i aktualizacja Dashboardu ✅ DONE
- **Impl:**
  - Usuń przycisk "Weź Wszystko" z `MedicationList.tsx`
  - Usuń `takeBatchMutation` z komponentu listy (przeniesiony do `SlotPage`)
  - Dashboard wyświetla nawigację do slotów (Rano / Wieczór) + ogólną listę leków z zapasem
- **Weryfikacja:** Testy zaktualizowane, brak regresji

### 5.6. Formularz Tworzenia Leku z Harmonogramem Dawkowania
*Rozszerzenie formularza dodawania leku o opcjonalne pola harmonogramu dawkowania (nazwa slotu, ilość).*

#### 5.6.1. Backend: Dodanie dosageSchedule do CreateMedicationRequest ✅ DONE
- **TDD/Test:** Rozszerz `MedicationControllerTest`:
  - Test: `should create medication with dosage schedule` - weryfikuje mapowanie slotów z requestu do domeny
- **Impl:**
  - Stwórz `DosageSlotRequest` DTO (hour, quantity)
  - Dodaj `dosageSchedule: Map<String, DosageSlotRequest>? = null` do `CreateMedicationRequest`
  - Mapuj w kontrolerze do `TimeSlot`/`Dosage` obiektów domeny
- **Weryfikacja:** Testy przechodzą

#### 5.6.2. Frontend: Regeneracja typów API ✅ DONE
- **Zadanie:** Uruchomienie `npm run generate-types` w `frontend/`
- **Weryfikacja:** `api-types.ts` zawiera `DosageSlotRequest` i zaktualizowany `CreateMedicationRequest`

#### 5.6.3. Frontend: Pola harmonogramu w AddMedicationForm ✅ DONE
- **TDD/Test:** Rozszerz `AddMedicationForm.test.tsx`:
  - Test: `shouldSubmitFormWithDosageSchedule` - wysyłka z polami slotów
- **Impl:**
  - Dodaj pola Morning (hour + quantity) i Evening (hour + quantity) do formularza
  - Walidacja Zod — pola opcjonalne, ale jeśli podane, hour 0-23 i quantity > 0
  - Mapuj do `dosageSchedule` w request body
- **Weryfikacja:** Testy przechodzą

### 5.6.4. Refaktor: Predeclared Slots (Godziny slotów konfigurowane per użytkownik, nie per lek) ✅ DONE
*Godziny slotów są konfigurowane JEDNORAZOWO per użytkownik poprzez `TimeSlotConfiguration`, NIE per lek. Lek deklaruje jedynie, do jakich slotów (nazw) należy i jaką ilość przyjmuje w każdym slocie. Formularz NIE powinien mieć pól godzin per lek.*

#### 5.6.4a. Domain: Zmiana modelu dawkowania ✅ DONE
- **TDD/Test:** Zaktualizuj `MedicationTest`:
  - Zmień `dosageSchedule` z `Map<TimeSlot, Dosage>` na `Map<String, Dosage>` (slot name → dosage)
  - Zaktualizuj `calculateDailyConsumption()` testy
- **Impl:**
  - Zmień `Medication.dosageSchedule` na `Map<String, Dosage>`
  - Zaktualizuj `calculateDailyConsumption()`
  - `TimeSlot` przestaje być kluczem mapy (ale value object zostaje jako część `TimeSlotConfiguration`)
- **Weryfikacja:** Testy domenowe przechodzą

#### 5.6.4b. Application: Aktualizacja Use Case'ów ✅ DONE
- **TDD/Test:** Zaktualizuj testy use case'ów:
  - `CreateMedicationUseCaseTest` — command używa `Map<String, Dosage>`
  - `TakeDoseBatchUseCaseTest` — command używa `slotName` (bez `hour`), service pobiera hour z `TimeSlotConfigurationRepository`
  - `SkipDoseBatchUseCaseTest` — analogicznie
- **Impl:**
  - Zmień `CreateMedicationCommand` na `Map<String, Dosage>`
  - Zmień `TakeDoseBatchCommand`/`SkipDoseBatchCommand` — usuń `hour`, service pobiera z `TimeSlotConfigurationRepository`
  - Wstrzyknij `TimeSlotConfigurationRepository` do `MedicationManagementService`
- **Weryfikacja:** Testy aplikacyjne przechodzą

#### 5.6.4c. Persistence: Aktualizacja formatu JSON dosageSchedule ✅ DONE
- **TDD/Test:** Zaktualizuj `MedicationPersistenceAdapterTest`:
  - Sprawdź round-trip z nowym formatem `Map<String, Dosage>`
- **Impl:**
  - Zaktualizuj `MedicationMapper` dla nowego formatu
  - Zaktualizuj `MedicationEntity` serializację JSON
- **Weryfikacja:** Testy integracyjne przechodzą

#### 5.6.4d. Web: Uproszczenie DTO i nowy endpoint /api/slots ✅ DONE
- **TDD/Test:** Zaktualizuj `MedicationControllerTest`:
  - `CreateMedicationRequest.dosageSchedule` zmienia się na `Map<String, Int>` (slot name → quantity, bez `DosageSlotRequest`)
  - Nowy test: `GET /api/slots` zwraca konfigurację slotów użytkownika
- **Impl:**
  - Uprość `CreateMedicationRequest` — `dosageSchedule: Map<String, Int>?` zamiast `Map<String, DosageSlotRequest>?`
  - Usuń `DosageSlotRequest` DTO
  - Zaktualizuj `MedicationResponse` — `dosageSchedule: Map<String, DosageSlotResponse>` gdzie `DosageSlotResponse` ma `quantity` (bez `hour`) LUB uprość do `Map<String, Int>`
  - Dodaj `GET /api/slots` endpoint zwracający `TimeSlotConfiguration` użytkownika
- **Weryfikacja:** Testy WebMvc przechodzą

#### 5.6.4e. Seed: Domyślna konfiguracja slotów ✅ DONE
- **Impl:**
  - Dodaj seedowanie `TimeSlotConfiguration` (Morning=8, Evening=20) w `PillStackDataSeeder`
  - Zaktualizuj istniejące seedowanie leków do nowego formatu
- **Weryfikacja:** Aplikacja uruchamia się poprawnie z dev profilem

#### 5.6.4f. Frontend: Usunięcie pól godzin z formularza, użycie GET /api/slots ✅ DONE
- **TDD/Test:** Zaktualizuj `AddMedicationForm.test.tsx`:
  - Formularz ma pola slot name + quantity (bez hour)
  - Zaktualizuj `SlotPage.test.tsx` — używa danych z backendu zamiast hardcoded `SLOT_CONFIG`
- **Impl:**
  - Usuń pola godzin z `AddMedicationForm` — tylko checkboxy/quantity per slot
  - Użyj `GET /api/slots` w `SlotPage` zamiast hardcoded `SLOT_CONFIG`
  - Regeneruj typy API (`npm run generate-types`)
- **Weryfikacja:** Testy frontendowe przechodzą

### 5.7. Dodawanie Zapasu ✅ DONE
*Endpoint i UI do uzupełniania zapasu leku.*

#### 5.7.1. Backend: Endpoint Dodawania Zapasu ✅ DONE
- **TDD/Test:** Rozszerz `MedicationControllerTest`:
  - Test: `POST_medications_id_stock_shouldReturn200` - sukces dodania zapasu
  - Test: `POST_medications_id_stock_shouldReturn404WhenNotFound` - lek nie istnieje
- **Impl:**
  - Endpoint `POST /api/medications/{id}/stock` w `MedicationController`
  - DTO: `AddStockRequest` (amount)
  - Wstrzyknij `AddStockUseCase` (już istnieje)
- **Weryfikacja:** Testy WebMvc przechodzą

#### 5.7.2. Frontend: UI Dodawania Zapasu ✅ DONE
- **TDD/Test:** Rozszerz testy komponentów:
  - Test: `shouldDisplayAddStockButton` - przycisk na liście leków
  - Test: `shouldSubmitStockAmount` - wysyłka formularza
- **Impl:**
  - Przycisk/formularz dodawania zapasu per medication
  - React Query mutation z optymistyczną aktualizacją
- **Weryfikacja:** Testy przechodzą

### 5.8. Unikalne Nazwy Leków ✅ DONE
*Walidacja unikalności nazwy leku w obrębie użytkownika.*

#### 5.8.1. Backend: Walidacja unikalności nazwy ✅ DONE
- **TDD/Test:** Rozszerz testy:
  - Test: `shouldRejectDuplicateMedicationName` - 409 Conflict
- **Impl:**
  - Sprawdzenie w `MedicationManagementService` lub repozytorium
  - Zwrot odpowiedniego błędu HTTP
- **Weryfikacja:** Testy przechodzą

#### 5.8.2. Frontend: Wyświetlanie błędu duplikatu ✅ DONE
- **TDD/Test:** Rozszerz `AddMedicationForm.test.tsx`:
  - Test: `shouldDisplayDuplicateNameError` - komunikat błędu
- **Impl:**
  - Obsługa 409 w mutation
  - Wyświetlenie komunikatu użytkownikowi
- **Weryfikacja:** Testy przechodzą

## Faza 6: Dziennik Audytu (Historia Zdarzeń)

### 6.1. Model Domenowy: AuditLog ✅ DONE
- **TDD/Test:** Utwórz `AuditLogTest`:
  - Test: `shouldCreateLogEntryWithTimestamp` - tworzenie wpisu
  - Test: `shouldCategorizeEventType` - kategorie zdarzeń (TAKE, SKIP, PURCHASE, EDIT)
- **Impl:** Stwórz agregat `AuditLogEntry` w `domain/model`
- **Weryfikacja:** Testy przechodzą

### 6.2. Port i Adapter AuditLog ✅ DONE
- **TDD/Test:** Testy repozytorium i use case analogiczne do Medication
- **Impl:**
  - Port wyjściowy `AuditLogRepository`
  - Porty wejściowe `RecordEventUseCase`, `ListEventsUseCase`
  - Serwis aplikacyjny `AuditLogService`
  - Adapter persystencji `AuditLogPersistenceAdapter` z `AuditLogEntity`, `AuditLogMapper`, `SpringDataAuditLogRepository`
  - Adapter webowy `AuditLogController` z `GET /api/audit-log` i `AuditLogResponse` DTO
  - Integracja z `MedicationManagementService` — rejestrowanie zdarzeń TAKE, SKIP, PURCHASE
  - Rejestracja beana `AuditLogService` w `PillStackConfiguration`
- **Weryfikacja:** Testy jednostkowe i integracyjne przechodzą

### 6.3. Frontend: Widok Historii ✅ DONE
- **TDD/Test:** Utwórz `AuditLogView.test.tsx`:
  - Test: `shouldDisplayEventsInChronologicalOrder` - sortowanie
  - Test: `shouldFormatTimestamps` - formatowanie dat (dayjs)
- **Impl:** Komponent listy zdarzeń
- **Weryfikacja:** Testy przechodzą

## Faza 7: Powiadomienia (MVP)

### 7.1. Service Worker (PWA) ✅ DONE
- **Zadanie:** Konfiguracja Service Workera dla powiadomień Push
- **Weryfikacja:** Manualne testowanie zgody na powiadomienia

### 7.2. Backend: Scheduler Powiadomień ✅ DONE
- **TDD/Test:** Utwórz `NotificationSchedulerTest`:
  - Test: `shouldSendNotificationAtConfiguredTime` - sprawdza logikę harmonogramu
- **Impl:**
  - Use Case `SendDoseReminderUseCase`
  - Spring `@Scheduled` lub zewnętrzny scheduler
- **Weryfikacja:** Testy jednostkowe przechodzą

### 7.3. Backend: Alert Niskiego Stanu ✅ DONE
- **TDD/Test:** Utwórz `LowStockAlertServiceTest` i `MedicationTest` (rozszerzenie):
  - Test: `shouldCalculateDaysRemainingBasedOnStockAndDailyConsumption` - przewidywanie wyczerpania (42 szt. / 3 dziennie = 14 dni)
  - Test: `shouldReturnMaxIntDaysRemainingWhenNoDosageSchedule` - brak harmonogramu = nieskończoność
  - Test: `shouldReturnZeroDaysRemainingWhenStockIsZero` - pusty zapas
  - Test: `shouldSendAlertWhenMedicationHasExactly14DaysRemaining` - wysyłka alertu
  - Test: `shouldNotSendAlertWhenMoreThan14DaysRemaining` - brak alertu powyżej progu
  - Test: `shouldNotSendAlertWhenFewerThan14DaysRemaining` - brak alertu poniżej progu
  - Test: `shouldNotSendAlertForMedicationWithoutDosageSchedule` - brak alertu bez harmonogramu
  - Test: `shouldSendAlertsToAllSubscriptionsOfUser` - alert na wszystkie urządzenia
- **Impl:**
  - Metoda `calculateDaysRemaining()` na `Medication` (stock / dailyConsumption)
  - Port `CheckLowStockUseCase` w `domain/port/in`
  - Serwis `LowStockAlertService` w `application/` — iteruje wszystkie leki, filtruje te z dokładnie 14 dniami, wysyła push
  - `LowStockAlertScheduler` z `@Scheduled(cron)` codziennie o 09:00
  - Rejestracja beana `lowStockAlertService` w `PillStackConfiguration`
- **Weryfikacja:** Testy logiki biznesowej przechodzą (8 nowych testów)

## Faza 8: Autentykacja (Magic Link) ✅ DONE

### 8.1. Backend: Generowanie Magic Link ✅ DONE
- **TDD/Test:** Utwórz `MagicLinkServiceTest`:
  - Test: `shouldGenerateTokenForEmail` - generowanie tokenu
  - Test: `shouldExpireTokenAfter15Minutes` - TTL tokenu
- **Impl:**
  - Use Case `GenerateMagicLinkUseCase`
  - Integracja z mailingiem (może być mock w MVP)
- **Weryfikacja:** Testy przechodzą

### 8.2. Backend: Walidacja Magic Link ✅ DONE
- **TDD/Test:** Rozszerz testy:
  - Test: `shouldAuthenticateValidToken` - sukces autentykacji
  - Test: `shouldRejectExpiredToken` - odrzucenie wygasłego tokenu
- **Impl:**
  - Use Case `ValidateMagicLinkUseCase`
  - Integracja ze Spring Security
- **Weryfikacja:** Testy integracyjne przechodzą

### 8.3. Frontend: Ekran Logowania ✅ DONE
- **TDD/Test:** Utwórz `LoginPage.test.tsx`:
  - Test: `shouldSubmitEmailForMagicLink` - wysyłka formularza
  - Test: `shouldDisplaySuccessMessage` - feedback użytkownika
- **Impl:** Komponent logowania
- **Weryfikacja:** Testy e2e przechodzą

## Wyjaśnienia Wymagań

1. **Dziennik Audytu:** Każda akcja (grupowe przyjęcie, grupowe pominięcie, zakup) automatycznie tworzy wpis w logu.

2. **Grupowe akcje slotowe:** Każdy slot (Rano / Wieczór) ma oddzielną stronę z listą leków i dwoma przyciskami: "Weź" (przyjmij całą grupę) i "Pomiń" (pomiń całą grupę). Nie ma akcji per lek ani przycisku "Wziąłem wszystkie" na jednym ekranie. Leki z niewystarczającym stanem są automatycznie pomijane przy Weź.

3. **Strefa czasowa:** Harmonogram powiadomień (08:00/20:00) działa w strefie `Europe/Warsaw`. Godziny w `TimeSlotConfiguration` są `LocalTime` i obecnie nie są używane przez harmonogram.

4. **Wielokrotne urządzenia:** Użytkownik może być zalogowany na wielu urządzeniach. Powiadomienia Push idą na wszystkie urządzenia. **Kluczowe:** System musi zapewnić idempotencję – dwa kliknięcia "Weź" na ten sam slot powinny zdjąć dawki tylko raz, nie dwa razy.

5. **Minimalny stan magazynowy:** Codzienny alert zakupu wysyłany jest przy zapasie na 60 dni lub mniej; UI osobno wyróżnia zapas na 14 dni lub mniej.

6. **Edycja dawkowania:** Zmiana dawkowania działa jedynie "tylko w przód" – nie przelicza historii ani przeszłych alertów.

## Faza 9: Produkcyjne Wdrożenie (Railway + SendGrid) ✅ DONE

### 9.1. Migracja bazy danych: PostgreSQL + Flyway ✅ DONE
- Dodano zależności: `flyway-core`, `flyway-database-postgresql`, `postgresql`
- Stworzono migrację `V1__create_initial_schema.sql` (6 tabel + indeksy)
- Zmieniono `spring.jpa.hibernate.ddl-auto` na `validate`
- Dodano `deleteExpiredTokens()` do `MagicLinkTokenRepository` i adapter
- Stworzono `TokenCleanupScheduler` (czyszczenie co godzinę)

### 9.2. Integracja SendGrid ✅ DONE
- Dodano zależność `sendgrid-java`
- Stworzono `SendGridEmailAdapter` implementujący `SendEmailPort`
- Stworzono `SendGridConfiguration` z `@ConditionalOnProperty("pillstack.sendgrid.api-key")` (później zastąpione przez `EmailConfiguration`)
- Zaktualizowano `ConsoleEmailAdapter` z `@ConditionalOnMissingBean` (fallback dev; warunek później przeniesiony do `EmailConfiguration`)
- Stworzono port `SendMagicLinkEmailPort` (architektura heksagonalna)
- Stworzono `MagicLinkEmailAdapter` łączący `SendEmailPort` z szablonem HTML

### 9.3. Szablon e-mail HTML (język polski) ✅ DONE
- Stworzono `MagicLinkEmailTemplate` z metodami `html()` i `plainText()`
- Profesjonalny szablon: kolor marki #4f46e5, przycisk CTA "ZALOGUJ SIĘ"
- Link zapasowy w tekście, informacja o 15-minutowym wygaśnięciu
- Cała treść w języku polskim

### 9.4. Konfiguracja produkcyjna ✅ DONE
- Stworzono `application-prod.yaml` (PostgreSQL, SendGrid, VAPID, port)
- Dodano profil `prod` do `WebSecurityConfiguration` (sesja zamiast JWT)
- Zaktualizowano `PillStackConfiguration` z parametrem `appBaseUrl`
- Zaktualizowano `Dockerfile` z `SPRING_PROFILES_ACTIVE=prod`
- Dodano `pillstack.app.base-url` do `application.yaml`

### 9.5. Obsługa błędów e-mail ✅ DONE
- Stworzono `EmailSendingException`
- Dodano `@ExceptionHandler` w `AuthController` (503 Service Unavailable)

### 9.6. Testy ✅ DONE
- `MagicLinkEmailTemplateTest` — weryfikacja treści HTML i plain text
- `MagicLinkEmailAdapterTest` — weryfikacja delegowania do `SendEmailPort`
- Rozszerzono `AuthControllerTest` — test obsługi `EmailSendingException`
- Zaktualizowano `MagicLinkServiceTest` — nowy port `SendMagicLinkEmailPort`

### 9.7. Dokumentacja wdrożenia ✅ DONE
- Stworzono `PRODUCTION_GUIDE.md` — kompletny przewodnik krok po kroku
  - Setup SendGrid (konto, weryfikacja nadawcy, klucz API)
  - Generowanie kluczy VAPID
  - Setup Railway (projekt, PostgreSQL, zmienne środowiskowe, domena)
  - Weryfikacja wdrożenia
  - Rozwiązywanie problemów
