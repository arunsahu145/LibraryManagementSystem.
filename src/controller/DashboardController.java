package controller;

import db.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;


public class DashboardController {

    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public int getTotalBooks() {
        return querySingleInt("SELECT COUNT(*) FROM books");
    }

    public int getTotalMembers() {
        return querySingleInt("SELECT COUNT(*) FROM members");
    }

    public int getActiveLoans() {
        return querySingleInt("SELECT COUNT(*) FROM transactions WHERE status='Issued'");
    }

    public int getOverdueCount() {
        String today = LocalDate.now().toString();
        return querySingleInt("SELECT COUNT(*) FROM transactions WHERE status='Issued' AND due_date < '" + today + "'");
    }

    /** Returns last 5 transactions with book/member names. */
    public java.util.List<String[]> getRecentTransactions() {
        java.util.List<String[]> list = new java.util.ArrayList<>();
        String sql = """
            SELECT t.status, b.title, m.name, t.issue_date, t.due_date, t.return_date, t.fine_amount
            FROM transactions t
            JOIN books b ON t.book_id = b.id
            JOIN members m ON t.member_id = m.id
            ORDER BY t.id DESC LIMIT 8
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("status"),
                    rs.getString("title"),
                    rs.getString("name"),
                    rs.getString("issue_date"),
                    rs.getString("due_date"),
                    rs.getString("return_date"),
                    String.format("%.2f", rs.getDouble("fine_amount"))
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Returns overdue items: {book title, member, due date}. */
    public java.util.List<String[]> getOverdueItems() {
        java.util.List<String[]> list = new java.util.ArrayList<>();
        String today = LocalDate.now().toString();
        String sql = """
            SELECT b.title, m.name, t.due_date
            FROM transactions t
            JOIN books b ON t.book_id = b.id
            JOIN members m ON t.member_id = m.id
            WHERE t.status='Issued' AND t.due_date < ?
            ORDER BY t.due_date ASC LIMIT 5
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, today);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        rs.getString("title"),
                        rs.getString("name"),
                        rs.getString("due_date")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private int querySingleInt(String sql) {
        try (ResultSet rs = conn.createStatement().executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }
}
