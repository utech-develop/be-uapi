package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Acceptance;
import com.unou.application.dto.command.OrganizationCommands.Invite;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Invitation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EmployeeInviteRepository {
    private final JdbcClient db;

    public List<Invitation> importEmployees(long companyId, List<Invite> rows) {
        var args = new ArrayList<Object>();
        for (var row : rows) {
            Collections.addAll(args, row.code(), row.fullName().strip(), row.phone(), row.email(), row.role(),
                    row.departmentId(), row.positionId(), UUID.randomUUID().toString().replace("-", ""));
        }
        String values = String.join(",", Collections.nCopies(rows.size(), "(?,?,?,?,?,?::bigint,?::bigint,?)"));
        args.add(companyId);
        return db.sql("""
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
    }

    public Optional<Id> accept(long companyId, Acceptance form) {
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
                .query(Id.class).optional();
    }
}
