package bdbt.repository;

import bdbt.model.Uzytkownik;
import bdbt.model.Wyjazd;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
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
        BRAK_WYJAZDU
    }

    private static final RowMapper<Wyjazd> WYJAZD_ROW_MAPPER = WyjazdRepository::mapWyjazd;
    private static final RowMapper<Uzytkownik> UCZESTNIK_ROW_MAPPER = WyjazdRepository::mapUczestnik;

    private final JdbcTemplate jdbc;

    public WyjazdRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Zwraca wszystkie wyjazdy posortowane chronologicznie. */
    public List<Wyjazd> findAll() {
        return jdbc.query("""
                SELECT nr_wyjazdu, nazwa, cel_podrozy,
                       data_rozpoczenia, data_zakonczenia, cena
                FROM Wyjazdy
                ORDER BY data_rozpoczenia, nr_wyjazdu
                """, WYJAZD_ROW_MAPPER);
    }

    /** Wyszukuje wyjazd o podanym numerze. */
    public Optional<Wyjazd> findByNr(int nr) {
        return jdbc.query("""
                SELECT nr_wyjazdu, nazwa, cel_podrozy,
                       data_rozpoczenia, data_zakonczenia, cena
                FROM Wyjazdy
                WHERE nr_wyjazdu = ?
                """, WYJAZD_ROW_MAPPER, nr).stream().findFirst();
    }

    /**
     * Dodaje nowy wyjazd do tabeli {@code Wyjazdy}.
     * Używa domyślnego poziomu trudności {@code 'średnia'} oraz pierwszego dostępnego
     * środka transportu z tabeli {@code Srodki_Transportu}.
     *
     * @return {@code true}, jeśli wiersz został dodany (false, gdy brak słownika transportu)
     */
    public boolean dodaj(String nazwa, String cel, LocalDate od,
                         LocalDate doDnia, BigDecimal cena) {
        int inserted = jdbc.update("""
                INSERT INTO Wyjazdy
                    (nr_wyjazdu, nazwa, cel_podrozy, opis, poziom_trudnosci,
                     data_rozpoczenia, data_zakonczenia, cena,
                     Przewodnik_nr_uzytkownika, Srodki_Transportu_nr_transport)
                SELECT seq_wyjazdy.NEXTVAL, ?, ?, NULL, 'średnia', ?, ?, ?, NULL, t.nr_transportu
                FROM (SELECT MIN(nr_transportu) AS nr_transportu FROM Srodki_Transportu) t
                WHERE t.nr_transportu IS NOT NULL
                """,
                nazwa, cel, Date.valueOf(od), Date.valueOf(doDnia), cena);
        return inserted == 1;
    }

    /**
     * Aktualizuje podstawowe dane wyjazdu o podanym numerze.
     *
     * @return {@code true}, jeśli wyjazd istnieje i został zaktualizowany
     */
    public boolean aktualizuj(int nr, String nazwa, String cel,
                              LocalDate od, LocalDate doDnia, BigDecimal cena) {
        int updated = jdbc.update("""
                UPDATE Wyjazdy
                SET nazwa = ?, cel_podrozy = ?, data_rozpoczenia = ?,
                    data_zakonczenia = ?, cena = ?
                WHERE nr_wyjazdu = ?
                """,
                nazwa, cel, Date.valueOf(od), Date.valueOf(doDnia), cena, nr);
        return updated == 1;
    }

    /** Zapisuje użytkownika na istniejący wyjazd w tabeli {@code Uczestnicy_wyjazdow}. */
    public WynikZapisu zapisz(int nrWyjazdu, String username) {
        try {
            int inserted = jdbc.update("""
                    INSERT INTO Uczestnicy_wyjazdow
                        (Uzytkownik_nr_uzytkownika, Wyjazd_nr_wyjazdu,
                         data_zgloszenia, status_platnosci, rola_w_wyjezdzie)
                    SELECT u.nr_uzytkownika, w.nr_wyjazdu, SYSDATE, 'oczekuje', 'uczestnik'
                    FROM Uzytkownicy u
                    CROSS JOIN Wyjazdy w
                    WHERE u.username = ? AND w.nr_wyjazdu = ?
                    """, username, nrWyjazdu);
            return inserted == 1 ? WynikZapisu.ZAPISANO : WynikZapisu.BRAK_WYJAZDU;
        } catch (DuplicateKeyException e) {
            return WynikZapisu.JUZ_ZAPISANY;
        }
    }

    /** Zwraca numery wyjazdów, na które zapisany jest podany użytkownik. */
    public Set<Integer> findZapisaneWyjazdy(String username) {
        List<Integer> ids = jdbc.query("""
                SELECT uw.Wyjazd_nr_wyjazdu
                FROM Uczestnicy_wyjazdow uw
                JOIN Uzytkownicy u ON u.nr_uzytkownika = uw.Uzytkownik_nr_uzytkownika
                WHERE u.username = ?
                """, (rs, rowNum) -> rs.getInt("Wyjazd_nr_wyjazdu"), username);
        return new HashSet<>(ids);
    }

    /** Zwraca listę uczestników wyjazdu wraz z ich imieniem, nazwiskiem, typem profilu i poziomem. */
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

    /** Zwraca liczbę zapisanych uczestników dla każdego wyjazdu. */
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

    /** Wypisuje użytkownika z wyjazdu; zwraca {@code true}, jeśli był zapisany. */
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

    /** Usuwa wyjazd wraz z jego zapisami uczestników w jednej transakcji. */
    @Transactional
    public void usun(int nrWyjazdu) {
        jdbc.update("DELETE FROM Uczestnicy_wyjazdow WHERE Wyjazd_nr_wyjazdu = ?", nrWyjazdu);
        jdbc.update("DELETE FROM Wyjazdy WHERE nr_wyjazdu = ?", nrWyjazdu);
    }

    private static Wyjazd mapWyjazd(ResultSet rs, int rowNum) throws SQLException {
        return new Wyjazd(
                rs.getInt("nr_wyjazdu"),
                rs.getString("nazwa"),
                rs.getString("cel_podrozy"),
                rs.getDate("data_rozpoczenia").toLocalDate(),
                rs.getDate("data_zakonczenia").toLocalDate(),
                rs.getBigDecimal("cena")
        );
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
