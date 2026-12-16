package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.ChangeEmployee;
import com.unou.application.dto.result.OrganizationResults.Employee;
import com.unou.application.dto.result.OrganizationResults.Id;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EmployeeRepository {
    private final JdbcClient db;

    public int insertOwner(long id, long userId) {
        return db.sql("""
                insert into org_employee(company_id,user_id,code,full_name,phone,email,access_role,status)
                select ?,id,'OWNER',full_name,phone,email,'OWNER','ACTIVE' from sys_user where id=?
                """).params(id, userId).update();
    }

    public Optional<Long> lockActiveEmployee(long companyId, long employeeId) {
        return db.sql("select id from org_employee where company_id=? and id=? and status='ACTIVE' for update")
                .params(companyId, employeeId).query(Long.class).optional();
    }

    public List<Employee> employees(long companyId, int page, int size) {
        return db.sql("""
                select id,code,full_name,phone,email,access_role,status,department_id,position_id
                from org_employee where company_id=? order by id limit ? offset ?
                """).params(companyId, size, page * size)
                .query(Employee.class).list();
    }

    public Optional<Id> changeEmployee(long companyId, long employeeId, ChangeEmployee form) {
        return db.sql("""
                update org_employee set access_role=:role,status=:status,department_id=:departmentId,
                  position_id=:positionId,updated_at=now(),left_date=case when :status='LEFT' then current_date end
                where company_id=:cid and id=:eid and access_role<>'OWNER' and status not in ('INVITED','LEFT')
                and (cast(:departmentId as bigint) is null or exists(select 1 from org_department where company_id=:cid and id=:departmentId))
                and (cast(:positionId as bigint) is null or exists(select 1 from org_position where company_id=:cid and id=:positionId))
                returning id
                """)
                .param("role", form.role())
                .param("status", form.status())
                .param("departmentId", form.departmentId())
                .param("positionId", form.positionId()).param("cid", companyId).param("eid", employeeId).query(Id.class).optional();
    }

    public Optional<Long> lockTourEmployee(long eventId, long userId) {
        return db.sql("""
                select e.id from org_employee e join trv_event t on t.company_id=e.company_id
                where t.id=? and t.kind='TOUR' and e.user_id=? for update of e
                """).params(eventId, userId).query(Long.class).optional();
    }
}
