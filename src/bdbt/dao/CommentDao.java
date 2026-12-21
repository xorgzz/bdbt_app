package bdbt.dao;

import bdbt.model.Comment;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * Provides JDBC access to comments and maps database rows to {@link Comment} records.
 */
@Repository
public class CommentDao {

    private static final RowMapper<Comment> COMMENT_ROW_MAPPER = CommentDao::mapComment;

    private final JdbcTemplate jdbc;

    /** Creates the DAO with the application's JDBC helper. */
    public CommentDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Returns the comments for a post in publication order with author usernames. */
    public List<Comment> findByPostId(int postId) {
        return jdbc.query("""
                SELECT c.nr_komentarza, c.tresc, c.data_publikacji, c.Post_nr_posta,
                       u.username
                FROM Komentarze c
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = c.Uzytkownicy_nr_uzytkownika
                WHERE c.Post_nr_posta = ?
                ORDER BY c.data_publikacji, c.nr_komentarza
                """, COMMENT_ROW_MAPPER, postId);
    }

    /** Finds a comment only when it belongs to the specified author. */
    public Optional<Comment> findByIdAndAuthorUsername(int id, String username) {
        return jdbc.query("""
                SELECT c.nr_komentarza, c.tresc, c.data_publikacji, c.Post_nr_posta,
                       u.username
                FROM Komentarze c
                JOIN Uzytkownicy u
                  ON u.nr_uzytkownika = c.Uzytkownicy_nr_uzytkownika
                WHERE c.nr_komentarza = ? AND u.username = ?
                """, COMMENT_ROW_MAPPER, id, username).stream().findFirst();
    }

    /**
     * Creates a comment for an existing post and the user identified by username.
     * The publication date is set by Oracle when the row is inserted.
     *
     * @return the number of inserted rows, or zero if the post or username is missing
     */
    public int create(int postId, String content, String authorUsername) {
        return jdbc.update("""
                INSERT INTO Komentarze
                    (nr_komentarza, tresc, data_publikacji, Post_nr_posta,
                     Uzytkownicy_nr_uzytkownika)
                SELECT seq_komentarze.NEXTVAL, ?, SYSDATE, p.nr_posta, u.nr_uzytkownika
                FROM Posty p
                CROSS JOIN Uzytkownicy u
                WHERE p.nr_posta = ? AND u.username = ?
                """, content, postId, authorUsername);
    }

    /**
     * Updates a comment only if it belongs to the specified username.
     *
     * @return the number of updated rows; zero means the comment is missing or not owned
     */
    public int updateOwned(int id, String username, String content) {
        return jdbc.update("""
                UPDATE Komentarze
                SET tresc = ?
                WHERE nr_komentarza = ?
                  AND Uzytkownicy_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, content, id, username);
    }

    /**
     * Deletes a comment only if it belongs to the specified username.
     *
     * @return the number of deleted rows; zero means the comment is missing or not owned
     */
    public int deleteOwned(int id, String username) {
        return jdbc.update("""
                DELETE FROM Komentarze
                WHERE nr_komentarza = ?
                  AND Uzytkownicy_nr_uzytkownika = (
                      SELECT nr_uzytkownika FROM Uzytkownicy WHERE username = ?
                  )
                """, id, username);
    }

    /**
     * Deletes a comment by ID without checking ownership.
     * Call only after administrator authorization has been verified.
     */
    public int deleteById(int id) {
        return jdbc.update("DELETE FROM Komentarze WHERE nr_komentarza = ?", id);
    }

    /** Converts a database row, including its post ID and joined username, into a comment model. */
    private static Comment mapComment(ResultSet resultSet, int rowNum) throws SQLException {
        return new Comment(
                resultSet.getInt("nr_komentarza"),
                resultSet.getString("tresc"),
                resultSet.getDate("data_publikacji").toLocalDate(),
                resultSet.getInt("Post_nr_posta"),
                resultSet.getString("username"));
    }
}
