package bdbt.model;

import java.time.LocalDate;

/**
 * Data model for a post from the {@code Posty} table.
 *
 * @param id             post ID mapped from {@code nr_posta}
 * @param tresc          post text mapped from {@code tresc}
 * @param dataPublikacji publication date mapped from {@code data_publikacji}
 * @param sciezkaZdjecia optional image path mapped from {@code sciezka_zdjecia}
 * @param autorLogin     login of the post author, read through the user relation
 */
public record Post(int id, String tresc, LocalDate dataPublikacji,
                   String sciezkaZdjecia, String autorLogin) {}
