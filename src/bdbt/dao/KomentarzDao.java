package bdbt.dao;

import bdbt.model.Komentarz;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * Provides JDBC access to comments and maps database rows to {@link Komentarz} records.
 */
@Repository
public class KomentarzDao {

    private static final RowMapper<Komentarz> KOMENTARZ_ROW_MAPPER = KomentarzDao::mapKomentarz;

    private final JdbcTemplate jdbc;

    public KomentarzDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Komentarz> findByPostId(int postId) {
        return jdbc.query("""
                SELECT c.nr_komentarza, c.tresc, c.data_publikacji, c.Post_nr_posta,
                       u.username
                FROM Komentarze c
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = c.Uzytkownicy_nr_uzytkownika
                WHERE c.Post_nr_posta = ?
                ORDER BY c.data_publikacji, c.nr_komentarza
                """, KOMENTARZ_ROW_MAPPER, postId);
    }

    /** Finds a comment only when it belongs to the specified author, for ownership checks. */
    public Optional<Komentarz> findByIdAndAutorLogin(int id, String autorLogin) {
        return jdbc.query("""
                SELECT c.nr_komentarza, c.tresc, c.data_publikacji, c.Post_nr_posta,
                       u.username
                FROM Komentarze c
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = c.Uzytkownicy_nr_uzytkownika
                WHERE c.nr_komentarza = ? AND u.username = ?
                """, KOMENTARZ_ROW_MAPPER, id, autorLogin).stream().findFirst();
    }

    /**
     * Creates a comment for an existing post and the user identified by username.
     * The publication date is set by Oracle when the row is inserted.
     *
     * @return the number of inserted rows, or zero if the post or username is missing
     */
    public int create(int postId, String tresc, String autorLogin) {
        return jdbc.update("""
                INSERT INTO Komentarze
                    (nr_komentarza, tresc, data_publikacji, Post_nr_posta,
                     Uzytkownicy_nr_uzytkownika)
                SELECT seq_komentarze.NEXTVAL, ?, SYSDATE, p.nr_posta, u.nr_uzytkownika
                FROM Posty p
                CROSS JOIN Uzytkownicy u
                WHERE p.nr_posta = ? AND u.username = ?
                """, tresc, postId, autorLogin);
    }

    /**
     * Updates a comment only if it belongs to the specified username.
     *
     * @return the number of updated rows; zero means the comment is missing or not owned
     */
    public int updateOwned(int id, String autorLogin, String tresc) {
        return jdbc.update("""
                UPDATE Komentarze
                SET tresc = ?
                WHERE nr_komentarza = ?
                  AND Uzytkownicy_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, tresc, id, autorLogin);
    }

    /**
     * Deletes a comment only if it belongs to the specified username.
     *
     * @return the number of deleted rows; zero means the comment is missing or not owned
     */
    public int deleteOwned(int id, String autorLogin) {
        return jdbc.update("""
                DELETE FROM Komentarze
                WHERE nr_komentarza = ?
                  AND Uzytkownicy_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, id, autorLogin);
    }

    /**
     * Deletes a comment by ID without checking ownership.
     * Call only after administrator authorization has been verified.
     */
    public int deleteById(int id) {
        return jdbc.update("DELETE FROM Komentarze WHERE nr_komentarza = ?", id);
    }

    private static Komentarz mapKomentarz(ResultSet resultSet, int rowNum) throws SQLException {
        return new Komentarz(
                resultSet.getInt("nr_komentarza"),
                resultSet.getString("tresc"),
                resultSet.getDate("data_publikacji").toLocalDate(),
                resultSet.getInt("Post_nr_posta"),
                resultSet.getString("username"));
    }
}
