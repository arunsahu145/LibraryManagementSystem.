package model;

import javafx.beans.property.*;

public class Book {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty title = new SimpleStringProperty();
    private final StringProperty author = new SimpleStringProperty();
    private final StringProperty isbn = new SimpleStringProperty();
    private final StringProperty category = new SimpleStringProperty();
    private final IntegerProperty totalCopies = new SimpleIntegerProperty();
    private final IntegerProperty availableCopies = new SimpleIntegerProperty();
    private final StringProperty addedDate = new SimpleStringProperty();

    public Book() {}

    public Book(int id, String title, String author, String isbn,
                String category, int totalCopies, int availableCopies, String addedDate) {
        setId(id);
        setTitle(title);
        setAuthor(author);
        setIsbn(isbn);
        setCategory(category);
        setTotalCopies(totalCopies);
        setAvailableCopies(availableCopies);
        setAddedDate(addedDate);
    }

    // --- id ---
    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    // --- title ---
    public String getTitle() { return title.get(); }
    public void setTitle(String v) { title.set(v); }
    public StringProperty titleProperty() { return title; }

    // --- author ---
    public String getAuthor() { return author.get(); }
    public void setAuthor(String v) { author.set(v); }
    public StringProperty authorProperty() { return author; }

    // --- isbn ---
    public String getIsbn() { return isbn.get(); }
    public void setIsbn(String v) { isbn.set(v); }
    public StringProperty isbnProperty() { return isbn; }

    // --- category ---
    public String getCategory() { return category.get(); }
    public void setCategory(String v) { category.set(v); }
    public StringProperty categoryProperty() { return category; }

    // --- totalCopies ---
    public int getTotalCopies() { return totalCopies.get(); }
    public void setTotalCopies(int v) { totalCopies.set(v); }
    public IntegerProperty totalCopiesProperty() { return totalCopies; }

    // --- availableCopies ---
    public int getAvailableCopies() { return availableCopies.get(); }
    public void setAvailableCopies(int v) { availableCopies.set(v); }
    public IntegerProperty availableCopiesProperty() { return availableCopies; }

    // --- addedDate ---
    public String getAddedDate() { return addedDate.get(); }
    public void setAddedDate(String v) { addedDate.set(v); }
    public StringProperty addedDateProperty() { return addedDate; }

    @Override
    public String toString() { return getTitle() + " by " + getAuthor(); }
}
