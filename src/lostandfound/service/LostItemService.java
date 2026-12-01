package lostandfound.service;

import java.time.LocalDate;

import lostandfound.model.ItemReport;
import lostandfound.model.ItemCategory;
import lostandfound.model.ReportType;
import lostandfound.repository.ItemRepository;
import java.util.function.IntSupplier;
import lostandfound.model.ReportStatus;

public class LostItemService {

    private final ItemRepository repository;
    private final IntSupplier currentUserId;

    public LostItemService(ItemRepository repository) {
        this(repository, () -> 0);
    }

    public LostItemService(ItemRepository repository, IntSupplier currentUserId) {
        if (repository == null || currentUserId == null) {
            throw new IllegalArgumentException("Repository and user ID supplier are required");
        }

        this.repository = repository;
        this.currentUserId = currentUserId;
    }

    public ItemReport reportLostItem(
            String name,
            String description,
            String location,
            LocalDate date) {
        return reportLostItem(name, description, location, date, ItemCategory.OTHER);
    }

    public ItemReport reportLostItem(
            String name,
            String description,
            String location,
            LocalDate date,
            ItemCategory category) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required");
        }

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }

        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }

        

        ItemReport report = new ItemReport(
            0,
            name.trim(),
            description == null ? "" : description.trim(),
            location.trim(),
            date,
            ReportType.LOST,
            category,
            currentUserId.getAsInt(),
            ReportStatus.OPEN
        );

        return repository.saveNew(report);
        
    }
    
}
