package bdbt.model;

import java.time.LocalDate;

/**
 * Data model for a post from the {@code Posty} table.
 *
 * @param id            post ID mapped from {@code nr_posta}
 * @param content       post text mapped from {@code tresc}
 * @param publicationDate publication date mapped from {@code data_publikacji}
 * @param imagePath     optional image path mapped from {@code sciezka_zdjecia}
 * @param authorUsername username of the post author, read through the user relation
 */
public record Post(int id, String content, LocalDate publicationDate,
                   String imagePath, String authorUsername) {}
