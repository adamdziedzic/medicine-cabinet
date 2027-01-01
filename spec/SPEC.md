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
* **Predykcyjne Alerty:** Codzienne zbiorcze powiadomienie Push o lekach, których zapas wystarczy na 60 dni lub mniej.
* **Proste Zarządzanie Zapasami:** Szybkie dodawanie zakupionych opakowań (predefiniowane wielkości + opcja niestandardowa).
* **Dziennik Audytu:** Chronologiczna lista zdarzeń (przyjęcia, pominięcia, zakupy, edycje stanu).
* **Chmura i PWA:** Dane przechowywane w chmurze (dostęp webowy), instalacja na ekranie głównym (PWA), powiadomienia niezależne od stanu urządzenia.

## 4. Wymagania Funkcjonalne

### 4.1. Autentykacja i Onboarding
* **FR-1:** System loguje jedynego właściciela hasłem (`POST /api/auth/login` z `{"password": "..."}`) porównywanym z hashem BCrypt zmiennej `PILLSTACK_OWNER_PASSWORD`. Nie wymaga żadnej usługi e-mail ani konta zewnętrznego; błędne hasło zwraca `401` z komunikatem „Nieprawidłowe hasło”.
* **FR-1c:** Po zalogowaniu aplikacja musi pozostać zalogowana w PWA przy aktywności, również po zamknięciu aplikacji i restarcie backendu. Podpisany cookie remember-me ma 30 dni ważności od ostatniej uwierzytelnionej aktywności, odnawiane przy każdym takim żądaniu; maksymalny czas jednej sesji od logowania wynosi 180 dni. Użytkownik musi mieć możliwość wylogowania się (`POST /api/auth/logout`) i powrotu na ekran logowania.
* **FR-1d:** Ciasteczka `JSESSIONID`, `remember-me` i podpisany znacznik maksymalnego czasu logowania muszą mieć `HttpOnly`, `SameSite=Lax` oraz `Secure` w środowisku produkcyjnym. W lokalnym dev na HTTP `Secure` może być wyłączone.
* **FR-2:** System obsługuje dokładnie jedno konto właściciela, tworzone przy starcie na podstawie `PILLSTACK_OWNER_EMAIL`. Aplikacja nie udostępnia rejestracji ani obsługi wielu użytkowników.
* **FR-3:** Aplikacja musi być dostępna jako PWA (iOS 16.4+ / Android) z możliwością wysyłania powiadomień Push. Publiczny klucz VAPID jest pobierany przez klienta z `GET /api/push/vapid-key` w formacie JSON (`publicKey`), a do rejestracji subskrypcji używana jest wartość tego pola. PWA musi mieć ikony PNG (192×192, 512×512) oraz `apple-touch-icon` (180×180), aby „Dodaj do ekranu głównego" na iOS dawało poprawną ikonę.

### 4.2. Konfiguracja Slotów i Dawkowania
* **FR-4:** Użytkownik musi mieć możliwość zdefiniowania własnych godzin dla dwóch slotów przypomnień (domyślnie Rano: 09:00, Wieczór: 21:00). Godziny slotów są konfigurowane per użytkownik poprzez `TimeSlotConfiguration` i udostępniane przez endpoint `GET /api/slots`. Domyślna konfiguracja (09:00 / 21:00) jest tworzona automatycznie przy inicjalizacji konta właściciela (`OwnerAccountInitializer`); starsza domyślna konfiguracja 08:00 / 20:00 jest aktualizowana, a inne konfiguracje pozostają bez zmian.
* **FR-5:** Konfiguracja leku musi zawierać mapę dawkowania: przypisanie liczby jednostek (tabletki/kapsułki) do nazw slotów (np. "Morning" → 2, "Evening" → 1). Godziny slotów NIE są definiowane per lek — pochodzą z konfiguracji użytkownika (`TimeSlotConfiguration`).
* **FR-5a:** Formularz dodawania leku musi umożliwiać opcjonalne zdefiniowanie harmonogramu dawkowania (nazwa slotu + ilość, BEZ godziny) dla jednego lub wielu slotów. Jeśli harmonogram nie jest podany, lek jest tworzony bez przypisania do slotów.
* **FR-6:** System musi pozwalać na pozostawienie slotu pustego (dawka = 0) dla leków przyjmowanych tylko raz dziennie.
* **FR-6a:** Nazwy leków muszą być unikalne w obrębie jednego użytkownika. System musi odrzucać próbę utworzenia lub edycji leku o nazwie, która już istnieje dla danego użytkownika (`409 Conflict`).
* **FR-6b:** Puste pole lub wartość `0` w kolumnach „Rano"/„Wieczór" oznacza brak dawki w tym slocie (lek nie jest przypisany do slotu). Wartość `0` jest też dozwolona jako zapas początkowy; formularz nie sugeruje mylącej domyślnej dawki.
* **FR-6c:** Formularz tworzenia i edycji leku ma wszystkie pola widoczne od razu (bez zwijanej sekcji „Więcej"): Nazwa, Zapas, Rano, Wieczór, **Dawka** (opcjonalny tekst na potrzeby recept, np. „500 mg") oraz **Opakowanie (szt.)** (opcjonalna liczba tabletek w opakowaniu, używana do chipu uzupełniania zapasu i informacji o leku). Etykiety slotów w UI to „Rano"/„Wieczór", klucze w API/danych pozostają `Morning`/`Evening`.

### 4.3. Obsługa Dawek i Powiadomień
* **FR-7:** System (serwer) musi generować przypomnienia Push slotów codziennie o 09:00 i 21:00 czasu `Europe/Warsaw` (możliwe nadpisanie harmonogramu konfiguracją serwera). Tytuły i widoczne etykiety slotów są po polsku; klucze `Morning`/`Evening` pozostają w API i danych. Kliknięcie treści powiadomienia slotowego otwiera odpowiadający mu ekran slotu.
* **FR-7a:** Przypomnienia slotowe żądają wysokiej pilności dostarczenia Web Push i trwałego wyświetlenia, a w przeglądarkach obsługujących akcje powiadomień udostępniają „Weź” i „Pomiń”. Akcje wywołują odpowiednie API batcha; błąd lub brak autoryzacji otwiera ekran slotu. Dostępność akcji i ich prezentacja oraz kolejność powiadomień w centrum iOS pozostają pod kontrolą systemu i nie są gwarantowane przez PWA.
* **FR-8:** Każdy slot (Rano / Wieczór) ma oddzielną stronę wyświetlającą listę leków przypisanych do tego slotu, z dwoma akcjami dotyczącymi całego batcha:
    * **Weź:** Odejmuje zadeklarowane dawki wszystkich leków w slocie od ich stanów magazynowych. Leki z niewystarczającym stanem są pomijane.
    * **Pomiń:** Nie zmienia stanów magazynowych, odnotowuje pominięcie w logu.
  Nie ma jednego ekranu ze wszystkimi lekami — użytkownik nawiguje do konkretnego slotu (Rano / Wieczór).
* **FR-9:** System musi umożliwiać ręczną edycję stanu magazynowego leku w dowolnym momencie (korekta błędu).
* **FR-9a:** Widok slotu pokazuje przycisk „Wróć" przyklejony do lewego górnego rogu ekranu, widoczny także podczas przewijania. Dalej pokazuje nazwę slotu i skonfigurowaną godzinę, spójną listę przypisanych leków z separatorami oraz dawkowanie każdego z nich. Nie pokazuje zapasu, liczby dni, daty ani osobnej historii dnia. Przed akcją dostępne są przyciski „Weź" i „Pomiń". Po pierwszym dzisiejszym przyjęciu lub pominięciu oba przyciski zostają zastąpione jednym pełnoszerokim statusem w tym samym miejscu („Wzięto dziś o HH:mm" albo „Pominięto dziś o HH:mm"); wybrany przycisk płynnie rozwija się w status bez przesunięcia treści. Status przyjęcia jest zielony, a pominięcia szary. Nie ma akcji powtórzenia. Status bierze się z najnowszego zdarzenia audytu dla slotu z bieżącego dnia. Po rozpoczęciu następnego dnia znów są dostępne oba przyciski.
* **FR-9b:** Użytkownik musi móc edytować istniejący lek inline na liście leków (`PUT /api/medications/{id}`) — nazwę, zapas, dawkowanie w slotach, dawkę i wielkość opakowania. Edycja cudzego leku lub nieistniejącego ID zwraca `404`.
* **FR-9c:** Historia audytu rejestruje dodanie leku (`CREATE`), edycję leku (`EDIT`), każde zwiększenie zapasu (`PURCHASE`), przyjęcie i pominięcie dawek oraz wysłanie alertu. Interfejs prezentuje zdarzenia po polsku; `PURCHASE` jest opisane jako „Zwiększenie zapasu".

### 4.4. Zarządzanie Zapasami i Alerty
* **FR-10:** System przy dodawaniu zakupu musi oferować szybki wybór (np. 30, 60, 90 szt.) oraz pole do wpisania niestandardowej liczby.
* **FR-10a:** System musi udostępniać endpoint `POST /api/medications/{id}/stock` i UI do dodawania zapasu leku — użytkownik podaje liczbę jednostek do dodania.
* **FR-10b:** Uzupełnianie zapasów odbywa się jednym przyciskiem „Uzupełnij zapasy" w nagłówku listy leków (nie per wiersz). W trybie uzupełniania przy każdym leku dostępne są: chip `+1 opak. (+N)` (gdy znane jest `Opakowanie (szt.)`) oraz opcja „Inna liczba". Zmiany dla wielu leków są zbierane bez natychmiastowego zapisu; podsumowanie wypisuje każdy lek razem z dodaną ilością (bez sumy wszystkich tabletek). Jedno kliknięcie „Zapisz zmiany" zapisuje wszystkie wybrane zmiany; „Odrzuć"/„Zakończ uzupełnianie" porzuca niezapisane zmiany.
* **FR-10c:** Odpowiedź leku zawiera `daysRemaining`: liczbę pełnych dni, przez które wystarczy aktualny zapas, obliczaną jako `zapas / suma dawek dziennych` (dzielenie całkowite). Gdy lek nie ma dawkowania, wartość jest pusta. Dashboard i strona slotu pokazują zapas oraz liczbę dni; zapas na 14 dni lub mniej jest wizualnie wyróżniony.
* **FR-11:** System musi codziennie przeliczać przewidywaną datę wyczerpania zapasu dla każdego leku (Aktualny stan / Suma dawek dziennych).
* **FR-12:** System codziennie o 12:00 czasu `Europe/Warsaw` musi sprawdzić leki z ustawionym dawkowaniem i wysłać jedno zbiorcze powiadomienie Push na każde konto, jeśli co najmniej jeden lek wystarczy na 60 dni lub mniej. Powiadomienie wymienia leki od najpilniejszego i liczbę dni zapasu; przy długiej liście pokazuje trzy pierwsze i liczbę pozostałych. Leki bez dawkowania są pomijane, a gdy nie ma pasujących leków, powiadomienie nie jest wysyłane. Alert powtarza się codziennie, dopóki warunek jest spełniony. Kliknięcie prowadzi do dashboardu. Harmonogram przypomnień slotowych działa w strefie czasowej `Europe/Warsaw`.

### 4.5. Historia i Logi (Audit Log)
* **FR-13:** System musi rejestrować każde zdarzenie (zażycie, pominięcie, zakup, edycja stanu) w formie tekstowej listy.
* **FR-14:** Każdy wpis w logu musi zawierać datę, godzinę, nazwę slotu oraz parametry zmiany (np. "Batch Rano: przyjęto, Aspirin -1, Vitamin D -1", "Lek X: +30 szt.").
* **FR-14a:** Przycisk „Wróć” na ekranach slotu i historii jest przypięty do lewego górnego rogu ekranu, pozostaje widoczny podczas przewijania, a treść ma odstęp zapobiegający zasłonięciu przez przycisk.

## 5. Wymagania Niefunkcjonalne
Aplikacja dziedziczy wymagania z dokumentu [`SHARED-NFR.md`](./SHARED-NFR.md).
* **NFR-S1 (Prywatność):** Dane o przyjmowanych lekach muszą być szyfrowane w spoczynku (szyfrowanie danych w stanie spoczynku).
* **NFR-S2 (Niezawodność):** Harmonogram powiadomień musi być zarządzany po stronie serwera (np. funkcje chmurowe), aby zapewnić wysyłkę niezależnie od działania aplikacji na telefonie.
* **NFR-S3 (UX):** Interfejs musi być zoptymalizowany pod kątem obsługi kciukiem na urządzeniach mobilnych (duże przyciski akcji).
* **NFR-S4 (Deployment):** Aplikacja musi być wdrażana jako pojedyncza usługa na Railway (backend + frontend + PostgreSQL), bez zewnętrznej usługi e-mail. Koszt docelowy: $0/miesiąc (Railway free tier).
* **NFR-S5 (Baza danych):** Produkcja musi używać PostgreSQL z migracjami Flyway. Środowisko dev może używać H2 z walidacją schematu. URL bazy dostarczony przez Railway (`postgresql://…`) musi być automatycznie normalizowany do postaci JDBC; opcjonalna zmienna `DATABASE_JDBC_URL` musi pozwalać nadpisać wynikowy URL.
* **NFR-S6 (Czyszczenie):** Usunięto harmonogram czyszczenia tokenów magic link wraz z rezygnacją z logowania e-mailem.
* **NFR-S7 (Routing):** W deployu jako pojedynczej usługi backend musi obsługiwać bezpośrednie wejścia na trasy SPA (`/`, `/login`, `/slot/{slotName}`, `/audit-log`) przez `index.html`. Niezalogowany dostęp do tych tras jest dozwolony (przekierowanie do logowania odbywa się w kliencie), natomiast `/api/**` pozostaje chronione.
* **NFR-S8 (Izolacja danych):** Każdy endpoint operujący na zasobie identyfikowanym przez ID musi weryfikować, że zasób należy do zalogowanego użytkownika, przed jakąkolwiek modyfikacją i zapisem zdarzenia audytowego. Próba dostępu do cudzego zasobu musi zwracać `404`, aby nie ujawniać jego istnienia.
* **NFR-S9 (Zależności):** Produkcyjne zależności frontendu muszą być wolne od znanych podatności (`npm audit --omit=dev` = 0). Pozostałe podatności wyłącznie w narzędziach dev są dopuszczalne, jeśli ich naprawa wymaga obniżenia wersji lub zmiany łamiącej.
* **NFR-S10 (UX i spolszczenie):** Cały interfejs i tytuły powiadomień są w języku polskim (bez mieszanki PL/EN); nazwy slotów w opisach historii są tłumaczone na „Rano”/„Wieczór”, natomiast klucze API pozostają bez zmian. Najważniejsza jest lista leków; formularz dodawania jest ukryty na końcu pod „+ Dodaj lek", a rzadkie akcje („Włącz powiadomienia", „Historia", „Wyloguj") są mało eksponowane w dyskretnym pasku na dole. Po dodaniu leku formularz zamyka się z animacją, a karta leku pojawia się na liście z animacją. Lista leków w widoku slotu jest spójną listą z separatorami, bez osobnych kart/„mydełek”. Po akcji status zastępuje przyciski w ich miejscu, z animacją rozwinięcia i kolorem zależnym od akcji. Na małych ekranach pola formularzy mają tekst o rozmiarze co najmniej 16 px (bez automatycznego przybliżenia przy fokusie), poziome przewijanie jest wyłączone, a overscroll przy górnej i dolnej krawędzi strony jest zablokowany przy zachowaniu zwykłego przewijania pionowego. Aplikacja ma favicon i spójne ikony PWA.
* **NFR-S11 (Diagnostyka push):** Po każdym harmonogramowym przypomnieniu slotowym logi produkcyjne muszą zawierać łączne liczby użytkowników, subskrypcji, udanych i nieudanych prób oraz użytkowników bez subskrypcji. Błędy są grupowane po typie wyjątku; logi nie mogą ujawniać endpointów push ani identyfikatorów użytkowników.

## 6. Makiety (Propozycja)

### 6.1. Dashboard (Ekran Główny)
* Nawigacja do slotów: Rano / Wieczór.
* Lista leków jako główna sekcja: nazwa, dawka, opakowanie, pozostały zapas; przycisk „Edytuj" przy każdym leku oraz jeden przycisk „Uzupełnij zapasy" w nagłówku listy.
* W trybie uzupełniania: `+1 opak. (+N)` / „Inna ilość" przy każdym leku i jedno „Zapisz zmiany" z podsumowaniem listy leków z dodanymi ilościami.
* Formularz dodawania nowego leku (wszystkie pola widoczne od razu) ukryty na końcu pod „+ Dodaj lek".
* Dyskretny pasek na dole: „Historia", „Włącz powiadomienia", „Wyloguj".

### 6.2. Ekran Slotu (Rano / Wieczór)
* Przycisk „Wróć" przypięty w lewym górnym rogu ekranu, zawsze widoczny podczas przewijania.
* Nagłówek z nazwą slotu i skonfigurowaną godziną.
* Prosta lista leków przypisanych do slotu, zawierająca nazwę i dawkowanie.
* Przed akcją dwa przyciski na dole: [Weź] i [Pomiń] — dotyczą całego batcha slotu. Po wykonaniu którejś akcji oba przyciski zastępuje jeden pełnoszeroki pasek statusu z godziną.
* Po kliknięciu [Weź] — stany magazynowe wszystkich leków w slocie są zmniejszane (leki z niewystarczającym stanem pomijane).
* Po kliknięciu [Pomiń] — nic się nie zmienia w stanach magazynowych, pominięcie jest logowane.

### 6.3. Widok Historii (Audit Log)
* Przycisk „Wróć” przypięty w lewym górnym rogu ekranu, zawsze widoczny podczas przewijania.
* Prosta, przewijalna lista:
    * *Dzisiaj, 08:05 - Przyjęto batch Rano (Aspirin -1, Ibuprofen -2, Vitamin D -1)*
    * *Wczoraj, 21:10 - Pominięto batch Wieczór*
    * *01.02, 12:00 - Dodano zakup: Lek ABC (+60 szt.)*
