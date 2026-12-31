package org.example.demo111.Controller.Xlsx;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.Note.OperationLog;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.demo111.Pojo.Certificate.CertificateDetailedPojo;
import org.example.demo111.Pojo.Certificate.PagePojo;
import org.example.demo111.Pojo.Certificate.PageVOPojo;
import org.example.demo111.Pojo.ResultPojo;
import org.example.demo111.Service.Certifition.CertificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@Slf4j
public class XlsxController {
    private PagePojo pagePojo;
    private PageVOPojo pageVOPojo;
    private CertificationService certificationService;

    @OperationLog(module = "证书管理", operation = "导出证书", description = "导出证书列表为 Excel", saveParams = false)
    @GetMapping("/api/certificates/export")
    public ResultPojo exportCertificates(PageVOPojo pageVOPojo, HttpServletResponse response) throws IOException {
        log.info("Exporting certificates to XLSX");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName= URLEncoder.encode("certificates.xlsx", StandardCharsets.UTF_8)
                .replace("//", "%20");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName);
        try(Workbook workbook = new XSSFWorkbook()){
            Sheet sheet = workbook.createSheet("Certificates");
            pagePojo=certificationService.getPage(pageVOPojo);
            List<CertificateDetailedPojo> certificateLists = pagePojo.getList();
            Row row = sheet.createRow(0);
            for(CertificateDetailedPojo certificate : certificateLists) {
                row.createCell(0).setCellValue(certificate.getId()); // ID
                row.createCell(1).setCellValue(certificate.getName()); // Name
                row.createCell(2).setCellValue(certificate.getCertNo()); // Certificate Number
                row.createCell(3).setCellValue(certificate.getTypeId()); // Type ID
                row.createCell(4).setCellValue(certificate.getTypeName()); // Type Name
                row.createCell(5).setCellValue(certificate.getHolderType()); // Holder Type
                row.createCell(6).setCellValue(certificate.getHolderId()); // Holder ID
                row.createCell(7).setCellValue(certificate.getHolderName()); // Holder Name
                row.createCell(8).setCellValue(certificate.getIssueOrg()); // Issue Organization
                row.createCell(9).setCellValue(certificate.getIssueDate()); // Issue Date
                row.createCell(10).setCellValue(certificate.getExpireDate()); // Expiration Date
                row.createCell(11).setCellValue(certificate.getStatus()); // Status
                row.createCell(12).setCellValue(certificate.getDaysToExpire()); // Days To Expire
                row.createCell(13).setCellValue(certificate.getRemark()); // Remark
                row.createCell(14).setCellValue(certificate.getCreatedAt()); // Created At
                row.createCell(15).setCellValue(certificate.getUpdatedAt()); // Updated At
            }
            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
            response.getOutputStream().close();
            return ResultPojo.success("文件名：" + fileName);
        }
    }
}
