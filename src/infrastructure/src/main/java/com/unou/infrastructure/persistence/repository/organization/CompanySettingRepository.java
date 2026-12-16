package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.SettingForm;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Setting;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CompanySettingRepository {
    private final JdbcClient db;

    public Id configure(long companyId, SettingForm form) {
        String table = switch (form.kind()) {
            case "DEPARTMENT" -> "org_department";
            case "POSITION" -> "org_position";
            case "EVENT_ROLE" -> "org_event_role";
            default -> throw new IllegalArgumentException("Loại cấu hình không hợp lệ");
        };
        return db.sql("insert into " + table + """
                 (company_id,code,name) values (?,?,trim(?))
                on conflict(company_id,code) do update set name=excluded.name,updated_at=now() returning id
                """).params(companyId, form.code(), form.name()).query(Id.class).single();
    }

    public List<Setting> settings(long companyId, int page, int size) {
        return db.sql("""
                select id,'DEPARTMENT' kind,code,name from org_department where company_id=?
                union all select id,'POSITION',code,name from org_position where company_id=?
                union all select id,'EVENT_ROLE',code,name from org_event_role where company_id=?
                order by kind,id limit ? offset ?
                """).params(companyId, companyId, companyId, size, page * size).query(Setting.class).list();
    }
}
