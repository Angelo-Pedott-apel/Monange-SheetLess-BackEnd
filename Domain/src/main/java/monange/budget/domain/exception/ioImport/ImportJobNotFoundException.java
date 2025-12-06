package monange.budget.domain.exception.ioImport;

import java.util.UUID;
public class ImportJobNotFoundException extends ImportException {
    public ImportJobNotFoundException(UUID id) {
        super("Import job not found: " + id);
    }
}
