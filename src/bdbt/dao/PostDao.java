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

    /** Creates the DAO with the application's JDBC helper. */
    public PostDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Returns all posts, newest first, together with each author's username. */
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

    /** Finds a post by its ID, including its author's username. */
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

    /** Returns posts authored by the specified username, newest first. */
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

    /** Finds a post only when it belongs to the specified author. */
    public Optional<Post> findByIdAndAuthorUsername(int id, String username) {
        return jdbc.query("""
                SELECT p.nr_posta, p.tresc, p.data_publikacji, p.sciezka_zdjecia,
                       u.username
                FROM Posty p
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = p.Uzytkownik_nr_uzytkownika
                WHERE p.nr_posta = ? AND u.username = ?
                """, POST_ROW_MAPPER, id, username).stream().findFirst();
    }

    /**
     * Creates a post and associates it with the user identified by username.
     * The publication date is set by Oracle when the row is inserted.
     *
     * @return the number of inserted rows, or zero if the username does not exist
     */
    public int create(String content, String imagePath, String authorUsername) {
        return jdbc.update("""
                INSERT INTO Posty
                    (nr_posta, tresc, data_publikacji, sciezka_zdjecia,
                     Uzytkownik_nr_uzytkownika)
                SELECT seq_posty.NEXTVAL, ?, SYSDATE, ?, nr_uzytkownika
                FROM Uzytkownicy
                WHERE username = ?
                """, content, new SqlParameterValue(Types.VARCHAR, imagePath), authorUsername);
    }

    /**
     * Updates a post only if it belongs to the specified username.
     *
     * @return the number of updated rows; zero means the post is missing or not owned
     */
    public int updateOwned(int id, String username, String content, String imagePath) {
        return jdbc.update("""
                UPDATE Posty
                SET tresc = ?, sciezka_zdjecia = ?
                WHERE nr_posta = ?
                  AND Uzytkownik_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, content, new SqlParameterValue(Types.VARCHAR, imagePath), id, username);
    }

    /**
     * Deletes a post only if it belongs to the specified username.
     *
     * @return the number of deleted rows; zero means the post is missing or not owned
     */
    @Transactional
    public int deleteOwned(int id, String username) {
        deleteCommentsByPostId(id);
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
        deleteCommentsByPostId(id);
        return jdbc.update("DELETE FROM Posty WHERE nr_posta = ?", id);
    }

    private void deleteCommentsByPostId(int postId) {
        jdbc.update("DELETE FROM Komentarze WHERE Post_nr_posta = ?", postId);
    }

    /** Converts a database row, including the joined username, into a post model. */
    private static Post mapPost(ResultSet resultSet, int rowNum) throws SQLException {
        return new Post(
                resultSet.getInt("nr_posta"),
                resultSet.getString("tresc"),
                resultSet.getDate("data_publikacji").toLocalDate(),
                resultSet.getString("sciezka_zdjecia"),
                resultSet.getString("username"));
    }
}
