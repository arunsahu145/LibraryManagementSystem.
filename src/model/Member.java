package model;

import javafx.beans.property.*;

public class Member {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty membershipType = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();
    private final StringProperty joinDate = new SimpleStringProperty();

    public Member() {}

    public Member(int id, String name, String email, String phone,
                  String membershipType, String status, String joinDate) {
        setId(id);
        setName(name);
        setEmail(email);
        setPhone(phone);
        setMembershipType(membershipType);
        setStatus(status);
        setJoinDate(joinDate);
    }

    // --- id ---
    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    // --- name ---
    public String getName() { return name.get(); }
    public void setName(String v) { name.set(v); }
    public StringProperty nameProperty() { return name; }

    // --- email ---
    public String getEmail() { return email.get(); }
    public void setEmail(String v) { email.set(v); }
    public StringProperty emailProperty() { return email; }

    // --- phone ---
    public String getPhone() { return phone.get(); }
    public void setPhone(String v) { phone.set(v); }
    public StringProperty phoneProperty() { return phone; }

    // --- membershipType ---
    public String getMembershipType() { return membershipType.get(); }
    public void setMembershipType(String v) { membershipType.set(v); }
    public StringProperty membershipTypeProperty() { return membershipType; }

    // --- status ---
    public String getStatus() { return status.get(); }
    public void setStatus(String v) { status.set(v); }
    public StringProperty statusProperty() { return status; }

    // --- joinDate ---
    public String getJoinDate() { return joinDate.get(); }
    public void setJoinDate(String v) { joinDate.set(v); }
    public StringProperty joinDateProperty() { return joinDate; }

    @Override
    public String toString() { return getName() + " <" + getEmail() + ">"; }
}
