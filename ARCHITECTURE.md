# Architektura aplikacji – Klub Wysokogórski (BDBT, etap II)

## 1. Cel i zakres

**Cel.** Aplikacja webowa współpracująca z bazą Oracle zaprojektowaną w etapie I
(17 tabel, 3NF). Ocena obejmuje: intuicyjność i obsługę błędów (7 pkt),
perspektywy użytkowników (7 pkt), operacje CRUD (7 pkt) oraz dokumentację PDF
(4 pkt). Zaliczenie ustne do 14.01.2027.

**W zakresie:**
- cienki klient (przeglądarka), logika po stronie serwera, Java
- dwie perspektywy z czterech zdefiniowanych w etapie I:
    - **wąska** – zalogowany użytkownik (U), działa na własnych danych
      i modyfikuje je (nie tylko podgląd)
    - **szeroka** – administrator (A), pełny CRUD na wybranych tabelach
- strona gościa (G): strona główna, logowanie, rejestracja
- tylko wybrane, ze sobą powiązane tabele, a nie całe 17
  (lista w sekcji 6)
- logowanie, blokada dostępu do panelu admina dla zwykłego użytkownika
  z czytelnym komunikatem
- własne strony błędów (403, 404, 500, naruszenie klucza obcego)

**Poza zakresem:**
- rola Organizator / Przewodnik (O) – w macierzy RBAC z etapu I,
  w aplikacji pomijamy
- DDL i DCL z macierzy RBAC (zarządzanie strukturą bazy) – to zadanie
  administratora bazy, a nie funkcja aplikacji

## 2. Stack technologiczny

| Warstwa | Technologia | Po co |
|---|---|---|
| Język / build | Java 21, Maven | zgodnie z wymaganiami (Java), jeden `pom.xml` |
| Framework | Spring Boot 4.2 (Spring MVC, wbudowany Tomcat) | kontrolery, routing, serwer w jednym JAR-ze |
| Widoki | Thymeleaf | HTML renderowany po stronie serwera |
| Frontend | Bootstrap 5.3 (WebJars) + własny `theme.css` | responsywny, spójny wygląd bez własnego JS-a |
| Bezpieczeństwo | Spring Security | logowanie, role, CSRF, ochrona ścieżek |
| Dostęp do danych | Spring JDBC (`JdbcTemplate`) + sterownik ojdbc11 | zwykłe SQL-e, bez mapowania ORM (zgodnie z materiałami prowadzącego) |
| Baza | Oracle Database 21c XE (serwis `XEPDB1`) | baza z etapu I |
| Środowisko | Docker Compose: `dev` i `prod` | baza i aplikacja jednym poleceniem (`make build`) |
## 3. Architektura warstwowa i przepływ żądania

Klasyczny model trójwarstwowy (z sylabusa) w wariancie Spring MVC:

~~~
 Przeglądarka                 Serwer (Spring Boot)                         Baza
┌────────────┐  HTTP   ┌───────────────────────────────────────┐        ┌────────┐
│  HTML +    │ ──────► │ Spring Security (filtr: logowanie,    │        │        │
│  Bootstrap │         │ rola, CSRF)                           │        │        │
│            │         │        │                              │        │        │
│            │         │        ▼                              │        │ Oracle │
│            │         │ Kontroler (MVC)                       │  SQL   │  XE    │
│            │         │  - przyjmuje żądanie, waliduje dane  │ ─────► │        │
│            │         │  - woła DAO, wypełnia Model           │ ◄───── │        │
│            │         │        │                              │  wiersze        │
│            │         │        ▼                              │        │        │
│            │         │ DAO (JdbcTemplate)                    │        │        │
│            │ ◄────── │ Widok (Thymeleaf) → gotowy HTML       │        └────────┘
└────────────┘         └───────────────────────────────────────┘
~~~

### Odpowiedzialność warstw

| Warstwa | Co robi | Czego nie robi |
|---|---|---|
| Przeglądarka | wyświetla HTML, wysyła formularze i linki (GET/POST) | nie ma logiki biznesowej, nie rozmawia z bazą |
| Spring Security | sprawdza, czy użytkownik jest zalogowany i ma rolę do danej ścieżki; dodaje token CSRF | nie zna reguł biznesowych |
| Kontroler | mapuje URL na akcję, waliduje dane z formularza, wywołuje DAO, ustawia atrybuty modelu, wybiera widok lub przekierowanie | nie zawiera SQL-a |
| DAO | jedyne miejsce z SQL-em; metody typu `lista`, `pobierz`, `dodaj`, `zmien`, `usun` | nie zna HTTP ani widoków |
| Widok (Thymeleaf) | renderuje HTML z danych z modelu | nie wywołuje bazy |
| Oracle | przechowuje dane, pilnuje PK/FK/UNIQUE/CHECK | nie zna ról aplikacji |

 **Bez osobnej warstwy serwisów.** Przy tej skali kontroler
wywołuje DAO bezpośrednio. Operacje obejmujące kilka tabel (np. rejestracja:
`Uzytkownicy` + `Wspinacze`, transakcja T1) to jedna metoda DAO z
`@Transactional`.

### Gdzie sprawdzamy poprawność danych

Trzy poziomy, od najbliższego użytkownikowi:

1. **HTML** (`required`, `maxlength`, `type=email`) – szybka reakcja
   w przeglądarce, ale nie jest zabezpieczeniem.
2. **Kontroler** – właściwa walidacja i czytelne komunikaty po polsku.
   Tu realizujemy reguły biznesowe z etapu I (chronologia dat wyjazdu,
   ceny nieujemne itp.). *(propozycja)* Robimy to w kodzie aplikacji,
   bez triggerów w bazie – etap I dopuszczał obie możliwości.
3. **Baza** – ostatnia linia obrony. Wyjątki z JDBC
   (`DuplicateKeyException`, `DataIntegrityViolationException`)
   przechwytujemy i zamieniamy na zrozumiały komunikat albo stronę
   błędu, np. przy próbie usunięcia rekordu z powiązaniami (ORA-02292).

## 4. Perspektywy i bezpieczeństwo

### Perspektywy

| Perspektywa | Kto | Rola w Spring Security | Zakres |
|---|---|---|---|
| Gość (G) | niezalogowany | brak | strona główna, logowanie, rejestracja |
| Wąska (U) | zalogowany członek klubu | `ROLE_USER` | tylko własne dane: odczyt + zapis |
| Szeroka (A) | administrator | `ROLE_ADMIN` | pełny CRUD na wybranych tabelach |

Rola Organizator / Przewodnik (O) z etapu I w aplikacji nie występuje.
Zadania O przejmuje administrator. Kontrolę dostępu realizujemy w aplikacji,
a nie rolami bazodanowymi.

### Skąd bierzemy rolę *(propozycja)*

Dodajemy do `Uzytkownicy` jedną kolumnę. Jest to jedyna zmiana schematu z etapu I:

~~~sql
ALTER TABLE Uzytkownicy ADD rola VARCHAR2(10) DEFAULT 'USER' NOT NULL;
ALTER TABLE Uzytkownicy ADD CONSTRAINT uzytkownik_rola_CK
    CHECK (rola IN ('USER', 'ADMIN'));
ALTER TABLE Uzytkownicy MODIFY hash_hasla VARCHAR2(72);
~~~

- Rejestracja zawsze tworzy `USER`. Konto admina zakładamy raz w skrypcie
  z danymi startowymi.
- Odrzucone: osobna tabela ról (przy jednej roli na użytkownika to zbędna
  tabela i JOIN) oraz wyprowadzanie roli z `Przewodnicy` / `Wspinacze`
  (admin nie jest żadnym z nich, a podtyp to nie to samo co uprawnienia).
- Trzecia zmiana (`hash_hasla`) wynika z tego, że BCrypt ma 60 znaków,
  a `CHAR(64)` dopełnia spacjami i psuje porównanie.
- Dane startowe z etapu I mają hashe SHA-256, więc użytkownicy z nich
  nie zalogują się do aplikacji. Konta testowe zakładamy przez rejestrację
  albo generujemy skrypt z hashami BCrypt.

### Uwierzytelnianie

- Logowanie formularzem (`/login`), dane z tabeli `Uzytkownicy`.
  `UserDetailsService` pobiera wiersz po `username` i zwraca hash oraz rolę.
  Obecny użytkownik zaszyty w `SecurityConfig` znika.
- Hasła w bazie to BCrypt (już używany w `RegisterController`).
- Po zalogowaniu przekierowanie według roli: `USER` → `/panel`,
  `ADMIN` → `/admin`.
- Wylogowanie: `POST /logout` z tokenem CSRF (`th:action` dodaje go sam).

### Autoryzacja: reguły dostępu do ścieżek

| Ścieżka | Kto wejdzie | Inni |
|---|---|---|
| `/`, `/login`, `/register`, `/error`, zasoby statyczne | wszyscy | – |
| `/panel/**` | `USER` i `ADMIN` | gość → przekierowanie na `/login` |
| `/admin/**` | tylko `ADMIN` | `USER` → strona 403, gość → `/login` |
| pozostałe | zalogowani | gość → `/login` |

Reguły w jednym miejscu (`SecurityConfig`). Wymaganie prowadzącego jest
spełnione: zalogowany `USER`, który wpisze w pasku `/admin`, dostaje 403
z komunikatem „Aby wyświetlić stronę, zaloguj się z odpowiednimi uprawnieniami.”

### Ochrona danych „własnych” w perspektywie wąskiej

Reguły ścieżek nie wystarczą, bo `USER` mógłby podmienić identyfikator
w formularzu i edytować cudzy post. Dlatego:

1. Identyfikator użytkownika **zawsze bierzemy z sesji**, nigdy z formularza
   ani z adresu.
2. Zapytania modyfikujące własne dane zawsze zawierają warunek właściciela,
   np. `DELETE FROM Posty WHERE nr_posta = ? AND Uzytkownik_nr_uzytkownika = ?`.
3. Gdy zapytanie nie zmieniło żadnego wiersza (cudzy rekord), kontroler
   zwraca 403.

### Pozostałe zabezpieczenia (w standardzie Spring Security)

- CSRF włączony dla wszystkich formularzy `POST`.
- Zapytania SQL zawsze z parametrami (`?`), bez sklejania tekstu.
  Materiał prowadzącego składa `UPDATE` ze stringów, tego nie powielamy.
- *(propozycja, opcjonalnie)* Automatyczne wylogowanie po bezczynności
  (skrypt JS z materiałów prowadzącego). Tanie, a może podnieść ocenę za pomysł.

## 5. Zakres funkcjonalny

Aplikacja obejmuje trzy moduły, w sumie 12 z 17 tabel. Wymóg „powiązane
tabele” jest spełniony w każdym module. Tabele `Trasy`, `Schroniska`,
`Lokalizacje` i cztery tabele łączące tras i schronisk świadomie pomijamy.

| Moduł | Tabele | Priorytet |
|---|---|---|
| Konta i profil | `Uzytkownicy`, `Wspinacze` | obowiązkowy |
| Wyjazdy i zapisy | `Wyjazdy`, `Uczestnicy_wyjazdow` + słowniki `Srodki_Transportu`, `Przewodnicy` (tylko odczyt, listy rozwijane) | obowiązkowy |
| Posty i komentarze | `Posty`, `Komentarze` | obowiązkowy |
| Szczyty | `Szczyty`, `Zdobyte_szczyty` + słowniki `Kraje`, `Pasma_gorskie` (tylko odczyt) | jeśli starczy czasu |

### Macierz: tabela × perspektywa × operacja

C – dodawanie, R – odczyt, U – modyfikacja, D – usuwanie.
„własne” = tylko rekordy zalogowanego użytkownika.

| Tabela | Gość | Użytkownik (wąska) | Administrator (szeroka) |
|---|---|---|---|
| `Uzytkownicy` | C (rejestracja) | R, U własne | R, U, D |
| `Wspinacze` | – | R, U własne (polisa NNW, poziom) | R, U (ranga) |
| `Wyjazdy` | – | R | C, R, U, D |
| `Uczestnicy_wyjazdow` | – | C, R, D własne | R, U (status płatności), D |
| `Posty` | – | R wszystkie; C, U, D własne | R, D (moderacja) |
| `Komentarze` | – | R wszystkie; C, U, D własne | R, D (moderacja) |
| `Szczyty` | – | R | C, R, U, D |
| `Zdobyte_szczyty` | – | C, R, U, D własne | R, D |

Pokrycie punktacji:
- **wąska:** odczyt plus trzy operacje zapisu (wymagana co najmniej jedna);
- **szeroka:** pełny CRUD na `Wyjazdy` i `Szczyty`;
- **demonstracja błędu klucza obcego:** admin usuwa użytkownika lub wyjazd
  z powiązaniami (sekcja 7).

### Odstępstwa od macierzy z etapu I *(propozycja, do uzgodnienia)*

- Gość widzi tylko stronę główną, logowanie i rejestrację. W etapie I mógł
  czytać katalogi i posty. Jeśli chcecie, otwarcie listy wyjazdów dla gościa
  to jedna reguła w `SecurityConfig`.
- Status płatności zmienia admin. W etapie I mogło go zmieniać też U, ale
  samodzielne ustawienie „opłacony” bez weryfikacji nie ma sensu.
- Konta w całości zakłada rejestracja (brak „dodaj użytkownika” u admina).
  Admin nie zarządza słownikami (kraje, pasma, transport), te dane
  zostają z skryptu startowego.

### Transakcje z etapu I w aplikacji

| Transakcja | Gdzie w aplikacji |
|---|---|
| T1 Rejestracja i profil | `/register` tworzy wyłącznie `Uzytkownicy`; pierwszy zapis na `/profil` tworzy `Wspinacze` z domyślną rangą `nowicjusz` oraz wybranym poziomem i opcjonalną polisą |
| T3 Zapis na wyjazd | U: lista wyjazdów → „Zapisz się”; admin: zmiana statusu |
| T4 Dodanie szczytu | admin, moduł Szczyty (listy rozwijane krajów i pasm) |
| T5 Zdobyty szczyt | U: „Moje szczyty” |
| T6 Post i moderacja | U: „Moje posty”; admin: usuwanie cudzych |
| T2 Planowanie wyjazdu | admin: formularz wyjazdu (przewodnik opcjonalny) |

### Reguły biznesowe egzekwowane w kontrolerze

- data rozpoczęcia ≤ data zakończenia; cena ≥ 0;
- przypisany przewodnik ma licencję ważną co najmniej do końca wyjazdu;
- zapis na wyjazd wymaga numeru polisy NNW w profilu. Jeśli go brakuje,
  użytkownik dostaje komunikat i link do edycji profilu;
- treść posta i komentarza: maks. 100 znaków (limit `VARCHAR2(100)` z etapu I);
- unikalność loginu, e-maila, telefonu i numeru licencji pilnuje baza,
  kontroler zamienia błąd na komunikat.

## 6. Obsługa błędów

Błędy dzielą się na trzy rodzaje, każdy ma własne miejsce obsługi.

| Rodzaj | Przykład | Jak obsługujemy |
|---|---|---|
| Błąd użytkownika w formularzu | zła data, duplikat loginu, pusty tytuł | ten sam formularz wraca z czerwonym alertem i wpisanymi danymi (wzorzec z `RegisterController`) |
| Błąd związany z danymi / uprawnieniami | usunięcie rekordu z powiązaniami, brak uprawnień, nieistniejąca strona | osobna strona błędu w stylu aplikacji |
| Błąd techniczny | awaria bazy, wyjątek w kodzie | strona 500 bez śladu stosu, szczegóły tylko w logu |

### Strony błędów

- Spring Boot obsługuje `/error` domyślnym kontrolerem błędów i renderuje
  `resources/templates/error.html`; nie dodajemy własnego kontrolera ani
  konfiguracji błędów. Szablon pokazuje bezpieczny opis dla błędów bazy
  przekazany przez advice albo ogólny opis zależny od kodu HTTP.
- Strona błędu używa wspólnych fragmentów `head` i `header` i nie wyświetla
  wyjątków, komunikatów SQL ani śladów stosu.
- **403:** komunikat „Aby wyświetlić stronę, zaloguj się z odpowiednimi
  uprawnieniami.” oraz przyciski „Wróć do panelu” i „Zaloguj się”.
- **Gość na stronie chronionej:** przekierowanie na `/login` (domyślne
  zachowanie Spring Security), bez błędu.

### Błędy bazy danych

`DatabaseExceptionAdvice` przechwytuje nieobsłużone `DataAccessException`
w kontrolerach i renderuje `error.html`. Znane ograniczenia mają ogólne,
bezpieczne komunikaty; inne błędy są logowane ze szczegółami po stronie serwera
i zwracają stronę 500. Błędy formularzy pozostają lokalne tylko tam, gdzie
kontroler musi zachować wprowadzone wartości lub istniejący przepływ PRG:

| Wyjątek / kod Oracle | Znaczenie | Reakcja |
|---|---|---|
| ORA-00001 | naruszenie UNIQUE | formularze rejestracji/użytkownika zachowują własny komunikat duplikatu; pozostałe przypadki: strona 409 |
| ORA-02292 | usuwany rekord ma rekordy podrzędne | lokalny komunikat PRG przy usuwaniu użytkownika; w pozostałych przypadkach strona 409 |
| ORA-02291 | wskazany rekord nadrzędny nie istnieje | formularz wyjazdu wraca z wartościami i komunikatem; poza formularzem strona 409 |
| ORA-02290 (CHECK) | naruszenie reguły bazy | formularz panelu użytkowników/wyjazdu zachowuje wartości; poza formularzem strona 400 |
| inne `DataAccessException`, w tym nieprzypisane ORA-01400/01438/12899 | błąd bazy lub nieprzypisywalne ograniczenie | log po stronie serwera i bezpieczna strona 500 |

Kod Oracle jest odczytywany z łańcucha przyczyn `SQLException`. Komunikaty
użytkownika nie zawierają treści wyjątku ani nazw zapytań/ograniczeń.

### Walidacja ceny wyjazdu

Cena jest sprawdzana po stronie serwera w zakresie kolumny `Wyjazdy.cena`
(`NUMBER(10,2)`): jest nieujemna, nie przekracza `99 999 999,99` i nie wymaga
zaokrąglenia do dwóch miejsc dziesiętnych. Formularze deklarują ten sam limit
HTML, ale walidacja serwerowa pozostaje rozstrzygająca.

### Komunikaty o powodzeniu

Po każdej operacji zapisu stosujemy wzorzec POST-redirect-GET i krótki
alert Bootstrapa (np. „Dodano wyjazd”, „Zapisano na wyjazd”), przekazywany
przez `RedirectAttributes`. Podobnie działają już komunikaty „Wylogowano”
i „Nieprawidłowy login lub hasło”. Przy ocenie intuicyjności to dobre
miejsce na punkty za pomysł.
## 7. Otwarte kwestie

Legenda: **Decyzja** – wymaga potwierdzenia zespołu, od niej zależy kod.
**Do sprawdzenia** – rzecz techniczna, wystarczy zweryfikować.

### Decyzje do podjęcia

| # | Kwestia | Dlaczego ważne | Propozycja domyślna |
|---|---|---|---|
| 1 | **Zmiana schematu z etapu I**: kolumna `Uzytkownicy.rola` oraz `hash_hasla` jako `VARCHAR2(72)` | bez roli nie ma admina; `CHAR(64)` dopełnia BCrypt spacjami i psuje logowanie; dokumentacja etapu I przestaje odpowiadać bazie | przyjąć zmianę, w dokumentacji etapu II opisać ją w jednym akapicie |
| 4 | **Kto zmienia status płatności** | etap I dopuszczał też U, w aplikacji tylko admin | tylko admin |
| 5 | **Moduł Szczyty** (`Szczyty`, `Zdobyte_szczyty`) obowiązkowy czy opcjonalny | 4 tygodnie do terminu 14.01.2027 | opcjonalny, robimy po module wyjazdów i postów |
| 6 | **Reguły biznesowe: kontroler czy triggery** | etap I dopuszcza oba | kontroler; triggery tylko, jeśli zostanie czas |
| 7 | **Rola O (Organizator / Przewodnik)** | jest w macierzy RBAC z etapu I, w aplikacji pominięta | pominąć, zadania przejmuje admin |

### Do sprawdzenia

| # | Kwestia | Co zrobić |
|---|---|---|
| 8 | **Dane startowe i hasła.** Hashe w `insert.sql` to SHA-256, aplikacja używa BCrypt, więc te konta się nie zalogują | wygenerować skrypt z hashami BCrypt albo zakładać konta przez rejestrację; utworzyć konto `ADMIN` |
| 9 | **Spójność danych startowych z etapu I i `insert.sql`** (np. poziomy trudności: `Trudny` w dokumentacji, `trudna` w repo) | wybrać jeden zapis; listy rozwijane w formularzach muszą go zachować |
| 10 | **Baza w dokumentacji a baza w aplikacji.** Etap I: zdalna Oracle XE na serwerze uczelnianym, aplikacja: kontener Docker (`XEPDB1`) | potwierdzić, że ten sam DDL ładuje się do kontenera (`make import_sql`); sprawdzić, czy na zaliczeniu będzie używana baza lokalna, czy uczelniana |
| 12 | **Wersje zależności.** Materiały prowadzącego: Spring Boot 3.5, ojdbc17 z lokalnego pliku; repo: Spring Boot 4.2, ojdbc11 z Mavena | zostawić repo; przy opisie technologii w dokumentacji podać wersje z `pom.xml` |
| 13 | **Zapis na wyjazd wymaga polisy NNW** (reguła 5 z etapu I) | potwierdzić, że egzekwujemy w kontrolerze z linkiem do edycji profilu |

