# Specyfikacja Aplikacji: PillStack (System Kontroli Zapasu Leków)

## 1. Przegląd
PillStack to progresywna aplikacja internetowa (PWA) służąca do precyzyjnego zarządzania domowym zapasem leków. Aplikacja rozwiązuje problem nagłego braku leków poprzez automatyczne wyliczanie pozostałego zapasu na podstawie zdefiniowanego dawkowania i wysyłanie przypomnień o zakupie z dwutygodniowym wyprzedzeniem. System stawia na maksymalną szybkość obsługi dzięki grupowaniu leków w dwa konfigurowalne sloty czasowe (batching).

> Moduł szablonowy `issues` nie jest częścią produktu i został usunięty z kodu oraz testów; nie jest objęty poniższymi wymaganiami.

## 2. Docelowi Użytkownicy
* **Użytkownik indywidualny:** Osoba przyjmująca stałe zestawy leków (ok. 10-15 pozycji), potrzebująca prostego narzędzia do monitorowania zapasów i szybkich potwierdzeń przyjęcia dawki bez zbędnej konfiguracji.

## 3. Kluczowe Funkcjonalności
* **Przypomnienia Slotowe:** Powiadomienia dwa razy dziennie (Rano / Wieczór) grupujące leki przypisane do danego slotu czasowego.
* **Grupowe Akcje Slotowe:** Każdy slot (Rano / Wieczór) ma oddzielną stronę z listą leków i dwoma przyciskami: "Weź" — przyjmuje cały batch slotu, oraz "Pomiń" — pomija cały batch. Nie ma jednego ekranu ze wszystkimi lekami ani akcji per lek.
* **Dynamiczne Śledzenie Zapasów:** Automatyczne odejmowanie leków ze stanu po potwierdzeniu przyjęcia dawki.
* **Predykcyjne Alerty:** Powiadomienie Push o kończącym się zapasie, wysyłane na 14 dni przed przewidywanym wyczerpaniem leku.
* **Proste Zarządzanie Zapasami:** Szybkie dodawanie zakupionych opakowań (predefiniowane wielkości + opcja niestandardowa).
* **Dziennik Audytu:** Chronologiczna lista zdarzeń (przyjęcia, pominięcia, zakupy, edycje stanu).
* **Chmura i PWA:** Dane przechowywane w chmurze (dostęp webowy), instalacja na ekranie głównym (PWA), powiadomienia niezależne od stanu urządzenia.

## 4. Wymagania Funkcjonalne

### 4.1. Autentykacja i Onboarding
* **FR-1:** System musi wspierać logowanie typu Passwordless (np. Magic Link na e-mail), aby wyeliminować konieczność zapamiętywania haseł.
* **FR-1a:** System musi wysyłać profesjonalne e-maile HTML w języku polskim z linkiem logowania (CTA "ZALOGUJ SIĘ"), kolorem marki (#4f46e5), informacją o 15-minutowym wygaśnięciu i linkiem zapasowym w tekście.
* **FR-1b:** System musi wspierać SendGrid jako providera e-mail w produkcji, z automatycznym fallbackiem na logowanie w konsoli w środowisku dev. Niezależnie od ustawień klucza SendGrid w kontekście aplikacji musi istnieć dokładnie jeden bean `SendEmailPort`.
* **FR-1c:** Po pierwszym logowaniu magic linkiem aplikacja musi pozostać zalogowana w PWA przez 30 dni – również po zamknięciu aplikacji i restarcie backendu. Realizuje to podpisany cookie remember-me wydawany przy weryfikacji tokenu. Użytkownik musi mieć możliwość wylogowania się (`POST /api/auth/logout`) i powrotu na ekran logowania.
* **FR-1d:** Ciasteczka `JSESSIONID` i `remember-me` muszą mieć `HttpOnly`, `SameSite=Lax` oraz `Secure` w środowisku produkcyjnym. W lokalnym dev na HTTP `Secure` może być wyłączone.
* **FR-2:** System obsługuje dokładnie jedno konto właściciela, tworzone przy starcie na podstawie `PILLSTACK_OWNER_EMAIL`. Logowanie magic linkiem nie może zakładać nowych kont: dla nieznanego adresu nie jest wysyłana wiadomość, a odpowiedź HTTP pozostaje taka sama. Aplikacja nie udostępnia rejestracji ani obsługi wielu użytkowników.
* **FR-3:** Aplikacja musi być dostępna jako PWA (iOS 16.4+ / Android) z możliwością wysyłania powiadomień Push. Publiczny klucz VAPID jest pobierany przez klienta z `GET /api/push/vapid-key` w formacie JSON (`publicKey`), a do rejestracji subskrypcji używana jest wartość tego pola. PWA musi mieć ikony PNG (192×192, 512×512) oraz `apple-touch-icon` (180×180), aby „Dodaj do ekranu głównego" na iOS dawało poprawną ikonę.

### 4.2. Konfiguracja Slotów i Dawkowania
* **FR-4:** Użytkownik musi mieć możliwość zdefiniowania własnych godzin dla dwóch slotów przypomnień (np. Rano: 08:00, Wieczór: 20:00). Godziny slotów są konfigurowane JEDNORAZOWO per użytkownik poprzez `TimeSlotConfiguration` (predefiniowane sloty) i udostępniane przez endpoint `GET /api/slots`. Domyślna konfiguracja (08:00 / 20:00) jest tworzona automatycznie w momencie rejestracji nowego użytkownika przez magic link.
* **FR-5:** Konfiguracja leku musi zawierać mapę dawkowania: przypisanie liczby jednostek (tabletki/kapsułki) do nazw slotów (np. "Morning" → 2, "Evening" → 1). Godziny slotów NIE są definiowane per lek — pochodzą z konfiguracji użytkownika (`TimeSlotConfiguration`).
* **FR-5a:** Formularz dodawania leku musi umożliwiać opcjonalne zdefiniowanie harmonogramu dawkowania (nazwa slotu + ilość, BEZ godziny) dla jednego lub wielu slotów. Jeśli harmonogram nie jest podany, lek jest tworzony bez przypisania do slotów.
* **FR-6:** System musi pozwalać na pozostawienie slotu pustego (dawka = 0) dla leków przyjmowanych tylko raz dziennie.
* **FR-6a:** Nazwy leków muszą być unikalne w obrębie jednego użytkownika. System musi odrzucać próbę utworzenia leku o nazwie, która już istnieje dla danego użytkownika.

### 4.3. Obsługa Dawek i Powiadomień
* **FR-7:** System (serwer) musi generować powiadomienia Push dokładnie o godzinach zdefiniowanych w FR-4.
* **FR-8:** Każdy slot (Rano / Wieczór) ma oddzielną stronę wyświetlającą listę leków przypisanych do tego slotu, z dwoma akcjami dotyczącymi całego batcha:
    * **Weź:** Odejmuje zadeklarowane dawki wszystkich leków w slocie od ich stanów magazynowych. Leki z niewystarczającym stanem są pomijane.
    * **Pomiń:** Nie zmienia stanów magazynowych, odnotowuje pominięcie w logu.
  Nie ma jednego ekranu ze wszystkimi lekami — użytkownik nawiguje do konkretnego slotu (Rano / Wieczór).
* **FR-9:** System musi umożliwiać ręczną edycję stanu magazynowego leku w dowolnym momencie (korekta błędu).

### 4.4. Zarządzanie Zapasami i Alerty
* **FR-10:** System przy dodawaniu zakupu musi oferować szybki wybór (np. 30, 60, 90 szt.) oraz pole do wpisania niestandardowej liczby.
* **FR-10a:** System musi udostępniać endpoint i UI do dodawania zapasu leku (Dodaj Zapas) — użytkownik wybiera lek i podaje liczbę jednostek do dodania.
* **FR-11:** System musi codziennie przeliczać przewidywaną datę wyczerpania zapasu dla każdego leku (Aktualny stan / Suma dawek dziennych).
* **FR-12:** System musi wysłać powiadomienie ostrzegawcze dokładnie na 14 dni przed przewidywaną datą wyczerpania zapasu leku. Harmonogram przypomnień slotowych działa w strefie czasowej `Europe/Warsaw`.

### 4.5. Historia i Logi (Audit Log)
* **FR-13:** System musi rejestrować każde zdarzenie (zażycie, pominięcie, zakup, edycja stanu) w formie tekstowej listy.
* **FR-14:** Każdy wpis w logu musi zawierać datę, godzinę, nazwę slotu oraz parametry zmiany (np. "Batch Rano: przyjęto, Aspirin -1, Vitamin D -1", "Lek X: +30 szt.").

## 5. Wymagania Niefunkcjonalne
Aplikacja dziedziczy wymagania z dokumentu [`SHARED-NFR.md`](./SHARED-NFR.md).
* **NFR-S1 (Prywatność):** Dane o przyjmowanych lekach muszą być szyfrowane w spoczynku (szyfrowanie danych w stanie spoczynku).
* **NFR-S2 (Niezawodność):** Harmonogram powiadomień musi być zarządzany po stronie serwera (np. funkcje chmurowe), aby zapewnić wysyłkę niezależnie od działania aplikacji na telefonie.
* **NFR-S3 (UX):** Interfejs musi być zoptymalizowany pod kątem obsługi kciukiem na urządzeniach mobilnych (duże przyciski akcji).
* **NFR-S4 (Deployment):** Aplikacja musi być wdrażana jako pojedyncza usługa na Railway (backend + frontend + PostgreSQL). Koszt docelowy: $0/miesiąc (Railway free tier + SendGrid free tier).
* **NFR-S5 (Baza danych):** Produkcja musi używać PostgreSQL z migracjami Flyway. Środowisko dev może używać H2 z walidacją schematu. URL bazy dostarczony przez Railway (`postgresql://…`) musi być automatycznie normalizowany do postaci JDBC; opcjonalna zmienna `DATABASE_JDBC_URL` musi pozwalać nadpisać wynikowy URL.
* **NFR-S6 (Czyszczenie):** Wygasłe tokeny magic link muszą być automatycznie usuwane (harmonogram co godzinę).
* **NFR-S7 (Routing):** W deployu jako pojedynczej usługi backend musi obsługiwać bezpośrednie wejścia na trasy SPA (`/`, `/login`, `/auth/verify`, `/slot/{slotName}`, `/audit-log`) przez `index.html`. Niezalogowany dostęp do tych tras jest dozwolony (przekierowanie do logowania odbywa się w kliencie), natomiast `/api/**` pozostaje chronione.
* **NFR-S8 (Izolacja danych):** Każdy endpoint operujący na zasobie identyfikowanym przez ID musi weryfikować, że zasób należy do zalogowanego użytkownika, przed jakąkolwiek modyfikacją i zapisem zdarzenia audytowego. Próba dostępu do cudzego zasobu musi zwracać `404`, aby nie ujawniać jego istnienia.
* **NFR-S9 (Zależności):** Produkcyjne zależności frontendu muszą być wolne od znanych podatności (`npm audit --omit=dev` = 0). Pozostałe podatności wyłącznie w narzędziach dev są dopuszczalne, jeśli ich naprawa wymaga obniżenia wersji lub zmiany łamiącej.

## 6. Makiety (Propozycja)

### 6.1. Dashboard (Ekran Główny)
* Nawigacja do slotów: Rano / Wieczór.
* Lista leków z informacją o pozostałym zapasie (dni/sztuki).
* Szybki dostęp do dodawania nowego leku.

### 6.2. Ekran Slotu (Rano / Wieczór)
* Lista leków przypisanych do danego slotu z informacją o dawce i stanie magazynowym.
* Dwa przyciski akcji na dole ekranu: [Weź] i [Pomiń] — dotyczą całego batcha slotu.
* Po kliknięciu [Weź] — stany magazynowe wszystkich leków w slocie są zmniejszane (leki z niewystarczającym stanem pomijane).
* Po kliknięciu [Pomiń] — nic się nie zmienia w stanach magazynowych, pominięcie jest logowane.

### 6.3. Widok Historii (Audit Log)
* Prosta, przewijalna lista:
    * *Dzisiaj, 08:05 - Przyjęto batch Rano (Aspirin -1, Ibuprofen -2, Vitamin D -1)*
    * *Wczoraj, 21:10 - Pominięto batch Wieczór*
    * *01.02, 12:00 - Dodano zakup: Lek ABC (+60 szt.)*
