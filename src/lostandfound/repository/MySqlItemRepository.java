package lostandfound.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import lostandfound.model.ItemCategory;
import lostandfound.model.ItemReport;
import lostandfound.model.ReportStatus;
import lostandfound.model.ReportType;

public class MySqlItemRepository extends ItemRepository {

    private static final String SELECT_REPORTS =
            "SELECT id, owner_id, name, description, location, report_date, "
          + "report_type, category, status FROM reports";

    @Override
    public ItemReport saveNew(ItemReport draft) {
        String sql = "INSERT INTO reports "
                   + "(owner_id, name, description, location, report_date, "
                   + "report_type, category, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = MySqlUserRepository.connect();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, draft.getOwnerId());
            statement.setString(2, draft.getName());
            statement.setString(3, draft.getDescription());
            statement.setString(4, draft.getLocation());
            statement.setDate(5, Date.valueOf(draft.getDate()));
            statement.setString(6, draft.getType().name());
            statement.setString(7, draft.getCategory().name());
            statement.setString(8, draft.getStatus().name());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return draft.withId(keys.getInt(1));
                }
                throw new SQLException("MySQL did not return a report ID.");
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save the report.", ex);
        }
    }

    @Override
    public List<ItemReport> findAll() {
        List<ItemReport> reports = new ArrayList<>();
        String sql = SELECT_REPORTS + " ORDER BY id";

        try (Connection connection = MySqlUserRepository.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                reports.add(readReport(result));
            }
            return reports;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load reports.", ex);
        }
    }
    
    @Override
    public List<ItemReport> findByOwnerId(int ownerId) {
        String sql = SELECT_REPORTS + " WHERE owner_id = ? ORDER BY id";
        List<ItemReport> reports = new ArrayList<>();

        try (Connection connection = MySqlUserRepository.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    reports.add(readReport(result));
                }
            }

            return reports;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load this user's reports.", ex);
        }
    }

    @Override
    public ItemReport findById(int id) {
        String sql = SELECT_REPORTS + " WHERE id = ?";

        try (Connection connection = MySqlUserRepository.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readReport(result) : null;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load report " + id, ex);
        }
    }

    private ItemReport readReport(ResultSet result) throws SQLException {
        return new ItemReport(
                result.getInt("id"),
                result.getString("name"),
                result.getString("description"),
                result.getString("location"),
                result.getDate("report_date").toLocalDate(),
                ReportType.valueOf(result.getString("report_type")),
                ItemCategory.valueOf(result.getString("category")),
                result.getInt("owner_id"),
                ReportStatus.valueOf(result.getString("status"))
        );
    }
    
    @Override
    public boolean updateStatus(int reportId, int ownerId, ReportStatus newStatus) {
        String sql = "UPDATE reports SET status = ? WHERE id = ? AND owner_id = ?";

        try (Connection connection = MySqlUserRepository.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newStatus.name());
            statement.setInt(2, reportId);
            statement.setInt(3, ownerId);

            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update the report status.", ex);
        }
    }
    
    @Override
    public boolean updateReport(ItemReport edited, int currentUserId) {
        if (edited.getOwnerId() != currentUserId) {
            return false;
        }

        String sql = "UPDATE reports SET name = ?, description = ?, location = ?, "
                   + "report_date = ?, report_type = ?, category = ?, status = ? "
                   + "WHERE id = ? AND owner_id = ?";

        try (Connection connection = MySqlUserRepository.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, edited.getName());
            statement.setString(2, edited.getDescription());
            statement.setString(3, edited.getLocation());
            statement.setDate(4, Date.valueOf(edited.getDate()));
            statement.setString(5, edited.getType().name());
            statement.setString(6, edited.getCategory().name());
            statement.setString(7, edited.getStatus().name());
            statement.setInt(8, edited.getId());
            statement.setInt(9, currentUserId);

            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save changes to the report.", ex);
        }
    }
    
    @Override
    public boolean deleteReport(int reportId, int currentUserId) {
        String sql = "DELETE FROM reports WHERE id = ? AND owner_id = ?";

        try (Connection connection = MySqlUserRepository.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reportId);
            statement.setInt(2, currentUserId);
            return statement.executeUpdate() == 1;

        } catch (SQLException ex) {
            throw new IllegalStateException("Could not delete the report.", ex);
        }
    }
    
}