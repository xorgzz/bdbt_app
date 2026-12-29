package bdbt.dao;

import bdbt.model.Post;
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
 * Provides JDBC access to posts and maps database rows to {@link Post} records.
 */
@Repository
public class PostDao {

    private static final RowMapper<Post> POST_ROW_MAPPER = PostDao::mapPost;

    private final JdbcTemplate jdbc;

    public PostDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Post> findAll() {
        return jdbc.query("""
                SELECT p.nr_posta, p.tresc, p.data_publikacji, p.sciezka_zdjecia,
                       u.username
                FROM Posty p
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = p.Uzytkownik_nr_uzytkownika
                ORDER BY p.data_publikacji DESC, p.nr_posta DESC
                """, POST_ROW_MAPPER);
    }

    public Optional<Post> findById(int id) {
        return jdbc.query("""
                SELECT p.nr_posta, p.tresc, p.data_publikacji, p.sciezka_zdjecia,
                       u.username
                FROM Posty p
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = p.Uzytkownik_nr_uzytkownika
                WHERE p.nr_posta = ?
                """, POST_ROW_MAPPER, id).stream().findFirst();
    }

    public List<Post> findByAuthorUsername(String username) {
        return jdbc.query("""
                SELECT p.nr_posta, p.tresc, p.data_publikacji, p.sciezka_zdjecia,
                       u.username
                FROM Posty p
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = p.Uzytkownik_nr_uzytkownika
                WHERE u.username = ?
                ORDER BY p.data_publikacji DESC, p.nr_posta DESC
                """, POST_ROW_MAPPER, username);
    }

    /** Finds a post only when it belongs to the specified author, for ownership checks. */
    public Optional<Post> findByIdAndAutorLogin(int id, String autorLogin) {
        return jdbc.query("""
                SELECT p.nr_posta, p.tresc, p.data_publikacji, p.sciezka_zdjecia,
                       u.username
                FROM Posty p
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = p.Uzytkownik_nr_uzytkownika
                WHERE p.nr_posta = ? AND u.username = ?
                """, POST_ROW_MAPPER, id, autorLogin).stream().findFirst();
    }

    /**
     * Creates a post and associates it with the user identified by username.
     * The publication date is set by Oracle when the row is inserted.
     *
     * @return the number of inserted rows, or zero if the username does not exist
     */
    public int create(String tresc, String sciezkaZdjecia, String autorLogin) {
        return jdbc.update("""
                INSERT INTO Posty
                    (nr_posta, tresc, data_publikacji, sciezka_zdjecia,
                     Uzytkownik_nr_uzytkownika)
                SELECT seq_posty.NEXTVAL, ?, SYSDATE, ?, nr_uzytkownika
                FROM Uzytkownicy
                WHERE username = ?
                """, tresc, new SqlParameterValue(Types.VARCHAR, sciezkaZdjecia), autorLogin);
    }

    /**
     * Updates a post only if it belongs to the specified username.
     *
     * @return the number of updated rows; zero means the post is missing or not owned
     */
    public int updateOwned(int id, String autorLogin, String tresc, String sciezkaZdjecia) {
        return jdbc.update("""
                UPDATE Posty
                SET tresc = ?, sciezka_zdjecia = ?
                WHERE nr_posta = ?
                  AND Uzytkownik_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, tresc, new SqlParameterValue(Types.VARCHAR, sciezkaZdjecia), id, autorLogin);
    }

    /**
     * Deletes a post only if it belongs to the specified username.
     *
     * @return the number of deleted rows; zero means the post is missing or not owned
     */
    @Transactional
    public int deleteOwned(int id, String username) {
        deleteKomentarzeByPostId(id);
        return jdbc.update("""
                DELETE FROM Posty
                WHERE nr_posta = ?
                  AND Uzytkownik_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, id, username);
    }

    /**
     * Deletes a post by ID without checking ownership.
     * Call only after administrator authorization has been verified.
     */
    @Transactional
    public int deleteById(int id) {
        deleteKomentarzeByPostId(id);
        return jdbc.update("DELETE FROM Posty WHERE nr_posta = ?", id);
    }

    private void deleteKomentarzeByPostId(int postId) {
        jdbc.update("DELETE FROM Komentarze WHERE Post_nr_posta = ?", postId);
    }

    private static Post mapPost(ResultSet resultSet, int rowNum) throws SQLException {
        return new Post(
                resultSet.getInt("nr_posta"),
                resultSet.getString("tresc"),
                resultSet.getDate("data_publikacji").toLocalDate(),
                resultSet.getString("sciezka_zdjecia"),
                resultSet.getString("username"));
    }
}
