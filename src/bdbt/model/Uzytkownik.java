package bdbt.model;

import java.time.LocalDate;

/**
 * Data model for a user from {@code Uzytkownicy} together with optional
 * subtype details from {@code Wspinacze} or {@code Przewodnicy}.
 */
public record Uzytkownik(
        int nrUzytkownika,
        String username,
        String email,
        String nrTelefonu,
        String imie,
        String nazwisko,
        String plec,
        String rola,
        String typProfilu,
        String ranga,
        String nrPolisyNnw,
        String poziomZaawansowania,
        String nrLicencji,
        LocalDate dataWaznosciLicencji,
        String jezykiObce
) {
    public static final String PROFIL_BRAK = "BRAK";
    public static final String PROFIL_WSPINACZ = "WSPINACZ";
    public static final String PROFIL_PRZEWODNIK = "PRZEWODNIK";
}
