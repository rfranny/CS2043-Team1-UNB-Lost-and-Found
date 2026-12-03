package lostandfound.model;

public enum ReportStatus {
	
    OPEN, CLAIMED, RETURNED;

    @Override
    public String toString() {
        return switch (this) {
            case OPEN -> "Open";
            case CLAIMED -> "Claimed";
            case RETURNED -> "Returned";
        };
    }
    
}