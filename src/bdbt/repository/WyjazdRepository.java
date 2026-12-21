package bdbt.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import bdbt.model.Wyjazd;
import org.springframework.stereotype.Repository;

@Repository
public class WyjazdRepository {
    public List<Wyjazd> findAll() {
        // TODO po podłączeniu bazy: SELECT ... FROM Wyjazdy
        return List.of(new Wyjazd(1, "Wyprawa testowa", "Rysy",
                LocalDate.of(2027, 2, 9), LocalDate.of(2027, 2, 12),
                new BigDecimal("2500")));
    }

    public void zapisz(int nrWyjazdu, String username) {
        // TODO: INSERT INTO Uczestnicy_wyjazdow ...
    }

    public void usun(int nrWyjazdu) {
        // TODO: DELETE FROM Wyjazdy WHERE nr_wyjazdu = ?
    }
}
