package bdbt.model;

import java.time.LocalDate;

/**
 * Data model for a comment from the {@code Komentarze} table.
 *
 * @param id              comment ID mapped from {@code nr_komentarza}
 * @param content         comment text mapped from {@code tresc}
 * @param publicationDate publication date mapped from {@code data_publikacji}
 * @param postId          related post ID mapped from {@code Post_nr_posta}
 * @param authorUsername  username of the comment author, read through the user relation
 */
public record Comment(int id, String content, LocalDate publicationDate,
                      int postId, String authorUsername) {}
