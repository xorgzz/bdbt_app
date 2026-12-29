package bdbt.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Wyjazd(int nr, String nazwa, String cel,
                     LocalDate od, LocalDate doDnia, BigDecimal cena,
                     String opis, String poziomTrudnosci,
                     Integer nrPrzewodnika, String przewodnik,
                     int nrTransportu, String transport) {}
