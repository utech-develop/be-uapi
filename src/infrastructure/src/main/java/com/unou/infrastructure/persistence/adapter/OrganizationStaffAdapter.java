package com.unou.infrastructure.persistence.adapter;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.out.OrganizationStaffPort;
import lombok.RequiredArgsConstructor;
import com.unou.application.exception.*;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.simple.JdbcClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;
import java.time.ZoneId;
import static com.unou.infrastructure.persistence.adapter.ScheduleGuard.*;

@Component
@RequiredArgsConstructor
public class OrganizationStaffAdapter implements OrganizationStaffPort {
    private final JdbcClient db;
    private static final String EMPLOYEES = """
            select id,code,full_name,phone,email,access_role,status,department_id,position_id
            from org_employee where company_id=?
            """;

    private void lockCompany(long companyId) {
        db.sql("select id from org_company where id=? and status='ACTIVE' for update")
                .param(companyId).query(Long.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp hoạt động"));
    }

    private void checkCapacity(long companyId) {
        if (db.sql("""
                select exists(select 1 from org_subscription s join org_plan p on p.id=s.plan_id
                  where s.company_id=? and s.status in ('ACTIVE','TRIAL')
                  and (now() at time zone 'Asia/Ho_Chi_Minh')::date between s.start_date and s.end_date
                  and p.max_employees < (select count(*) from org_employee where company_id=? and status <> 'LEFT'))
                """).params(companyId, companyId).query(Boolean.class).single())
            throw new ApplicationException("Vượt hạn mức nhân sự");
    }

    @Override
    public Invitation invite(long companyId, Invite form) {
        return importEmployees(companyId, List.of(form)).getFirst();
    }

    @Override
    public List<Invitation> importEmployees(long companyId, List<Invite> rows) {
        if (rows.stream().map(Invite::phone).distinct().count() != rows.size()
                || rows.stream().map(Invite::code).distinct().count() != rows.size())
            throw new ApplicationException("Trùng mã hoặc số điện thoại trong danh sách");
        lockCompany(companyId);
        var args = new ArrayList<Object>();
        for (var row : rows) {
            Collections.addAll(args, row.code(), row.fullName().strip(), row.phone(), row.email(), row.role(),
                    row.departmentId(), row.positionId(), UUID.randomUUID().toString().replace("-", ""));
        }
        String values = String.join(",", Collections.nCopies(rows.size(), "(?,?,?,?,?,?::bigint,?::bigint,?)"));
        args.add(companyId);
        var invites = db.sql("""
                with input(code,name,phone,email,role,dept,pos,token) as (values %s),
                company as (select ?::bigint cid),
                valid as (
                    select i.*,c.cid from input i cross join company c
                     where (dept is null or exists(select 1 from org_department where id=i.dept and company_id=c.cid))
                       and (pos is null or exists(select 1 from org_position where id=i.pos and company_id=c.cid))
                ),
                expired as (
                    update org_employee_invite v set status='EXPIRED',updated_at=now()
                    from valid i where v.company_id=i.cid and v.phone=i.phone
                    and v.status='PENDING' and v.expires_at<=now()
                    returning v.employee_id
                ),
                renewed as (
                    update org_employee e set code=i.code,full_name=i.name,email=i.email,
                        access_role=i.role,department_id=i.dept,position_id=i.pos,status='INVITED',updated_at=now()
                    from valid i where e.company_id=i.cid and e.phone=i.phone
                        and ((e.status='INVITED' and e.id in (select employee_id from expired))
                            or (e.status='LEFT' and not exists(select 1 from org_employee other
                                where other.company_id=i.cid and other.phone=i.phone and other.id<>e.id)))
                        and (e.user_id is null or exists(select 1 from sys_user u where u.id=e.user_id and u.phone=i.phone))
                        and not exists(select 1 from org_employee_invite v where v.employee_id=e.id
                                       and v.status='PENDING' and v.expires_at>now())
                    returning e.id,e.code
                ),
                added as (
                    insert into org_employee(company_id,code,full_name,phone,email,access_role,department_id,position_id)
                    select cid,code,name,phone,email,role,dept,pos from valid i
                     where not exists(select 1 from org_employee e where e.company_id=i.cid and e.phone=i.phone)
                    returning id,code
                ),
                staff as (select * from added union all select * from renewed)
                insert into org_employee_invite(company_id,employee_id,phone,email,token,expires_at)
                select i.cid,s.id,i.phone,i.email,i.token,now()+interval '7 days' from staff s join valid i using(code)
                returning employee_id,token
                """.formatted(values)).params(args).query(Invitation.class).list();
        if (invites.size() != rows.size())
            throw new ApplicationException("Trùng số điện thoại hoặc phòng ban, chức danh không hợp lệ");
        checkCapacity(companyId);
        return invites;
    }

    @Override
    public Id accept(long companyId, Acceptance form) {
        return db.sql("""
                with accepted as (
                    update org_employee_invite i set status='ACCEPTED',accepted_at=now()
                    from sys_user u where i.company_id=? and i.token=? and i.status='PENDING' and i.expires_at>now()
                    and u.id=? and u.phone=i.phone and u.status='ACTIVE' returning i.employee_id
                )
                update org_employee set user_id=?,status='ACTIVE',joined_date=current_date,left_date=null,updated_at=now()
                where id in (select employee_id from accepted) and company_id=? and status='INVITED'
                  and (user_id is null or user_id=?) returning id
                """).params(companyId, form.token(), form.actorUserId(), form.actorUserId(), companyId, form.actorUserId())
                .query(Id.class).optional().orElseThrow(() -> new ApplicationException("Lời mời không hợp lệ hoặc đã hết hạn"));
    }

    @Override
    public List<Employee> employees(long companyId, int page, int size) {
        return db.sql(EMPLOYEES + " order by id limit ? offset ?").params(companyId, size, page * size)
                .query(Employee.class).list();
    }

    @Override
    public Employee employee(long companyId, long employeeId) {
        return db.sql(EMPLOYEES + " and id=?").params(companyId, employeeId).query(Employee.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên"));
    }

    @Override
    public Id changeEmployee(long companyId, long employeeId, ChangeEmployee form) {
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
                .param("positionId", form.positionId()).param("cid", companyId).param("eid", employeeId).query(Id.class).optional()
                .orElseThrow(() -> new ApplicationException("Không thể cập nhật nhân viên hoặc đơn vị không hợp lệ"));
    }

    @Override
    public List<Task> tasks(long companyId, long employeeId, int page, int size) {
        return db.sql("""
                select t.id,t.event_id,t.title,t.due_at,t.status from trv_event_task t
                join trv_event v on v.id=t.event_id join org_employee e on e.id=t.assignee_id and e.company_id=v.company_id
                where v.company_id=? and t.assignee_id=? order by t.id desc limit ? offset ?
                """).params(companyId, employeeId, size, page * size).query(Task.class).list();
    }

    @Override
    public Id assign(long companyId, Assignment form) {
        lockEmployee(db, companyId, form.employeeId());
        checkOverlap(db, form.employeeId(), form.startAt(), form.endAt(), null);
        if (form.eventId() != null) {
            int count = db.sql("""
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
            if (count != 1) throw new ApplicationException("Sự kiện, thời gian hoặc vai trò không hợp lệ");
        }
        return db.sql("""
                insert into org_work_schedule(company_id,employee_id,kind,title,start_at,end_at,event_id)
                values (:cid,:employeeId,:kind,:title,:startAt,:endAt,:eventId) returning id
                """)
                .param("employeeId", form.employeeId())
                .param("kind", form.kind())
                .param("title", form.title())
                .param("startAt", form.startAt())
                .param("endAt", form.endAt())
                .param("eventId", form.eventId()).param("cid", companyId).query(Id.class).single();
    }

    @Override
    public List<Schedule> calendar(long companyId, Long employeeId, YearMonth month, int page, int size) {
        var start = month.atDay(1).atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh"));
        var from = start.toOffsetDateTime();
        var to = start.plusMonths(1).toOffsetDateTime();
        if (employeeId != null) {
            return db.sql("""
                    select s.id,s.employee_id,e.full_name,s.kind,s.title,s.start_at,s.end_at,s.event_id,t.name event_name
                    from org_work_schedule s join org_employee e on e.id=s.employee_id
                    left join trv_event t on t.id=s.event_id
                    where s.company_id=? and s.employee_id=? and s.period && tstzrange(?,?)
                    order by s.start_at,s.id limit ? offset ?
                    """).params(companyId, employeeId, from, to, size, page * size).query(Schedule.class).list();
        }
        return db.sql("""
                select s.id,s.employee_id,e.full_name,s.kind,s.title,s.start_at,s.end_at,s.event_id,t.name event_name
                from (
                    select id,start_at from org_work_schedule
                    where company_id=? and start_at<? and end_at>?
                    order by start_at,id limit ? offset ?
                ) page
                join org_work_schedule s on s.id=page.id
                join org_employee e on e.id=s.employee_id
                left join trv_event t on t.id=s.event_id
                order by page.start_at,page.id
                """).params(companyId, to, from, size, page * size).query(Schedule.class).list();
    }

    private record AssignmentKey(long employeeId, Long eventId) {}

    @Override
    public Id cancelSchedule(long companyId, long id) {
        var assignment = db.sql("""
                select s.employee_id,s.event_id from org_work_schedule s
                join org_employee e on e.id=s.employee_id and e.company_id=s.company_id
                where s.company_id=? and s.id=? and s.kind<>'LEAVE' for update of e,s
                """).params(companyId, id).query(AssignmentKey.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch có thể hủy"));
        if (assignment.eventId() != null) {
            if (db.sql("""
                    select exists(select 1 from trv_event_task
                        where assignee_id=? and event_id=? and status<>'DONE')
                    """).params(assignment.employeeId(), assignment.eventId()).query(Boolean.class).single())
                throw new ScheduleConflictException("Không thể hủy lịch khi còn nhiệm vụ chưa hoàn thành");
            db.sql("""
                    delete from trv_event_member m where m.event_id=? and m.employee_id=?
                      and not exists(select 1 from org_work_schedule s
                          where s.employee_id=m.employee_id and s.event_id=m.event_id and s.id<>?)
                    """).params(assignment.eventId(), assignment.employeeId(), id).update();
        }
        db.sql("delete from org_work_schedule where company_id=? and id=?").params(companyId, id).update();
        return new Id(id);
    }
}
