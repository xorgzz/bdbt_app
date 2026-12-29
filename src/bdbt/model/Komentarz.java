package bdbt.model;

import java.time.LocalDate;

/**
 * Data model for a comment from the {@code Komentarze} table.
 *
 * @param id            comment ID mapped from {@code nr_komentarza}
 * @param tresc         comment text mapped from {@code tresc}
 * @param dataPublikacji publication date mapped from {@code data_publikacji}
 * @param postId        related post ID mapped from {@code Post_nr_posta}
 * @param autorLogin    login of the comment author, read through the user relation
 */
public record Komentarz(int id, String tresc, LocalDate dataPublikacji,
                        int postId, String autorLogin) {}
