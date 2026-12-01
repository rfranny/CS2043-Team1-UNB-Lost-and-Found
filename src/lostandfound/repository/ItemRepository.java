package lostandfound.repository;

import java.util.ArrayList;
import java.util.List;

import lostandfound.model.ItemReport;
import lostandfound.model.ReportStatus;

public class ItemRepository {

    private final List<ItemReport> reports;

    public ItemRepository() {
        reports = new ArrayList<>();
    }

    // Save a report
    public void save(ItemReport report) {
        if (report == null) {
            throw new IllegalArgumentException(
                "Report cannot be null"
            );
        }

        for (ItemReport existing : reports) {
            if (existing.getId() == report.getId()) {
                throw new IllegalArgumentException(
                    "Report ID already exists"
                );
            }
        }

        reports.add(report);
    }

    // Get all reports
    public List<ItemReport> findAll() {
        return new ArrayList<>(reports);
    }
    
    public List<ItemReport> findByOwnerId(int ownerId) {
        List<ItemReport> ownedReports = new ArrayList<>();

        for (ItemReport report : reports) {
            if (report.getOwnerId() == ownerId) {
                ownedReports.add(report);
            }
        }

        return ownedReports;
    }

    // Find a report by its ID
    public ItemReport findById(int id) {
        for (ItemReport report : reports) {
            if (report.getId() == id) {
                return report;
            }
        }

        return null;
    }

    // Count reports
    public int count() {
        return reports.size();
    }
    
    public int getNextId() {
        int maxId = 0;

        for (ItemReport report : reports) {
            if (report.getId() > maxId) {
                maxId = report.getId();
            }
        }

        return maxId + 1;
    }
    
    public ItemReport saveNew(ItemReport draft) {
        ItemReport saved = draft.withId(getNextId());
        save(saved);
        return saved;
    }
    
    public boolean updateStatus(int reportId, int ownerId, ReportStatus newStatus) {
        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);

            if (report.getId() == reportId && report.getOwnerId() == ownerId) {
                reports.set(i, report.withStatus(newStatus));
                return true;
            }
        }

        return false;
    }
    
    public boolean updateReport(ItemReport edited, int currentUserId) {
        if (edited.getOwnerId() != currentUserId) {
            return false;
        }

        for (int i = 0; i < reports.size(); i++) {
            ItemReport existing = reports.get(i);

            if (existing.getId() == edited.getId()
                    && existing.getOwnerId() == currentUserId) {
                reports.set(i, edited);
                return true;
            }
        }

        return false;
    }
    
    public boolean deleteReport(int reportId, int currentUserId) {
        return reports.removeIf(report ->
                report.getId() == reportId && report.getOwnerId() == currentUserId);
    }
    
}
