package model;

import javafx.beans.property.*;

public class Transaction {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty bookId = new SimpleIntegerProperty();
    private final IntegerProperty memberId = new SimpleIntegerProperty();
    private final StringProperty bookTitle = new SimpleStringProperty();
    private final StringProperty memberName = new SimpleStringProperty();
    private final StringProperty issueDate = new SimpleStringProperty();
    private final StringProperty dueDate = new SimpleStringProperty();
    private final StringProperty returnDate = new SimpleStringProperty();
    private final DoubleProperty fineAmount = new SimpleDoubleProperty();
    private final StringProperty status = new SimpleStringProperty();

    public Transaction() {}

    public Transaction(int id, int bookId, int memberId,
                       String bookTitle, String memberName,
                       String issueDate, String dueDate,
                       String returnDate, double fineAmount, String status) {
        setId(id);
        setBookId(bookId);
        setMemberId(memberId);
        setBookTitle(bookTitle);
        setMemberName(memberName);
        setIssueDate(issueDate);
        setDueDate(dueDate);
        setReturnDate(returnDate);
        setFineAmount(fineAmount);
        setStatus(status);
    }

    // --- id ---
    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    // --- bookId ---
    public int getBookId() { return bookId.get(); }
    public void setBookId(int v) { bookId.set(v); }
    public IntegerProperty bookIdProperty() { return bookId; }

    // --- memberId ---
    public int getMemberId() { return memberId.get(); }
    public void setMemberId(int v) { memberId.set(v); }
    public IntegerProperty memberIdProperty() { return memberId; }

    // --- bookTitle ---
    public String getBookTitle() { return bookTitle.get(); }
    public void setBookTitle(String v) { bookTitle.set(v); }
    public StringProperty bookTitleProperty() { return bookTitle; }

    // --- memberName ---
    public String getMemberName() { return memberName.get(); }
    public void setMemberName(String v) { memberName.set(v); }
    public StringProperty memberNameProperty() { return memberName; }

    // --- issueDate ---
    public String getIssueDate() { return issueDate.get(); }
    public void setIssueDate(String v) { issueDate.set(v); }
    public StringProperty issueDateProperty() { return issueDate; }

    // --- dueDate ---
    public String getDueDate() { return dueDate.get(); }
    public void setDueDate(String v) { dueDate.set(v); }
    public StringProperty dueDateProperty() { return dueDate; }

    // --- returnDate ---
    public String getReturnDate() { return returnDate.get(); }
    public void setReturnDate(String v) { returnDate.set(v); }
    public StringProperty returnDateProperty() { return returnDate; }

    // --- fineAmount ---
    public double getFineAmount() { return fineAmount.get(); }
    public void setFineAmount(double v) { fineAmount.set(v); }
    public DoubleProperty fineAmountProperty() { return fineAmount; }

    // --- status ---
    public String getStatus() { return status.get(); }
    public void setStatus(String v) { status.set(v); }
    public StringProperty statusProperty() { return status; }
}
