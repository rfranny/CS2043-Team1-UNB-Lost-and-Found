package lostandfound.model;

import java.time.LocalDate;

public class ItemReport {

    private final int id;
    private final String name;
    private final String description;
    private final String location;
    private final LocalDate date;
    private final ReportType type;
    private final ItemCategory category;
    private final int ownerId;
    private final ReportStatus status;

    public ItemReport(int id, String name, String description, String location, LocalDate date, ReportType type) {
    	this(id, name, description, location, date, type, ItemCategory.OTHER);
    }

    public ItemReport(int id, String name, String description, String location, LocalDate date, ReportType type, ItemCategory category) {
    	this(id, name, description, location, date, type, category, 0, ReportStatus.OPEN);
    }

    public ItemReport(int id, String name, String description, String location, LocalDate date, ReportType type, ItemCategory category, int ownerId, ReportStatus status) {
    	this.id = id;
    	this.name = name;
    	this.description = description;
    	this.location = location;
    	this.date = date;
    	this.type = type;
    	this.category = category;
    	this.ownerId = ownerId;
    	this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getDate() {
        return date;
    }

    public ReportType getType() {
        return type;
    }
    
    public ItemCategory getCategory() {
        return category;
    }
    
    public int getOwnerId() {
        return ownerId;
    }

    public ReportStatus getStatus() {
        return status;
    }
    
    public ItemReport withId(int assignedId) {
        return new ItemReport(
            assignedId, name, description, location, date,
            type, category, ownerId, status
        );
    }
    
    public ItemReport withStatus(ReportStatus newStatus) {
        return new ItemReport(
            id, name, description, location, date,
            type, category, ownerId, newStatus
        );
    }
    
}
