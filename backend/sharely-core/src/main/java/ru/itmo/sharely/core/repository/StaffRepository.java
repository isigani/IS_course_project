package ru.itmo.sharely.core.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class StaffRepository {

    private final JdbcClient jdbc;

    public boolean worksAt(long userId, long pointId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM sharely_core.employee_point ep
                                       JOIN sharely_core.app_user u ON u.id = ep.user_id
                                       WHERE ep.user_id = ? AND ep.point_id = ? AND NOT u.blocked)""")
                .params(userId, pointId)
                .query(Boolean.class)
                .single();
    }

    public List<Long> pointsOf(long userId) {
        return jdbc.sql("SELECT point_id FROM sharely_core.employee_point WHERE user_id = ? ORDER BY point_id")
                .param(userId)
                .query(Long.class)
                .list();
    }

    public List<Long> employeesAt(long pointId) {
        return jdbc.sql("""
                        SELECT u.id FROM sharely_core.employee_point ep
                        JOIN sharely_core.app_user u ON u.id = ep.user_id
                        WHERE ep.point_id = ? AND u.role = 'EMPLOYEE' AND NOT u.blocked
                        ORDER BY u.id""")
                .param(pointId)
                .query(Long.class)
                .list();
    }

    public List<Long> managers() {
        return jdbc.sql("SELECT id FROM sharely_core.app_user WHERE role = 'MANAGER' AND NOT blocked ORDER BY id")
                .query(Long.class)
                .list();
    }
}
