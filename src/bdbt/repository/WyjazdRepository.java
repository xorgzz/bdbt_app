package bdbt.repository;

import bdbt.model.Uzytkownik;
import bdbt.model.PrzewodnikWyjazdu;
import bdbt.model.SrodekTransportu;
import bdbt.model.Wyjazd;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Przechowuje wyjazdy i zapisy uczestników w bazie Oracle
 * (tabele {@code Wyjazdy} oraz {@code Uczestnicy_wyjazdow}).
 */
@Repository
public class WyjazdRepository {

    public enum WynikZapisu {
        ZAPISANO,
        JUZ_ZAPISANY,
        BRAK_WYJAZDU,
        BRAK_POLISY,
        NIEWAZNA_LICENCJA,
        NIE_ZAPISANO
    }

    public static final List<String> STATUSY_PLATNOSCI =
            List.of("oczekuje", "zaliczka", "opłacone");
    private static final Set<String> DOZWOLONE_STATUSY_PLATNOSCI =
            Set.copyOf(STATUSY_PLATNOSCI);

    private static final RowMapper<Wyjazd> WYJAZD_ROW_MAPPER = WyjazdRepository::mapWyjazd;
    private static final RowMapper<Uzytkownik> UCZESTNIK_ROW_MAPPER = WyjazdRepository::mapUczestnik;

    private final JdbcTemplate jdbc;

    public WyjazdRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Wyjazd> findAll() {
        return jdbc.query("""
                SELECT w.nr_wyjazdu, w.nazwa, w.cel_podrozy, w.opis,
                       w.poziom_trudnosci, w.data_rozpoczenia, w.data_zakonczenia, w.cena,
                       w.Przewodnik_nr_uzytkownika, u.imie || ' ' || u.nazwisko AS przewodnik,
                       w.Srodki_Transportu_nr_transport, t.nazwa_transportu
                FROM Wyjazdy w
                LEFT JOIN Przewodnicy p ON p.nr_uzytkownika = w.Przewodnik_nr_uzytkownika
                LEFT JOIN Uzytkownicy u ON u.nr_uzytkownika = p.nr_uzytkownika
                JOIN Srodki_Transportu t ON t.nr_transportu = w.Srodki_Transportu_nr_transport
                ORDER BY data_rozpoczenia, nr_wyjazdu
                """, WYJAZD_ROW_MAPPER);
    }

    public Optional<Wyjazd> findByNr(int nr) {
        return jdbc.query("""
                SELECT w.nr_wyjazdu, w.nazwa, w.cel_podrozy, w.opis,
                       w.poziom_trudnosci, w.data_rozpoczenia, w.data_zakonczenia, w.cena,
                       w.Przewodnik_nr_uzytkownika, u.imie || ' ' || u.nazwisko AS przewodnik,
                       w.Srodki_Transportu_nr_transport, t.nazwa_transportu
                FROM Wyjazdy w
                LEFT JOIN Przewodnicy p ON p.nr_uzytkownika = w.Przewodnik_nr_uzytkownika
                LEFT JOIN Uzytkownicy u ON u.nr_uzytkownika = p.nr_uzytkownika
                JOIN Srodki_Transportu t ON t.nr_transportu = w.Srodki_Transportu_nr_transport
                WHERE w.nr_wyjazdu = ?
                """, WYJAZD_ROW_MAPPER, nr).stream().findFirst();
    }

    public List<SrodekTransportu> findSrodkiTransportu() {
        return jdbc.query("""
                SELECT nr_transportu, nazwa_transportu
                FROM Srodki_Transportu
                ORDER BY nazwa_transportu
                """, (rs, rowNum) -> new SrodekTransportu(
                rs.getInt("nr_transportu"), rs.getString("nazwa_transportu")));
    }

    public List<PrzewodnikWyjazdu> findPrzewodnicy() {
        return jdbc.query("""
                SELECT p.nr_uzytkownika, u.imie, u.nazwisko, p.data_waznosci_licencji
                FROM Przewodnicy p
                JOIN Uzytkownicy u ON u.nr_uzytkownika = p.nr_uzytkownika
                ORDER BY u.nazwisko, u.imie
                """, (rs, rowNum) -> new PrzewodnikWyjazdu(
                rs.getInt("nr_uzytkownika"), rs.getString("imie"),
                rs.getString("nazwisko"), rs.getDate("data_waznosci_licencji").toLocalDate()));
    }

    public boolean czyIstniejeTransport(int nrTransportu) {
        return countRows("""
                SELECT COUNT(*) FROM Srodki_Transportu WHERE nr_transportu = ?
                """, nrTransportu) > 0;
    }

    /** Checks that the guide's license is valid through the trip's final day. */
    public boolean przewodnikWazny(int nrPrzewodnika, LocalDate dataZakonczenia) {
        return countRows("""
                SELECT COUNT(*) FROM Przewodnicy
                WHERE nr_uzytkownika = ? AND data_waznosci_licencji >= ?
                """, nrPrzewodnika, Date.valueOf(dataZakonczenia)) > 0;
    }

    /** Inserts a trip using the supplied guide, transport, and schedule details. */
    public boolean dodaj(String nazwa, String cel, LocalDate od, LocalDate doDnia,
                         BigDecimal cena, String opis, String poziomTrudnosci,
                         Integer nrPrzewodnika, int nrTransportu) {
        int inserted = jdbc.update("""
                INSERT INTO Wyjazdy
                    (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci,
                     data_rozpoczenia, data_zakonczenia, cena,
                     Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport)
                VALUES (seq_wyjazdy.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                nazwa, cel, opis, poziomTrudnosci, Date.valueOf(od), Date.valueOf(doDnia),
                cena, new SqlParameterValue(Types.INTEGER, nrPrzewodnika), nrTransportu);
        return inserted == 1;
    }

    /** Updates a trip and reports whether a row with that ID was changed. */
    public boolean aktualizuj(int nr, String nazwa, String cel,
                              LocalDate od, LocalDate doDnia, BigDecimal cena,
                              String opis, String poziomTrudnosci,
                              Integer nrPrzewodnika, int nrTransportu) {
        int updated = jdbc.update("""
                UPDATE Wyjazdy
                SET nazwa = ?, cel_podrozy = ?, opis = ?, poziom_trudnosci = ?,
                    data_rozpoczenia = ?, data_zakonczenia = ?, cena = ?,
                    Przewodnik_nr_uzytkownika = ?, Srodki_Transportu_nr_transport = ?
                WHERE nr_wyjazdu = ?
                """,
                nazwa, cel, opis, poziomTrudnosci, Date.valueOf(od), Date.valueOf(doDnia),
                cena, new SqlParameterValue(Types.INTEGER, nrPrzewodnika), nrTransportu, nr);
        return updated == 1;
    }

    /**
     * Registers an eligible climber for a trip, enforcing insurance and guide-license
     * validity in the insert as well as in the preliminary checks.
     *
     * @return the reason registration succeeded or was rejected
     */
    public WynikZapisu zapisz(int nrWyjazdu, String username) {
        if (countRows("SELECT COUNT(*) FROM Wyjazdy WHERE nr_wyjazdu = ?", nrWyjazdu) == 0) {
            return WynikZapisu.BRAK_WYJAZDU;
        }
        if (countRows("""
                SELECT COUNT(*)
                FROM Uzytkownicy u
                JOIN Wspinacze w ON w.nr_uzytkownika = u.nr_uzytkownika
                WHERE u.username = ?
                  AND w.nr_polisy_nnw IS NOT NULL
                  AND TRIM(w.nr_polisy_nnw) IS NOT NULL
                """, username) == 0) {
            return WynikZapisu.BRAK_POLISY;
        }
        if (countRows("""
                SELECT COUNT(*)
                FROM Wyjazdy w
                JOIN Przewodnicy p ON p.nr_uzytkownika = w.Przewodnik_nr_uzytkownika
                WHERE w.nr_wyjazdu = ?
                  AND p.data_waznosci_licencji < w.data_zakonczenia
                """, nrWyjazdu) > 0) {
            return WynikZapisu.NIEWAZNA_LICENCJA;
        }
        try {
            int inserted = jdbc.update("""
                    INSERT INTO Uczestnicy_wyjazdow
                        (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu,
                         data_zgloszenia, status_platnosci, rola_w_wyjezdzie)
                    SELECT u.nr_uzytkownika, w.nr_wyjazdu, SYSDATE, 'oczekuje', 'uczestnik'
                    FROM Uzytkownicy u
                    JOIN Wspinacze c ON c.nr_uzytkownika = u.nr_uzytkownika
                    JOIN Wyjazdy w ON w.nr_wyjazdu = ?
                    LEFT JOIN Przewodnicy p ON p.nr_uzytkownika = w.Przewodnik_nr_uzytkownika
                    WHERE u.username = ?
                      AND c.nr_polisy_nnw IS NOT NULL
                      AND TRIM(c.nr_polisy_nnw) IS NOT NULL
                      AND (w.Przewodnik_nr_uzytkownika IS NULL
                           OR p.data_waznosci_licencji >= w.data_zakonczenia)
                    """, nrWyjazdu, username);
            return inserted == 1 ? WynikZapisu.ZAPISANO : WynikZapisu.NIE_ZAPISANO;
        } catch (DuplicateKeyException e) {
            return WynikZapisu.JUZ_ZAPISANY;
        }
    }

    public Set<Integer> findZapisaneWyjazdy(String username) {
        List<Integer> ids = jdbc.query("""
                SELECT uw.Wyjazd_nr_wyjazdu
                FROM Uczestnicy_wyjazdow uw
                JOIN Uzytkownicy u ON u.nr_uzytkownika = uw.Uzytkownik_nr_uzytkownika
                WHERE u.username = ?
                """, (rs, rowNum) -> rs.getInt("Wyjazd_nr_wyjazdu"), username);
        return new HashSet<>(ids);
    }

    public List<Uzytkownik> findUczestnicy(int nrWyjazdu) {
        return jdbc.query("""
                SELECT u.nr_uzytkownika, u.username, u.email, u.nr_telefonu,
                       u.imie, u.nazwisko, u.plec, u.rola,
                       CASE
                           WHEN pr.nr_uzytkownika IS NOT NULL THEN 'PRZEWODNIK'
                           WHEN w.nr_uzytkownika IS NOT NULL THEN 'WSPINACZ'
                           ELSE 'BRAK'
                       END AS typ_profilu,
                       w.ranga, w.nr_polisy_nnw, w.poziom_zaawansowania,
                       pr.nr_licencji, pr.data_waznosci_licencji, pr.jezyki_obce
                FROM Uczestnicy_wyjazdow uw
                JOIN Uzytkownicy u ON u.nr_uzytkownika = uw.Uzytkownik_nr_uzytkownika
                LEFT JOIN Wspinacze w ON w.nr_uzytkownika = u.nr_uzytkownika
                LEFT JOIN Przewodnicy pr ON pr.nr_uzytkownika = u.nr_uzytkownika
                WHERE uw.Wyjazd_nr_wyjazdu = ?
                ORDER BY u.nazwisko, u.imie, u.username
                """, UCZESTNIK_ROW_MAPPER, nrWyjazdu);
    }

    public Map<String, String> findStatusyPlatnosci(int nrWyjazdu) {
        Map<String, String> statuses = new HashMap<>();
        jdbc.query("""
                SELECT u.username, uw.status_platnosci
                FROM Uczestnicy_wyjazdow uw
                JOIN Uzytkownicy u ON u.nr_uzytkownika = uw.Uzytkownik_nr_uzytkownika
                WHERE uw.Wyjazd_nr_wyjazdu = ?
                """, rs -> {
                    statuses.put(rs.getString("username"), rs.getString("status_platnosci"));
                }, nrWyjazdu);
        return statuses;
    }

    /** Updates payment status only when it is one of the supported values. */
    public boolean zmienStatusPlatnosci(int nrWyjazdu, String username, String status) {
        if (status == null || !DOZWOLONE_STATUSY_PLATNOSCI.contains(status)) {
            return false;
        }
        return jdbc.update("""
                UPDATE Uczestnicy_wyjazdow
                SET status_platnosci = ?
                WHERE Wyjazd_nr_wyjazdu = ?
                  AND Uzytkownik_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, status, nrWyjazdu, username) == 1;
    }

    public Map<Integer, Integer> findLiczbaUczestnikowWgWyjazdu() {
        Map<Integer, Integer> mapa = new HashMap<>();
        jdbc.query("""
                SELECT Wyjazd_nr_wyjazdu, COUNT(*) AS liczba
                FROM Uczestnicy_wyjazdow
                GROUP BY Wyjazd_nr_wyjazdu
                """, rs -> {
            mapa.put(rs.getInt("Wyjazd_nr_wyjazdu"), rs.getInt("liczba"));
        });
        return mapa;
    }

    /** Removes a participant and reports whether an enrollment row was deleted. */
    public boolean wypisz(int nrWyjazdu, String username) {
        int deleted = jdbc.update("""
                DELETE FROM Uczestnicy_wyjazdow
                WHERE Wyjazd_nr_wyjazdu = ?
                  AND Uzytkownik_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, nrWyjazdu, username);
        return deleted > 0;
    }

    /** Deletes participant enrollments and their trip atomically. */
    @Transactional
    public void usun(int nrWyjazdu) {
        jdbc.update("DELETE FROM Uczestnicy_wyjazdow WHERE Wyjazd_nr_wyjazdu = ?", nrWyjazdu);
        jdbc.update("DELETE FROM Wyjazdy WHERE nr_wyjazdu = ?", nrWyjazdu);
    }

    private static Wyjazd mapWyjazd(ResultSet rs, int rowNum) throws SQLException {
        int guideId = rs.getInt("Przewodnik_nr_uzytkownika");
        Integer nrPrzewodnika = rs.wasNull() ? null : guideId;
        return new Wyjazd(
                rs.getInt("nr_wyjazdu"),
                rs.getString("nazwa"),
                rs.getString("cel_podrozy"),
                rs.getDate("data_rozpoczenia").toLocalDate(),
                rs.getDate("data_zakonczenia").toLocalDate(),
                rs.getBigDecimal("cena"),
                rs.getString("opis"),
                rs.getString("poziom_trudnosci"),
                nrPrzewodnika,
                rs.getString("przewodnik"),
                rs.getInt("Srodki_Transportu_nr_transport"),
                rs.getString("nazwa_transportu")
        );
    }

    private int countRows(String sql, Object... args) {
        return Objects.requireNonNull(
                jdbc.queryForObject(sql, Integer.class, args),
                "COUNT query returned no result");
    }

    private static Uzytkownik mapUczestnik(ResultSet rs, int rowNum) throws SQLException {
        Date licencjaDate = rs.getDate("data_waznosci_licencji");
        return new Uzytkownik(
                rs.getInt("nr_uzytkownika"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("nr_telefonu"),
                rs.getString("imie"),
                rs.getString("nazwisko"),
                rs.getString("plec"),
                rs.getString("rola"),
                rs.getString("typ_profilu"),
                rs.getString("ranga"),
                rs.getString("nr_polisy_nnw"),
                rs.getString("poziom_zaawansowania"),
                rs.getString("nr_licencji"),
                licencjaDate != null ? licencjaDate.toLocalDate() : null,
                rs.getString("jezyki_obce")
        );
    }
}
