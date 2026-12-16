package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.result.OrganizationResults.AssignmentKey;
import com.unou.application.dto.result.OrganizationResults.Task;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EmployeeTaskRepository {
    private final JdbcClient db;

    public List<Task> tasks(long companyId, long employeeId, int page, int size) {
        return db.sql("""
                select t.id,t.event_id,t.title,t.due_at,t.status from trv_event_task t
                join trv_event v on v.id=t.event_id join org_employee e on e.id=t.assignee_id and e.company_id=v.company_id
                where v.company_id=? and t.assignee_id=? order by t.id desc limit ? offset ?
                """).params(companyId, employeeId, size, page * size).query(Task.class).list();
    }

    public boolean hasOpenTasks(AssignmentKey assignment) {
        return db.sql("""
                select exists(select 1 from trv_event_task
                    where assignee_id=? and event_id=? and status<>'DONE')
                """).params(assignment.employeeId(), assignment.eventId()).query(Boolean.class).single();
    }
}
