package lostandfound.model;

public enum ReportType {
	
    LOST, FOUND;

    @Override
    public String toString() {
        return switch (this) {
            case LOST -> "Lost";
            case FOUND -> "Found";
        };
    }
    
}