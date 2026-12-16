package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Issue;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Invoice;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InvoiceRepository {
    private final JdbcClient db;

    public List<Invoice> invoices(long companyId, int page, int size) {
        return db.sql("""
                select i.id,i.order_id,i.invoice_series,i.invoice_no,i.buyer_name,i.buyer_tax_code,
                       i.amount,i.vat_amount,i.total_amount,i.status,i.file_url
                from (select id from org_invoice where company_id=? order by id desc limit ? offset ?) page
                join org_invoice i on i.id=page.id order by page.id desc
                """).params(companyId, size, page * size).query(Invoice.class).list();
    }

    public void createInvoice(long id) {
        db.sql("""
                insert into org_invoice(company_id,order_id,buyer_name,buyer_tax_code,buyer_address,buyer_email,amount,vat_amount,total_amount)
                select c.id,o.id,coalesce(c.legal_name,c.name),c.tax_code,c.address,c.email,o.amount,o.vat_amount,o.total_amount
                from org_order o join org_company c on c.id=o.company_id where o.id=?
                """).param(id).update();
    }

    public Optional<Id> issue(long companyId, long id, Issue form) {
        return db.sql("""
                update org_invoice set invoice_series=?,invoice_no=?,file_url=?,issued_at=now(),status='ISSUED'
                where id=? and company_id=? and status='DRAFT' returning id
                """).params(form.series(), form.number(), form.fileUrl(), id, companyId).query(Id.class).optional();
    }
}
