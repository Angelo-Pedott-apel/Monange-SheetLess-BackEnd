package monange.budget.domain.exception.ioImport;

public class ImportRowException extends ImportException {
    private final int rowNumber;
    public ImportRowException(int rowNumber, String message) {
        super(message);
        this.rowNumber = rowNumber;
    }
    public int getRowNumber() { return rowNumber; }
}

