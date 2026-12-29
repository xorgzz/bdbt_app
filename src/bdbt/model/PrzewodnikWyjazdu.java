package bdbt.model;

import java.time.LocalDate;

public record PrzewodnikWyjazdu(int nrUzytkownika, String imie, String nazwisko,
                                LocalDate dataWaznosciLicencji) {}
