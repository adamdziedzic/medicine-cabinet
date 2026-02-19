# Specyfikacja Aplikacji: PillStack (System Kontroli Zapasu Leków)

## 1. Overview
PillStack to progresywna aplikacja internetowa (PWA) służąca do precyzyjnego zarządzania domowym zapasem leków. Aplikacja rozwiązuje problem nagłego braku leków poprzez automatyczne wyliczanie pozostałego zapasu na podstawie zdefiniowanego dawkowania i wysyłanie przypomnień o zakupie z dwutygodniowym wyprzedzeniem. System stawia na maksymalną szybkość obsługi dzięki grupowaniu leków w dwa konfigurowalne sloty czasowe (batching).

## 2. Target Users
* **Użytkownik indywidualny:** Osoba przyjmująca stałe zestawy leków (ok. 10-15 pozycji), potrzebująca prostego narzędzia do monitorowania zapasów i szybkich potwierdzeń przyjęcia dawki bez zbędnej konfiguracji.

## 3. Key Features
* **Slot-Based Reminders:** Powiadomienia dwa razy dziennie (Rano / Wieczór) grupujące leki przypisane do danego slotu czasowego.
* **Slot-Level Batch Actions:** Każdy slot (Rano / Wieczór) ma oddzielną stronę z listą leków i dwoma przyciskami: "Weź" (Take) — przyjmuje cały batch slotu, oraz "Pomiń" (Skip) — pomija cały batch. Nie ma jednego ekranu ze wszystkimi lekami ani akcji per-medication.
* **Dynamic Stock Tracking:** Automatyczne odejmowanie leków ze stanu po potwierdzeniu przyjęcia dawki.
* **Predictive Alerts:** Powiadomienie Push o kończącym się zapasie, wysyłane na 14 dni przed przewidywanym wyczerpaniem leku.
* **Simple Inventory Management:** Szybkie dodawanie zakupionych opakowań (predefiniowane wielkości + opcja niestandardowa).
* **Audit Log:** Chronologiczna lista zdarzeń (przyjęcia, pominięcia, zakupy, edycje stanu).
* **Cloud-Native & PWA:** Dane przechowywane w chmurze (dostęp webowy), instalacja na ekranie głównym (PWA), powiadomienia niezależne od stanu urządzenia.

## 4. Functional Requirements

### 4.1. Autentykacja i Onboarding
* **FR-1:** System musi wspierać logowanie typu Passwordless (np. Magic Link na e-mail), aby wyeliminować konieczność zapamiętywania haseł.
* **FR-2:** Każdy użytkownik posiada własną, odizolowaną instancję danych. System musi umożliwiać łatwe przesłanie linku do aplikacji innej osobie w celu założenia przez nią własnego konta.
* **FR-3:** Aplikacja musi być dostępna jako PWA (iOS 16.4+ / Android) z możliwością wysyłania powiadomień Push.

### 4.2. Konfiguracja Slotów i Dawkowania
* **FR-4:** Użytkownik musi mieć możliwość zdefiniowania własnych godzin dla dwóch slotów przypomnień (np. Rano: 08:00, Wieczór: 20:00). Godziny slotów są konfigurowane JEDNORAZOWO per użytkownik poprzez `TimeSlotConfiguration` (predeclared slots) i udostępniane przez endpoint `GET /api/slots`.
* **FR-5:** Konfiguracja leku musi zawierać mapę dawkowania: przypisanie liczby jednostek (tabletki/kapsułki) do nazw slotów (np. "Morning" → 2, "Evening" → 1). Godziny slotów NIE są definiowane per lek — pochodzą z konfiguracji użytkownika (`TimeSlotConfiguration`).
* **FR-5a:** Formularz dodawania leku musi umożliwiać opcjonalne zdefiniowanie harmonogramu dawkowania (slot name + quantity, BEZ godziny) dla jednego lub wielu slotów. Jeśli harmonogram nie jest podany, lek jest tworzony bez przypisania do slotów.
* **FR-6:** System musi pozwalać na pozostawienie slotu pustego (dawka = 0) dla leków przyjmowanych tylko raz dziennie.
* **FR-6a:** Nazwy leków muszą być unikalne w obrębie jednego użytkownika. System musi odrzucać próbę utworzenia leku o nazwie, która już istnieje dla danego użytkownika.

### 4.3. Obsługa Dawek i Powiadomień
* **FR-7:** System (serwer) musi generować powiadomienia Push dokładnie o godzinach zdefiniowanych w FR-4.
* **FR-8:** Każdy slot (Rano / Wieczór) ma oddzielną stronę wyświetlającą listę leków przypisanych do tego slotu, z dwoma akcjami dotyczącymi całego batcha:
    * **Weź (Take):** Odejmuje zadeklarowane dawki wszystkich leków w slocie od ich stanów magazynowych. Leki z niewystarczającym stanem są pomijane.
    * **Pomiń (Skip):** Nie zmienia stanów magazynowych, odnotowuje pominięcie w logu.
  Nie ma jednego ekranu ze wszystkimi lekami — użytkownik nawiguje do konkretnego slotu (Rano / Wieczór).
* **FR-9:** System musi umożliwiać ręczną edycję stanu magazynowego leku w dowolnym momencie (korekta błędu).

### 4.4. Zarządzanie Zapasami i Alerty
* **FR-10:** System przy dodawaniu zakupu musi oferować szybki wybór (np. 30, 60, 90 szt.) oraz pole do wpisania niestandardowej liczby.
* **FR-10a:** System musi udostępniać endpoint i UI do dodawania zapasu leku (Add Stock) — użytkownik wybiera lek i podaje liczbę jednostek do dodania.
* **FR-11:** System musi codziennie przeliczać przewidywaną datę wyczerpania zapasu dla każdego leku (Aktualny stan / Suma dawek dziennych).
* **FR-12:** System musi wysłać powiadomienie ostrzegawcze dokładnie na 14 dni przed przewidywaną datą wyczerpania zapasu leku.

### 4.5. Historia i Logi (Audit Log)
* **FR-13:** System musi rejestrować każde zdarzenie (zażycie, pominięcie, zakup, edycja stanu) w formie tekstowej listy.
* **FR-14:** Każdy wpis w logu musi zawierać datę, godzinę, nazwę slotu oraz parametry zmiany (np. "Batch Rano: przyjęto, Aspirin -1, Vitamin D -1", "Lek X: +30 szt.").

## 5. Non-Functional Requirements
Aplikacja dziedziczy wymagania z dokumentu [`SHARED-NFR.md`](./SHARED-NFR.md).
* **NFR-S1 (Prywatność):** Dane o przyjmowanych lekach muszą być szyfrowane w spoczynku (Encryption at Rest).
* **NFR-S2 (Niezawodność):** Harmonogram powiadomień musi być zarządzany po stronie serwera (np. Cloud Functions), aby zapewnić wysyłkę niezależnie od działania aplikacji na telefonie.
* **NFR-S3 (UX):** Interfejs musi być zoptymalizowany pod kątem obsługi kciukiem na urządzeniach mobilnych (duże przyciski akcji).

## 6. Mockups (Propozycja)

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
