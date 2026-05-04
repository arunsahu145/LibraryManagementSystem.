package db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;

/**
 * Singleton SQLite database manager.
 * Creates tables on first run and provides CRUD helpers.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:" + resolveDatabasePath().toAbsolutePath();
    private static final String IN_MEMORY_DB_URL = "jdbc:sqlite::memory:";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            initializeConnection(DB_URL);
        } catch (Exception e) {
            try {
                initializeConnection(IN_MEMORY_DB_URL);
                System.err.println("Warning: falling back to in-memory database: " + e.getMessage());
            } catch (Exception fallbackError) {
                throw new RuntimeException("Failed to initialize database: " + fallbackError.getMessage(), fallbackError);
            }
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeConnection(String jdbcUrl) throws SQLException {
        connection = DriverManager.getConnection(jdbcUrl);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
            if (!IN_MEMORY_DB_URL.equals(jdbcUrl)) {
                st.execute("PRAGMA temp_store = MEMORY;");
            }
        }
        initSchema();
    }

    private static Path resolveDatabasePath() {
        try {
            Path baseDir = Path.of("data");
            Files.createDirectories(baseDir);
            return baseDir.resolve("library.db");
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare database directory: " + e.getMessage(), e);
        }
    }

    private void initSchema() throws SQLException {
        String books = """
            CREATE TABLE IF NOT EXISTS books (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                author TEXT NOT NULL,
                isbn TEXT UNIQUE,
                category TEXT,
                total_copies INTEGER DEFAULT 1,
                available_copies INTEGER DEFAULT 1,
                added_date TEXT
            );
            """;

        String members = """
            CREATE TABLE IF NOT EXISTS members (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE,
                phone TEXT,
                membership_type TEXT DEFAULT 'Standard',
                status TEXT DEFAULT 'Active',
                join_date TEXT
            );
            """;

        String transactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER,
                member_id INTEGER,
                issue_date TEXT,
                due_date TEXT,
                return_date TEXT,
                fine_amount REAL DEFAULT 0,
                status TEXT DEFAULT 'Issued',
                FOREIGN KEY(book_id) REFERENCES books(id),
                FOREIGN KEY(member_id) REFERENCES members(id)
            );
            """;

        try (Statement st = connection.createStatement()) {
            st.execute(books);
            st.execute(members);
            st.execute(transactions);
        }

        seedSampleData();
    }

    /** Insert sample data only if tables are empty. */
    private void seedSampleData() throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM books")) {
            if (rs.getInt(1) > 0) return;
        }

        String today = LocalDate.now().toString();

        String[] bookInserts = {
            "INSERT INTO books(title,author,isbn,category,total_copies,available_copies,added_date) VALUES('Clean Code','Robert C. Martin','978-0132350884','Technology',3,3,'" + today + "')",
            "INSERT INTO books(title,author,isbn,category,total_copies,available_copies,added_date) VALUES('The Great Gatsby','F. Scott Fitzgerald','978-0743273565','Fiction',2,2,'" + today + "')",
            "INSERT INTO books(title,author,isbn,category,total_copies,available_copies,added_date) VALUES('A Brief History of Time','Stephen Hawking','978-0553380163','Science',2,2,'" + today + "')",
            "INSERT INTO books(title,author,isbn,category,total_copies,available_copies,added_date) VALUES('Sapiens','Yuval Noah Harari','978-0062316097','History',4,4,'" + today + "')",
            "INSERT INTO books(title,author,isbn,category,total_copies,available_copies,added_date) VALUES('Design Patterns','Gang of Four','978-0201633610','Technology',2,2,'" + today + "')",
            "INSERT INTO books(title,author,isbn,category,total_copies,available_copies,added_date) VALUES('Atomic Habits','James Clear','978-0735211292','Non-Fiction',5,5,'" + today + "')",
        };

        String[] memberInserts = {
            "INSERT INTO members(name,email,phone,membership_type,status,join_date) VALUES('Alice Johnson','alice@example.com','9876543210','Premium','Active','" + today + "')",
            "INSERT INTO members(name,email,phone,membership_type,status,join_date) VALUES('Bob Smith','bob@example.com','9123456780','Standard','Active','" + today + "')",
            "INSERT INTO members(name,email,phone,membership_type,status,join_date) VALUES('Carol White','carol@example.com','9988776655','Standard','Active','" + today + "')",
        };

        try (Statement st = connection.createStatement()) {
            for (String sql : bookInserts) st.execute(sql);
            for (String sql : memberInserts) st.execute(sql);
        }
    }
}
