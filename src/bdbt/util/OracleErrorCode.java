package bdbt.util;

import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Set;

/** Extracts Oracle vendor codes from Spring's wrapped JDBC exceptions. */
public final class OracleErrorCode {

    private OracleErrorCode() {}

    public static int from(Throwable exception) {
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<Throwable> pending = new ArrayDeque<>();
        if (exception != null) {
            pending.add(exception);
        }

        while (!pending.isEmpty()) {
            Throwable current = pending.remove();
            if (!visited.add(current)) {
                continue;
            }
            if (current instanceof SQLException sqlException) {
                if (sqlException.getErrorCode() != 0) {
                    return sqlException.getErrorCode();
                }
                if (sqlException.getNextException() != null) {
                    pending.add(sqlException.getNextException());
                }
            }
            if (current.getCause() != null) {
                pending.add(current.getCause());
            }
        }
        return -1;
    }
}
