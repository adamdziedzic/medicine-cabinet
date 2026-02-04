# Specyfikacja Aplikacji: PillStack (System Kontroli Zapasu Leków)

## 1. Overview
PillStack to progresywna aplikacja internetowa (PWA) służąca do precyzyjnego zarządzania domowym zapasem leków. Aplikacja rozwiązuje problem nagłego braku leków poprzez automatyczne wyliczanie pozostałego zapasu na podstawie zdefiniowanego dawkowania i wysyłanie przypomnień o zakupie z dwutygodniowym wyprzedzeniem. System stawia na maksymalną szybkość obsługi dzięki grupowaniu leków w dwa konfigurowalne sloty czasowe (batching).

## 2. Target Users
* **Użytkownik indywidualny:** Osoba przyjmująca stałe zestawy leków (ok. 10-15 pozycji), potrzebująca prostego narzędzia do monitorowania zapasów i szybkich potwierdzeń przyjęcia dawki bez zbędnej konfiguracji.

## 3. Key Features
* **Batch Reminders:** Powiadomienia dwa razy dziennie grupujące wszystkie leki przypisane do danego slotu czasowego.
* **One-Tap Action:** Możliwość zatwierdzenia ("Wziąłem wszystkie") lub pominięcia całej grupy leków jednym kliknięciem.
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
* **FR-4:** Użytkownik musi mieć możliwość zdefiniowania własnych godzin dla dwóch slotów przypomnień (np. Rano: 07:30, Wieczór: 21:00).
* **FR-5:** Konfiguracja leku musi zawierać mapę dawkowania: przypisanie liczby jednostek (tabletki/kapsułki) do zdefiniowanych slotów czasowych.
* **FR-6:** System musi pozwalać na pozostawienie slotu pustego (dawka = 0) dla leków przyjmowanych tylko raz dziennie.

### 4.3. Obsługa Dawek i Powiadomień
* **FR-7:** System (serwer) musi generować powiadomienia Push dokładnie o godzinach zdefiniowanych w FR-4.
* **FR-8:** Ekran potwierdzenia (wywoływany z powiadomienia) musi wyświetlać listę leków w danym slocie i oferować dwie główne akcje:
    * **Wziąłem wszystkie:** Odejmuje zadeklarowane dawki wszystkich leków w grupie od ich stanów magazynowych.
    * **Pomiń dawkę:** Nie zmienia stanów magazynowych, odnotowuje pominięcie w logu.
* **FR-9:** System musi umożliwiać ręczną edycję stanu magazynowego leku w dowolnym momencie (korekta błędu).

### 4.4. Zarządzanie Zapasami i Alerty
* **FR-10:** System przy dodawaniu zakupu musi oferować szybki wybór (np. 30, 60, 90 szt.) oraz pole do wpisania niestandardowej liczby.
* **FR-11:** System musi codziennie przeliczać przewidywaną datę wyczerpania zapasu dla każdego leku (Aktualny stan / Suma dawek dziennych).
* **FR-12:** System musi wysłać powiadomienie ostrzegawcze dokładnie na 14 dni przed przewidywaną datą wyczerpania zapasu leku.

### 4.5. Historia i Logi (Audit Log)
* **FR-13:** System musi rejestrować każde zdarzenie (zażycie, pominięcie, zakup, edycja stanu) w formie tekstowej listy.
* **FR-14:** Każdy wpis w logu musi zawierać datę, godzinę, nazwę leku/grupy oraz parametr zmiany (np. "Lek X: +30 szt.", "Grupa Rano: przyjęto").

## 5. Non-Functional Requirements
Aplikacja dziedziczy wymagania z dokumentu [`SHARED-NFR.md`](./SHARED-NFR.md).
* **NFR-S1 (Prywatność):** Dane o przyjmowanych lekach muszą być szyfrowane w spoczynku (Encryption at Rest).
* **NFR-S2 (Niezawodność):** Harmonogram powiadomień musi być zarządzany po stronie serwera (np. Cloud Functions), aby zapewnić wysyłkę niezależnie od działania aplikacji na telefonie.
* **NFR-S3 (UX):** Interfejs musi być zoptymalizowany pod kątem obsługi kciukiem na urządzeniach mobilnych (duże przyciski akcji).

## 6. Mockups (Propozycja)

### 6.1. Dashboard (Ekran Główny)
* Stan najbliższej dawki (np. "Wieczór 20:00").
* Przycisk [Wziąłem wszystkie].
* Lista leków z informacją o pozostałym zapasie (dni/sztuki).

### 6.2. Widok Historii (Audit Log)
* Prosta, przewijalna lista:
    * *Dzisiaj, 08:05 - Przyjęto grupę Rano*
    * *Wczoraj, 21:10 - Pominięto grupę Wieczór*
    * *01.02, 12:00 - Dodano zakup: Lek ABC (+60 szt.)*
