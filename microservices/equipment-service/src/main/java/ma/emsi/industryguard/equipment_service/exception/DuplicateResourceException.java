package ma.emsi.industryguard.equipment_service.exception;

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public static DuplicateResourceException of(String resource, String field, Object value) {
        return new DuplicateResourceException(resource + " déjà existant avec " + field + " = " + value);
    }
}
