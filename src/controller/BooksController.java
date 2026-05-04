package controller;

import db.DatabaseManager;
import model.Book;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;

public class BooksController {

    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public ObservableList<Book> getAllBooks() {
        ObservableList<Book> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM books ORDER BY title";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapBook(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public ObservableList<Book> searchBooks(String query) {
        ObservableList<Book> list = FXCollections.observableArrayList();
        String q = "%" + query.toLowerCase() + "%";
        String sql = "SELECT * FROM books WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ? OR LOWER(isbn) LIKE ? OR LOWER(category) LIKE ? ORDER BY title";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapBook(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addBook(Book book) {
        String sql = "INSERT INTO books(title,author,isbn,category,total_copies,available_copies,added_date) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getCategory());
            ps.setInt(5, book.getTotalCopies());
            ps.setInt(6, book.getTotalCopies());
            ps.setString(7, LocalDate.now().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateBook(Book book) {
        String sql = "UPDATE books SET title=?,author=?,isbn=?,category=?,total_copies=?,available_copies=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getCategory());
            ps.setInt(5, book.getTotalCopies());
            ps.setInt(6, book.getAvailableCopies());
            ps.setInt(7, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int deleteBooks(Iterable<Book> books) {
        int deletedCount = 0;
        for (Book book : books) {
            if (book != null && deleteBook(book.getId())) {
                deletedCount++;
            }
        }
        return deletedCount;
    }

    public int getTotalBooks() {
        try (ResultSet rs = conn.createStatement()
                .executeQuery("SELECT COUNT(*) FROM books")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    public int getAvailableBooks() {
        try (ResultSet rs = conn.createStatement()
                .executeQuery("SELECT SUM(available_copies) FROM books")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    private Book mapBook(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("isbn"),
            rs.getString("category"),
            rs.getInt("total_copies"),
            rs.getInt("available_copies"),
            rs.getString("added_date")
        );
    }
}
