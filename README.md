## Setup

Wymagane są Docker z Compose, `openssl` i `sudo` (do nadania uprawnień katalogowi z danymi Oracle). Do poleceń `make` potrzebny jest też `make`. Przy pierwszym uruchomieniu skrypt tworzy plik `.env` z losowymi hasłami, jeśli go jeszcze nie ma. Pierwszy start bazy może potrwać kilka minut.

**Dev:** uruchom `make build` (lub `./setup_dev.sh`). Aplikacja budowana jest z lokalnych plików i działa pod http://localhost:6967, a Oracle na porcie 6970 (dane w `../data_base/dev`). Po zmianach w kodzie wykonaj `make build`. Logi: `make log`.

**Prod:** uruchom `./setup_prod.sh`. Kontener pobiera gałąź `master` z repozytorium `GITHUB_REPO` do `../app` i co ok. 10 sekund sprawdza, czy pojawił się nowy commit; jeśli tak, przebudowuje i restartuje aplikację. Dla prywatnego repozytorium dopisz `GITHUB_TOKEN` do `.env`. Aplikacja działa pod http://localhost:6969, a Oracle na porcie 6968 (dane w `../data_base/prod`). Logi: `docker logs -f bdbt_app`.

## Makefile (tylko dev)

Polecenia uruchamiaj w katalogu z `Makefile`.

| Polecenie | Działanie |
|---|---|
| `make build` | Restartuje aplikację i przebudowuje kod. Jeśli kontener aplikacji nie istnieje, uruchamia `setup_dev.sh`. |
| `make log` | Pokazuje logi aplikacji na żywo (wyjście: Ctrl+C). |
| `make sql` | Otwiera konsolę SQL*Plus w bazie (wyjście: `exit`). |
| `make import_sql file.sql` | Ładuje plik SQL do bazy. |
| `make clean` | Po potwierdzeniu (`t`) usuwa wszystkie tabele wraz z danymi. |
| `make purge` | Po potwierdzeniu usuwa kontenery, wolumeny i dane bazy dev. Obrazy Dockera i plik `.env` zostają. |

### Typowa praca

```bash
make build                    # start lub restart aplikacji
make log                      # sprawdzenie, czy aplikacja wstała
make import_sql schema.sql    # załadowanie tabel i danych
make sql                      # ręczne zapytania
```

`schema.sql` to przykładowa nazwa. Przy pierwszym starcie poczekaj, aż baza będzie gotowa, zanim użyjesz poleceń SQL.

### Uwagi

- `make sql`, `make import_sql` i `make clean` wymagają działającego kontenera bazy i łączą się jako `DB_USER`.
- Plik SQL musi być w składni Oracle, a ścieżka do niego nie może zawierać spacji.
- Import zatrzymuje się na pierwszym błędzie SQL. Niezatwierdzone zmiany danych są wycofywane, ale wykonane wcześniej `CREATE`, `ALTER`, `DROP` i `COMMIT` zostają.
- `make clean` nie usuwa widoków, procedur ani samodzielnie utworzonych sekwencji. Tej operacji nie da się cofnąć zwykłym `ROLLBACK`.
- Jeśli kontenery istnieją, ale baza jest zatrzymana, uruchom `./setup_dev.sh`.

## Zmiany w schemacie bazy danych (etap II)

Zmiany względem etapu I są scalone bezpośrednio w `resources/sql/database.sql`:

- w tabeli `Uzytkownicy` dodano kolumnę `rola VARCHAR2(10) DEFAULT 'USER' NOT NULL` z ograniczeniem `uzytkownik_rola_CK CHECK (rola IN ('USER', 'ADMIN'))` (domyślnie `USER`),
- zmieniono typ kolumny `hash_hasla` z `CHAR(64)` na `VARCHAR2(72)`, ponieważ `CHAR` dopełnia 60-znakowe hashe BCrypt spacjami.

Import schematu i danych testowych:

```bash
make import_sql resources/sql/database.sql
make import_sql resources/sql/insert.sql
```

Konta testowe z hashem BCrypt dodane do `resources/sql/insert.sql`:

| Login | Hasło | Rola | Profil |
|---|---|---|---|
| `admin` | `pass` | `ADMIN` | brak |
| `pawel` | `pass` | `USER` | `Wspinacz` |

Uwaga: pozostałe konta z `resources/sql/insert.sql` (ID 1–25) nadal zawierają hashe SHA-256 i nie zalogują się przy użyciu BCrypt.

## Połączenie z bazą z zewnętrznego narzędzia (dev)

| Pole | Wartość |
|---|---|
| Host | `localhost` |
| Port | `6970` |
| Service name | `XEPDB1` |
| Użytkownik | `DB_USER` z `.env` |
| Hasło | `DB_PASSWORD` z `.env` |

Zmiana hasła w `.env` nie zmienia go w już utworzonej bazie.