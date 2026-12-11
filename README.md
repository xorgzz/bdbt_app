## Setup

Wymagane są Docker z Compose, `openssl` i `sudo` (do nadania uprawnień katalogowi z danymi Oracle). Przy pierwszym uruchomieniu skrypt tworzy plik `.env` z losowymi hasłami, jeśli go jeszcze nie ma. Pierwszy start bazy może potrwać kilka minut.

**Dev:** uruchom `./setup_dev.sh`. Aplikacja budowana jest z lokalnych plików i działa pod http://localhost:6967, a Oracle na porcie 6970 (dane w `../data_base/dev`). Po zmianach w kodzie wykonaj `docker restart bdbt_app_dev`. Logi: `docker logs -f bdbt_app_dev`.

**Prod:** uruchom `./setup_prod.sh`. Kontener pobiera gałąź `master` z repozytorium `GITHUB_REPO` do `../app` i co ok. 10 sekund sprawdza, czy pojawił się nowy commit; jeśli tak, przebudowuje i restartuje aplikację. Dla prywatnego repozytorium dopisz `GITHUB_TOKEN` do `.env`. Aplikacja działa pod http://localhost:6969, a Oracle na porcie 6968 (dane w `../data_base/prod`). Logi: `docker logs -f bdbt_app`.
