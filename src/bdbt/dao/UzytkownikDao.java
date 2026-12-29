package bdbt.dao;

import bdbt.model.Uzytkownik;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides transactional JDBC access to {@code Uzytkownicy} and subtype tables
 * ({@code Wspinacze}, {@code Przewodnicy}). Never reads {@code hash_hasla}.
 */
@Repository
public class UzytkownikDao {

    private static final String SELECT_BASE = """
            SELECT u.nr_uzytkownika, u.username, u.email, u.nr_telefonu,
                   u.imie, u.nazwisko, u.plec, u.rola,
                   CASE
                       WHEN pr.nr_uzytkownika IS NOT NULL THEN 'PRZEWODNIK'
                       WHEN w.nr_uzytkownika IS NOT NULL THEN 'WSPINACZ'
                       ELSE 'BRAK'
                   END AS typ_profilu,
                   w.ranga, w.nr_polisy_nnw, w.poziom_zaawansowania,
                   pr.nr_licencji, pr.data_waznosci_licencji, pr.jezyki_obce
            FROM Uzytkownicy u
            LEFT JOIN Wspinacze w ON w.nr_uzytkownika = u.nr_uzytkownika
            LEFT JOIN Przewodnicy pr ON pr.nr_uzytkownika = u.nr_uzytkownika
            """;

    private static final RowMapper<Uzytkownik> ROW_MAPPER = UzytkownikDao::mapRow;

    private final JdbcTemplate jdbc;

    public UzytkownikDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Returns all users ordered by ID with their optional profile subtype data. */
    public List<Uzytkownik> findAll() {
        return jdbc.query(SELECT_BASE + " ORDER BY u.nr_uzytkownika", ROW_MAPPER);
    }

    /** Finds a single user by ID, including optional climber or guide details. */
    public Optional<Uzytkownik> findById(int nrUzytkownika) {
        return jdbc.query(
                SELECT_BASE + " WHERE u.nr_uzytkownika = ?",
                ROW_MAPPER,
                nrUzytkownika
        ).stream().findFirst();
    }

    /** Finds a user and their optional subtype data by username. */
    public Optional<Uzytkownik> findByUsername(String username) {
        return jdbc.query(
                SELECT_BASE + " WHERE u.username = ?",
                ROW_MAPPER,
                username
        ).stream().findFirst();
    }

    /**
     * Creates or updates climber details for the user identified by username.
     *
     * @return the number of affected rows, or zero if the username does not exist
     */
    public int saveClimberProfile(String username, String nrPolisyNnw,
                                  String poziomZaawansowania) {
        return jdbc.update("""
                MERGE INTO Wspinacze w
                USING (
                    SELECT nr_uzytkownika
                    FROM Uzytkownicy
                    WHERE username = ?
                ) u
                ON (w.nr_uzytkownika = u.nr_uzytkownika)
                WHEN MATCHED THEN UPDATE SET
                    w.nr_polisy_nnw = ?, w.poziom_zaawansowania = ?
                WHEN NOT MATCHED THEN INSERT
                    (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania)
                VALUES (u.nr_uzytkownika, 'nowicjusz', ?, ?)
                """,
                username,
                new SqlParameterValue(Types.VARCHAR, nrPolisyNnw),
                poziomZaawansowania,
                new SqlParameterValue(Types.VARCHAR, nrPolisyNnw),
                poziomZaawansowania);
    }

    /** Creates a user and optionally a matching {@code Wspinacze} or {@code Przewodnicy} row. */
    @Transactional
    public int create(Uzytkownik user, String passwordHash) {
        Integer nextId = jdbc.queryForObject("SELECT seq_uzytkownicy.NEXTVAL FROM dual", Integer.class);
        if (nextId == null) {
            throw new IllegalStateException("Nie udało się pobrać kolejnego ID z sekwencji seq_uzytkownicy.");
        }

        jdbc.update("""
                INSERT INTO Uzytkownicy
                    (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla, rola)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                nextId,
                user.username(),
                user.email(),
                user.nrTelefonu(),
                user.imie(),
                user.nazwisko(),
                user.plec(),
                passwordHash,
                user.rola());

        syncSubtype(nextId, user);
        return nextId;
    }

    /**
     * Updates user fields and synchronizes the {@code Wspinacze}/{@code Przewodnicy} row.
     * When {@code newPasswordHash} is {@code null}, the existing password hash is preserved.
     */
    @Transactional
    public boolean update(Uzytkownik user, String newPasswordHash) {
        int updated;
        if (newPasswordHash == null) {
            updated = jdbc.update("""
                    UPDATE Uzytkownicy
                    SET username = ?, email = ?, nr_telefonu = ?,
                        imie = ?, nazwisko = ?, plec = ?, rola = ?
                    WHERE nr_uzytkownika = ?
                    """,
                    user.username(),
                    user.email(),
                    user.nrTelefonu(),
                    user.imie(),
                    user.nazwisko(),
                    user.plec(),
                    user.rola(),
                    user.nrUzytkownika());
        } else {
            updated = jdbc.update("""
                    UPDATE Uzytkownicy
                    SET username = ?, email = ?, nr_telefonu = ?,
                        imie = ?, nazwisko = ?, plec = ?, rola = ?, hash_hasla = ?
                    WHERE nr_uzytkownika = ?
                    """,
                    user.username(),
                    user.email(),
                    user.nrTelefonu(),
                    user.imie(),
                    user.nazwisko(),
                    user.plec(),
                    user.rola(),
                    newPasswordHash,
                    user.nrUzytkownika());
        }

        if (updated != 1) {
            return false;
        }
        syncSubtype(user.nrUzytkownika(), user);
        return true;
    }

    /**
     * Deletes a user together with its subtype rows if no other tables reference them.
     * If related records exist (trips, posts, comments, participants, peaks), Oracle throws
     * ORA-02292 and the whole transaction rolls back.
     */
    @Transactional
    public boolean deleteById(int nrUzytkownika) {
        jdbc.update("DELETE FROM Wspinacze WHERE nr_uzytkownika = ?", nrUzytkownika);
        jdbc.update("DELETE FROM Przewodnicy WHERE nr_uzytkownika = ?", nrUzytkownika);
        return jdbc.update("DELETE FROM Uzytkownicy WHERE nr_uzytkownika = ?", nrUzytkownika) == 1;
    }

    private void syncSubtype(int nrUzytkownika, Uzytkownik user) {
        switch (user.typProfilu()) {
            case Uzytkownik.PROFIL_WSPINACZ -> {
                jdbc.update("DELETE FROM Przewodnicy WHERE nr_uzytkownika = ?", nrUzytkownika);
                int updated = jdbc.update("""
                        UPDATE Wspinacze
                        SET ranga = ?, nr_polisy_nnw = ?, poziom_zaawansowania = ?
                        WHERE nr_uzytkownika = ?
                        """,
                        user.ranga(),
                        new SqlParameterValue(Types.VARCHAR, user.nrPolisyNnw()),
                        user.poziomZaawansowania(),
                        nrUzytkownika);
                if (updated == 0) {
                    jdbc.update("""
                            INSERT INTO Wspinacze
                                (nr_uzytkownika, ranga, nr_polisy_nnw, poziom_zaawansowania)
                            VALUES (?, ?, ?, ?)
                            """,
                            nrUzytkownika,
                            user.ranga(),
                            new SqlParameterValue(Types.VARCHAR, user.nrPolisyNnw()),
                            user.poziomZaawansowania());
                }
            }
            case Uzytkownik.PROFIL_PRZEWODNIK -> {
                jdbc.update("DELETE FROM Wspinacze WHERE nr_uzytkownika = ?", nrUzytkownika);
                Date licencjaDate = Date.valueOf(user.dataWaznosciLicencji());
                int updated = jdbc.update("""
                        UPDATE Przewodnicy
                        SET nr_licencji = ?, data_waznosci_licencji = ?, jezyki_obce = ?
                        WHERE nr_uzytkownika = ?
                        """,
                        user.nrLicencji(),
                        licencjaDate,
                        user.jezykiObce(),
                        nrUzytkownika);
                if (updated == 0) {
                    jdbc.update("""
                            INSERT INTO Przewodnicy
                                (nr_uzytkownika, nr_licencji, data_waznosci_licencji, jezyki_obce)
                            VALUES (?, ?, ?, ?)
                            """,
                            nrUzytkownika,
                            user.nrLicencji(),
                            licencjaDate,
                            user.jezykiObce());
                }
            }
            default -> {
                jdbc.update("DELETE FROM Wspinacze WHERE nr_uzytkownika = ?", nrUzytkownika);
                jdbc.update("DELETE FROM Przewodnicy WHERE nr_uzytkownika = ?", nrUzytkownika);
            }
        }
    }

    private static Uzytkownik mapRow(ResultSet rs, int rowNum) throws SQLException {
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
