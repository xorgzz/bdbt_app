# tylko środowisko dev
APP := bdbt_app_dev
DB  := bdbt_oracle_db_dev
SQLPLUS = bash -c 'sqlplus "$$@" -L "$$APP_USER/$$APP_USER_PASSWORD@//localhost:1521/XEPDB1"' sqlplus

# pozwala na zapis: make import_sql plik.sql
ifeq ($(firstword $(MAKECMDGOALS)),import_sql)
SQL_FILE := $(word 2,$(MAKECMDGOALS))
ifneq ($(SQL_FILE),)
.PHONY: $(SQL_FILE)
$(eval $(SQL_FILE):;@:)
endif
endif

# usuwa wszystkie tabele użytkownika aplikacji
define DROP_SQL
WHENEVER SQLERROR EXIT FAILURE
SET SERVEROUTPUT ON
BEGIN
 FOR i IN (SELECT sequence_name
              FROM USER_SEQUENCES) LOOP
    EXECUTE IMMEDIATE 'drop sequence '|| i.sequence_name ||'';
  END LOOP;
  FOR t IN (SELECT table_name FROM user_tables
            WHERE nested = 'NO' AND secondary = 'N' AND iot_name IS NULL) LOOP
    EXECUTE IMMEDIATE 'DROP TABLE "' || t.table_name || '" CASCADE CONSTRAINTS PURGE';
    DBMS_OUTPUT.PUT_LINE('Usunięto: ' || t.table_name);
  END LOOP;
END;
/
endef
export DROP_SQL

.PHONY: build clean log sql import_sql purge

# restartuje aplikację (przebudowuje kod); przy pierwszym razie stawia kontenery
build:
	@if docker container inspect $(APP) >/dev/null 2>&1; then \
		docker restart $(APP); \
	else \
		bash setup_dev.sh; \
	fi

# usuwa tylko tabele, baza i kontenery zostają
clean:
	@read -p "Usunąć wszystkie tabele (dev)? [y/N] " a && [ "$$a" = "y" ]
	@printf '%s\n' "$$DROP_SQL" | docker exec -i -e NLS_LANG=.AL32UTF8 $(DB) $(SQLPLUS) -s

log:
	docker logs -f $(APP)

# konsola SQL*Plus w bazie (wyjście: exit)
sql:
	docker exec -it -e NLS_LANG=.AL32UTF8 $(DB) $(SQLPLUS)

# ładuje plik SQL do bazy
import_sql:
	@test -f "$(SQL_FILE)" || { echo "Użycie: make import_sql plik.sql"; exit 1; }
	@{ printf 'WHENEVER SQLERROR EXIT FAILURE ROLLBACK\nSET DEFINE OFF\n'; cat "$(SQL_FILE)"; printf '\nEXIT\n'; } | docker exec -i -e NLS_LANG=.AL32UTF8 $(DB) $(SQLPLUS) -s

# usuwa kontenery, wolumeny i dane bazy dev, obrazy zostają (.env zostaje)

purge:
	@read -p "Usunąć WSZYSTKO z dev: kontenery, cache i bazę? [t/N] " a && [ "$$a" = "t" ]
	docker compose -f docker-compose.dev.yml down -v --remove-orphans
	sudo rm -rf ../data_base/dev