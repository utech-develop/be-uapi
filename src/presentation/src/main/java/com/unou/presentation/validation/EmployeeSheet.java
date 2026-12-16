package com.unou.presentation.validation;

import com.unou.application.dto.command.OrganizationCommands.Invite;
import com.unou.application.exception.ApplicationException;
import com.unou.presentation.rest.request.OrganizationRequests.InviteRequest;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;

@Component
@RequiredArgsConstructor
public class EmployeeSheet {
    private final Validator validator;
    private static final List<String> HEADER = List.of("code", "fullName", "phone", "email", "role");

    public List<Invite> read(MultipartFile file) {
        if (file.isEmpty() || file.getSize() > 1_048_576) throw new ApplicationException("Tệp XLSX tối đa 1 MiB");
        try {
            checkSize(file);
            try (var book = new ReadableWorkbook(file.getInputStream());
                 var stream = book.getFirstSheet().openStream()) {
                var rows = stream.iterator();
                if (!rows.hasNext()) throw new ApplicationException("Thiếu tiêu đề");
                Row header = rows.next();
                for (int i = 0; i < HEADER.size(); i++) {
                    if (!HEADER.get(i).equals(header.getCellText(i).strip()))
                        throw new ApplicationException("Cột bắt buộc theo thứ tự " + HEADER);
                }
                List<Invite> batch = new ArrayList<>();
                while (rows.hasNext()) {
                    if (batch.size() >= 500) throw new ApplicationException("Tối đa 500 nhân viên");
                    Row row = rows.next();
                    var request = new InviteRequest(row.getCellText(0).strip(), row.getCellText(1).strip(),
                            row.getCellText(2).strip(), row.getCellText(3).strip(), row.getCellText(4).strip(), null, null);
                    var errors = validator.validate(request);
                    if (!errors.isEmpty()) throw new ApplicationException("Dòng " + row.getRowNum()
                            + " sai trường " + errors.iterator().next().getPropertyPath());
                    batch.add(request.command());
                }
                return batch;
            }
        } catch (ApplicationException ex) {
            throw ex;
        } catch (IOException | RuntimeException ex) {
            throw new ApplicationException("Không đọc được tệp XLSX");
        }
    }

    private void checkSize(MultipartFile file) throws IOException {
        try (var zip = new ZipInputStream(file.getInputStream())) {
            byte[] buffer = new byte[8192];
            int total = 0;
            int entries = 0;
            while (zip.getNextEntry() != null) {
                if (++entries > 100) throw new ApplicationException("Quá nhiều thành phần XLSX");
                int n;
                while ((n = zip.read(buffer)) != -1) {
                    total += n;
                    if (total > 8_388_608) throw new ApplicationException("Tệp giải nén vượt 8 MiB");
                }
            }
        }
    }
}
