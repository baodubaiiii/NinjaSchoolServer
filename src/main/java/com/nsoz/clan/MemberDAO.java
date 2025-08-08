package com.nsoz.clan;

import com.nsoz.api.Dao;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.server.LeakAwareConnection;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MemberDAO implements Dao<Member> {

    private Clan clan;
    private List<Member> members = new ArrayList<>();

    public MemberDAO(Clan clan) {
        this.clan = clan;
    }

    public void load() {
        Date now = new Date();
        String selectQuery = "SELECT * FROM `clan_member` WHERE `clan` = ?";
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement st = conn.prepareStatement(selectQuery)) {
             
            st.setInt(1, clan.id);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    byte classId = rs.getByte("class_id");
                    int level = rs.getInt("level");
                    String name = rs.getString("name");
                    byte type = rs.getByte("type");
                    int pointClan = rs.getInt("point_clan");
                    int pointClanWeek = rs.getInt("point_clan_week");
                    Date updatedAt = rs.getDate("updated_at");

                    if (!NinjaUtils.isSameWeek(now, updatedAt)) {
                        pointClanWeek = 0;
                        String updateQuery = "UPDATE `clan_member` SET `point_clan_week` = 0, `updated_at` = ? WHERE `id` = ? LIMIT 1;";
                        try (PreparedStatement stmt3 = conn.prepareStatement(updateQuery)) {
                            stmt3.setString(1, NinjaUtils.dateToString(new Date(), "yyyy-MM-dd"));
                            stmt3.setInt(2, id);
                            stmt3.executeUpdate();
                        }
                    }
                    
                    Member member = Member.builder()
                            .id(id)
                            .classId(classId)
                            .level(level)
                            .type(type)
                            .name(name)
                            .pointClan(pointClan)
                            .pointClanWeek(pointClanWeek)
                            .build();
                    members.add(member);
                }
            }
        } catch (SQLException ex) {
            Log.error("load member fail", ex);
        }
    }

    @Override
    public Optional<Member> get(long id) {
        return members.stream().filter(mem -> mem.getId() == id).findFirst();
    }

    @Override
    public List<Member> getAll() {
        return members;
    }

    @Override
    public void save(Member member) {
        String insertMemberQuery = "INSERT INTO `clan_member` (`name`, `class_id`, `level`, `clan`, `type`) VALUES (?, ?, ?, ?, ?)";
        String updatePlayerQuery = "UPDATE `players` SET `clan` = ? WHERE `id` = ? LIMIT 1;";
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            try (PreparedStatement st = conn.prepareStatement(insertMemberQuery, Statement.RETURN_GENERATED_KEYS)) {
                st.setString(1, member.getName());
                st.setInt(2, member.getClassId());
                st.setInt(3, member.getLevel());
                st.setInt(4, clan.id);
                st.setInt(5, member.getType());
                st.executeUpdate();
                
                try (ResultSet rs = st.getGeneratedKeys()) {
                    if (rs.next()) {
                        member.setId(rs.getInt(1));
                    }
                }
            }

            try (PreparedStatement stmt2 = conn.prepareStatement(updatePlayerQuery)) {
                stmt2.setInt(1, clan.getId());
                stmt2.setInt(2, member.getChar().id);
                stmt2.executeUpdate();
            }
            
            members.add(member);
        } catch (SQLException ex) {
            Log.error("save err", ex);
        }
    }

    @Override
    public void update(Member member) {
        if (!member.isSaving()) {
            member.setSaving(true);
            String updateQuery = "UPDATE `clan_member` SET `level` = ?, `point_clan` = ?, `point_clan_week` = ? WHERE `id` = ? LIMIT 1";
            try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
                 PreparedStatement stmt2 = conn.prepareStatement(updateQuery)) {
                 
                stmt2.setInt(1, member.getLevel());
                stmt2.setInt(2, member.getPointClan());
                stmt2.setInt(3, member.getPointClanWeek());
                stmt2.setInt(4, member.getId());
                stmt2.executeUpdate();
            } catch (SQLException ex) {
                Log.error("update member clan err", ex);
            } finally {
                member.setSaving(false);
            }
        }
    }

    @Override
    public void delete(Member member) {
        String deleteMemberQuery = "DELETE FROM `clan_member` WHERE `id` = ?;";
        String updatePlayerQuery1 = "UPDATE `players` SET `clan` = 0 WHERE `name` = ? LIMIT 1;";
        String updatePlayerQuery2 = "UPDATE `players` SET `clan` = ?, `data` = JSON_SET(`data`, '$.lastTimeOutClan', ?) WHERE `name` = ? LIMIT 1;";
        String updateClanAssistQuery = "UPDATE `clan` SET `assist_name` = ? WHERE `id` = ? LIMIT 1;";
        
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            try (PreparedStatement stmt = conn.prepareStatement(deleteMemberQuery)) {
                stmt.setInt(1, member.getId());
                stmt.executeUpdate();
            }
            try (PreparedStatement st = conn.prepareStatement(updatePlayerQuery1)) {
                st.setString(1, member.getName());
                st.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(updatePlayerQuery2)) {
                ps2.setInt(1, 0);
                ps2.setLong(2, System.currentTimeMillis());
                ps2.setString(3, member.getName());
                ps2.executeUpdate();
            }
            if (member.getType() == Clan.TYPE_TOCPHO) {
                try (PreparedStatement stmt3 = conn.prepareStatement(updateClanAssistQuery)) {
                    stmt3.setString(1, "");
                    stmt3.setInt(2, this.clan.id);
                    stmt3.executeUpdate();
                }
            }
            get(member.getId()).ifPresent(mem -> members.remove(mem));
        } catch (SQLException ex) {
            Log.error("delete err", ex);
        }
    }
}
