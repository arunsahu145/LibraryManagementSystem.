package controller;

import db.DatabaseManager;
import model.Member;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;

public class MembersController {

    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public ObservableList<Member> getAllMembers() {
        ObservableList<Member> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM members ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapMember(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public ObservableList<Member> searchMembers(String query) {
        ObservableList<Member> list = FXCollections.observableArrayList();
        String q = "%" + query.toLowerCase() + "%";
        String sql = "SELECT * FROM members WHERE LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(phone) LIKE ? ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) ps.setString(i, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapMember(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addMember(Member member) {
        String sql = "INSERT INTO members(name,email,phone,membership_type,status,join_date) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPhone());
            ps.setString(4, member.getMembershipType());
            ps.setString(5, member.getStatus());
            ps.setString(6, LocalDate.now().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateMember(Member member) {
        String sql = "UPDATE members SET name=?,email=?,phone=?,membership_type=?,status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPhone());
            ps.setString(4, member.getMembershipType());
            ps.setString(5, member.getStatus());
            ps.setInt(6, member.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteMember(int id) {
        String sql = "DELETE FROM members WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int deleteMembers(Iterable<Member> members) {
        int deletedCount = 0;
        for (Member member : members) {
            if (member != null && deleteMember(member.getId())) {
                deletedCount++;
            }
        }
        return deletedCount;
    }

    public int getTotalMembers() {
        try (ResultSet rs = conn.createStatement()
                .executeQuery("SELECT COUNT(*) FROM members")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    public int getActiveMembers() {
        try (ResultSet rs = conn.createStatement()
                .executeQuery("SELECT COUNT(*) FROM members WHERE status='Active'")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    private Member mapMember(ResultSet rs) throws SQLException {
        return new Member(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("membership_type"),
            rs.getString("status"),
            rs.getString("join_date")
        );
    }
}
