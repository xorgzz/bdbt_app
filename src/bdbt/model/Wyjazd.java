package bdbt.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Wyjazd {
    private final int nr;
    private final String nazwa;
    private final String cel;
    private final LocalDate od;
    private final LocalDate doDnia;
    private final BigDecimal cena;

    public Wyjazd(int nr, String nazwa, String cel, LocalDate od, LocalDate doDnia, BigDecimal cena) {
        this.nr = nr;
        this.nazwa = nazwa;
        this.cel = cel;
        this.od = od;
        this.doDnia = doDnia;
        this.cena = cena;
    }

    // Getters
    public int getNr() {
        return nr;
    }

    public String getNazwa() {
        return nazwa;
    }

    public String getCel() {
        return cel;
    }

    public LocalDate getOd() {
        return od;
    }

    public LocalDate getDoDnia() {
        return doDnia;
    }

    public BigDecimal getCena() {
        return cena;
    }
}
