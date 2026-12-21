package bdbt.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import bdbt.model.Wyjazd;
import org.springframework.stereotype.Repository;

/**
 * Tymczasowo przechowuje wyjazdy i zapisy uczestników w pamięci aplikacji.
 * Metody synchronizowane chronią wspólne kolekcje przed równoczesnymi zmianami.
 */
@Repository
public class WyjazdRepository {
    public enum WynikZapisu {
        ZAPISANO,
        JUZ_ZAPISANY,
        BRAK_WYJAZDU
    }

    private record Zapis(int nrWyjazdu, String username) {}

    private final List<Wyjazd> dane = new ArrayList<>(List.of(
            new Wyjazd(1, "Wyprawa testowa", "Rysy",
                LocalDate.of(2027, 2, 9), LocalDate.of(2027, 2, 12),
                new BigDecimal("2500"))));
    private final Set<Zapis> uczestnicy = new HashSet<>();
    private int nastepnyNr = 2;

    /** Zwraca niemodyfikowalną kopię wszystkich wyjazdów. */
    public synchronized List<Wyjazd> findAll() {
        return List.copyOf(dane);
    }

    /** Wyszukuje wyjazd o podanym numerze. */
    public synchronized Optional<Wyjazd> findByNr(int nr) {
        return dane.stream().filter(w -> w.nr() == nr).findFirst();
    }

    /** Dodaje wyjazd z kolejnym wolnym numerem. */
    public synchronized void dodaj(String nazwa, String cel, LocalDate od,
                                   LocalDate doDnia, BigDecimal cena) {
        dane.add(new Wyjazd(nastepnyNr++, nazwa, cel, od, doDnia, cena));
    }

    /**
     * Zastępuje dane wyjazdu o podanym numerze.
     *
     * @return {@code true}, jeśli wyjazd istnieje i został zaktualizowany
     */
    public synchronized boolean aktualizuj(int nr, String nazwa, String cel,
                                           LocalDate od, LocalDate doDnia, BigDecimal cena) {
        for (int i = 0; i < dane.size(); i++) {
            if (dane.get(i).nr() == nr) {
                dane.set(i, new Wyjazd(nr, nazwa, cel, od, doDnia, cena));
                return true;
            }
        }
        return false;
    }

    /** Zapisuje użytkownika na istniejący wyjazd, nie tworząc duplikatów. */
    public synchronized WynikZapisu zapisz(int nrWyjazdu, String username) {
        if (dane.stream().noneMatch(w -> w.nr() == nrWyjazdu)) {
            return WynikZapisu.BRAK_WYJAZDU;
        }
        return uczestnicy.add(new Zapis(nrWyjazdu, username))
                ? WynikZapisu.ZAPISANO
                : WynikZapisu.JUZ_ZAPISANY;
    }

    /** Usuwa wyjazd oraz wszystkie powiązane z nim zapisy uczestników. */
    public synchronized void usun(int nrWyjazdu) {
        dane.removeIf(w -> w.nr() == nrWyjazdu);
        uczestnicy.removeIf(z -> z.nrWyjazdu() == nrWyjazdu);
    }
}
