package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Assignment;
import com.unou.application.dto.result.OrganizationResults.AssignmentKey;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EventAssignmentRepository {
    private final JdbcClient db;

    public int upsertMember(long companyId, Assignment form) {
        return db.sql("""
                insert into trv_event_member(event_id,user_id,employee_id,role_id)
                select t.id,e.user_id,e.id,:roleId from trv_event t join org_employee e on e.company_id=t.company_id
                where t.id=:eventId and t.company_id=:cid and e.id=:employeeId and e.user_id is not null
                  and t.status <> 'CANCELLED' and t.start_at<:endAt and t.end_at>:startAt
                  and (cast(:roleId as bigint) is null or exists(select 1 from org_event_role where id=:roleId and company_id=:cid))
                on conflict(event_id,user_id) do update set employee_id=excluded.employee_id,
                  role_id=coalesce(excluded.role_id,trv_event_member.role_id)
                """)
                .param("roleId", form.roleId())
                .param("eventId", form.eventId())
                .param("employeeId", form.employeeId())
                .param("endAt", form.endAt())
                .param("startAt", form.startAt()).param("cid", companyId).update();
    }

    public void removeLastMembership(AssignmentKey assignment, long id) {
        db.sql("""
                delete from trv_event_member m where m.event_id=? and m.employee_id=?
                  and not exists(select 1 from org_work_schedule s
                      where s.employee_id=m.employee_id and s.event_id=m.event_id and s.id<>?)
                """).params(assignment.eventId(), assignment.employeeId(), id).update();
    }

    public boolean validMember(long companyId, Long userId, Long employeeId, Long roleId) {
        return db.sql("""
                select (?::bigint is null or exists(
                    select 1 from org_employee where id=? and company_id=? and user_id=? and status='ACTIVE'))
                and (?::bigint is null or exists(
                    select 1 from org_event_role where id=? and company_id=?))
                """).params(employeeId, employeeId, companyId, userId, roleId, roleId, companyId)
                .query(Boolean.class).single();
    }
}
