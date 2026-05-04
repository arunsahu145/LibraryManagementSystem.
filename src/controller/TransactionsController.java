package controller;

import db.DatabaseManager;
import model.Transaction;
import model.Book;
import model.Member;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TransactionsController {

    private static final int LOAN_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0;

    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public ObservableList<Transaction> getAllTransactions() {
        ObservableList<Transaction> list = FXCollections.observableArrayList();
        String sql = """
            SELECT t.*, b.title AS book_title, m.name AS member_name
            FROM transactions t
            JOIN books b ON t.book_id = b.id
            JOIN members m ON t.member_id = m.id
            ORDER BY t.id DESC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapTransaction(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public ObservableList<Transaction> getActiveTransactions() {
        ObservableList<Transaction> list = FXCollections.observableArrayList();
        String sql = """
            SELECT t.*, b.title AS book_title, m.name AS member_name
            FROM transactions t
            JOIN books b ON t.book_id = b.id
            JOIN members m ON t.member_id = m.id
            WHERE t.status = 'Issued'
            ORDER BY t.due_date ASC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapTransaction(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public ObservableList<Transaction> getOverdueTransactions() {
        ObservableList<Transaction> list = FXCollections.observableArrayList();
        String today = LocalDate.now().toString();
        String sql = """
            SELECT t.*, b.title AS book_title, m.name AS member_name
            FROM transactions t
            JOIN books b ON t.book_id = b.id
            JOIN members m ON t.member_id = m.id
            WHERE t.status = 'Issued' AND t.due_date < ?
            ORDER BY t.due_date ASC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, today);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapTransaction(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String issueBook(Book book, Member member) {
        if (book.getAvailableCopies() <= 0) return "No available copies of this book.";

        String issueDate = LocalDate.now().toString();
        String dueDate = LocalDate.now().plusDays(LOAN_DAYS).toString();

        try {
            conn.setAutoCommit(false);

            String insertTx = "INSERT INTO transactions(book_id,member_id,issue_date,due_date,status) VALUES(?,?,?,?,'Issued')";
            try (PreparedStatement ps = conn.prepareStatement(insertTx)) {
                ps.setInt(1, book.getId());
                ps.setInt(2, member.getId());
                ps.setString(3, issueDate);
                ps.setString(4, dueDate);
                ps.executeUpdate();
            }

            String updateBook = "UPDATE books SET available_copies = available_copies - 1 WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(updateBook)) {
                ps.setInt(1, book.getId());
                ps.executeUpdate();
            }

            conn.commit();
            return "SUCCESS: Book issued. Due date: " + dueDate;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return "Error: " + e.getMessage();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public String returnBook(Transaction tx) {
        String today = LocalDate.now().toString();
        double fine = 0;

        LocalDate due = LocalDate.parse(tx.getDueDate());
        LocalDate returnDay = LocalDate.now();
        if (returnDay.isAfter(due)) {
            long days = ChronoUnit.DAYS.between(due, returnDay);
            fine = days * FINE_PER_DAY;
        }

        final double finalFine = fine;
        try {
            conn.setAutoCommit(false);

            String updateTx = "UPDATE transactions SET return_date=?, fine_amount=?, status='Returned' WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(updateTx)) {
                ps.setString(1, today);
                ps.setDouble(2, finalFine);
                ps.setInt(3, tx.getId());
                ps.executeUpdate();
            }

            String updateBook = "UPDATE books SET available_copies = available_copies + 1 WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(updateBook)) {
                ps.setInt(1, tx.getBookId());
                ps.executeUpdate();
            }

            conn.commit();
            String msg = "Book returned successfully.";
            if (finalFine > 0) msg += " Fine: ₹" + String.format("%.2f", finalFine);
            return "SUCCESS: " + msg;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return "Error: " + e.getMessage();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public int getActiveLoansCount() {
        try (ResultSet rs = conn.createStatement()
                .executeQuery("SELECT COUNT(*) FROM transactions WHERE status='Issued'")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    public int getOverdueCount() {
        String today = LocalDate.now().toString();
        String sql = "SELECT COUNT(*) FROM transactions WHERE status='Issued' AND due_date < '" + today + "'";
        try (ResultSet rs = conn.createStatement().executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    private Transaction mapTransaction(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getInt("id"),
            rs.getInt("book_id"),
            rs.getInt("member_id"),
            rs.getString("book_title"),
            rs.getString("member_name"),
            rs.getString("issue_date"),
            rs.getString("due_date"),
            rs.getString("return_date"),
            rs.getDouble("fine_amount"),
            rs.getString("status")
        );
    }
}
