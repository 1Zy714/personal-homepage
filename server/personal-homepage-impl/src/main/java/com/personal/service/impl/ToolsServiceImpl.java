package com.personal.service.impl;

import com.personal.dto.tools.ExcelExtractResponse;
import com.personal.dto.tools.TimestampResponse;
import com.personal.service.ToolsService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.xslf.usermodel.*;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 工具服务实现
 */
@Service
public class ToolsServiceImpl implements ToolsService {

    private static final Logger log = LoggerFactory.getLogger(ToolsServiceImpl.class);
    private static final Parser mdParser = Parser.builder().build();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    // ==================== 时间戳转换 ====================

    @Override
    public TimestampResponse convertTimestamp(String value, String type, String format) {
        // 选择日期格式
        DateTimeFormatter dateFmt = (format != null && !format.isBlank())
                ? DateTimeFormatter.ofPattern(format)
                : DATE_FMT;

        if ("timestamp_to_date".equals(type)) {
            String rawValue = value.trim();
            long inputTs = Long.parseLong(rawValue);
            boolean isSeconds;

            // 智能判断：10位数字且范围合理（2000-01-01 ~ 2100-01-01 的秒级范围）
            if (rawValue.length() == 10) {
                isSeconds = inputTs >= 946656000L && inputTs <= 4102444800L;
            } else if (rawValue.length() == 13) {
                isSeconds = false;
            } else {
                // 其他长度：通过数值大小判断（大于 100 亿是毫秒，否则是秒）
                isSeconds = inputTs < 100_000_000_000L;
            }

            long ms = isSeconds ? inputTs * 1000 : inputTs;
            long sec = isSeconds ? inputTs : inputTs / 1000;
            ZonedDateTime dt = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault());

            TimestampResponse resp = new TimestampResponse();
            resp.setOriginalValue(rawValue);
            resp.setUnit(isSeconds ? "second" : "millisecond");
            resp.setDate(dt.format(dateFmt));
            resp.setIso(dt.format(ISO_FMT));
            resp.setTimestampMs(ms);
            resp.setTimestampSec(sec);
            return resp;
        } else if ("date_to_timestamp".equals(type)) {
            ZonedDateTime dt = parseDateString(value.trim());
            long ms = dt.toInstant().toEpochMilli();
            long sec = ms / 1000;

            TimestampResponse resp = new TimestampResponse();
            resp.setOriginalValue(value.trim());
            resp.setUnit("—");
            resp.setDate(dt.format(dateFmt));
            resp.setIso(dt.format(ISO_FMT));
            resp.setTimestampMs(ms);
            resp.setTimestampSec(sec);
            return resp;
        }
        throw new IllegalArgumentException("未知的转换类型: " + type);
    }

    private static final DateTimeFormatter DATE_FMT_NO_SEC = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ZonedDateTime parseDateString(String value) {
        // 尝试: yyyy-MM-dd HH:mm:ss
        try {
            LocalDateTime ldt = LocalDateTime.parse(value, DATE_FMT);
            return ldt.atZone(ZoneId.systemDefault());
        } catch (Exception ignored) {}

        // 尝试: yyyy-MM-dd HH:mm（无秒）
        try {
            LocalDateTime ldt = LocalDateTime.parse(value, DATE_FMT_NO_SEC);
            return ldt.atZone(ZoneId.systemDefault());
        } catch (Exception ignored) {}

        // 尝试: yyyy-MM-dd
        try {
            LocalDate ld = LocalDate.parse(value);
            return ld.atStartOfDay(ZoneId.systemDefault());
        } catch (Exception ignored) {}

        // 尝试: ISO 格式
        try {
            return ZonedDateTime.parse(value);
        } catch (Exception ignored) {}

        throw new IllegalArgumentException(
                "无法解析日期: " + value + "，支持格式: yyyy-MM-dd HH:mm:ss、yyyy-MM-dd HH:mm、yyyy-MM-dd");
    }

    // ==================== 文档格式转换 ====================

    @Override
    public byte[] convertDocument(MultipartFile file, String targetFormat) throws IOException {
        String md = new String(file.getBytes());
        Node document = mdParser.parse(md);
        // Java 14 正式引入的 switch 表达式语法（JEP 361）
        return switch (targetFormat.toLowerCase()) {
            case "docx" -> convertToDocx(document);
            case "pdf" -> convertToPdf(document);
            case "pptx" -> convertToPptx(document);
            default -> throw new IllegalArgumentException("不支持的目标格式: " + targetFormat);
        };
    }

    private byte[] convertToDocx(Node document) throws IOException {
        XWPFDocument doc = new XWPFDocument();
        visitNodes(document, doc, null, 0);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.write(out);
        doc.close();
        return out.toByteArray();
    }

    @Override
    public byte[] convertDocumentBytes(byte[] content, String originalName, String targetFormat) throws IOException {
        String md = new String(content);
        Node document = mdParser.parse(md);
        return switch (targetFormat.toLowerCase()) {
            case "docx" -> convertToDocx(document);
            case "pdf" -> convertToPdf(document);
            case "pptx" -> convertToPptx(document);
            default -> throw new IllegalArgumentException("不支持的目标格式: " + targetFormat);
        };
    }

    private byte[] convertToPdf(Node document) throws IOException {
        // 先用 commonmark 生成纯文本格式的 MD，然后用 OpenPDF 渲染
        // 简单实现：将 MD 内容转为带格式的纯文本，写入 PDF
        com.lowagie.text.Document pdfDoc = new com.lowagie.text.Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        com.lowagie.text.pdf.PdfWriter.getInstance(pdfDoc, out);
        pdfDoc.open();

        StringBuilder textContent = new StringBuilder();
        collectText(document, textContent);

        String[] lines = textContent.toString().split("\n");
        for (String line : lines) {
            com.lowagie.text.Paragraph p = new com.lowagie.text.Paragraph(line);
            if (line.startsWith("# ")) {
                p = new com.lowagie.text.Paragraph(line.replace("# ", ""),
                        com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 22));
            } else if (line.startsWith("## ")) {
                p = new com.lowagie.text.Paragraph(line.replace("## ", ""),
                        com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 18));
            } else if (line.startsWith("### ")) {
                p = new com.lowagie.text.Paragraph(line.replace("### ", ""),
                        com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 14));
            }
            pdfDoc.add(p);
        }

        pdfDoc.close();
        return out.toByteArray();
    }

    private byte[] convertToPptx(Node document) throws IOException {
        XMLSlideShow ppt = new XMLSlideShow();
        XSLFSlide slide = ppt.createSlide();

        StringBuilder textContent = new StringBuilder();
        collectText(document, textContent);

        // 简单实现：把文本放入幻灯片
        XSLFTextBox textBox = slide.createTextBox();
        textBox.setText(textContent.toString());
        textBox.setAnchor(new java.awt.Rectangle(50, 50, 600, 400));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ppt.write(out);
        ppt.close();
        return out.toByteArray();
    }

    /**
     * 遍历 CommonMark AST 节点，构建 DOCX 文档
     */
    private void visitNodes(Node node, XWPFDocument doc, XWPFParagraph currentPara, int level) {
        if (node instanceof Heading heading) {
            XWPFParagraph p = doc.createParagraph();
            p.setStyle("Heading" + heading.getLevel());
            XWPFRun r = p.createRun();
            r.setBold(true);
            r.setFontSize(22 - heading.getLevel() * 2);
            r.setText(getTextContent(heading));
        } else if (node instanceof Paragraph para) {
            XWPFParagraph p = doc.createParagraph();
            XWPFRun r = p.createRun();
            r.setText(getTextContent(para));
        } else if (node instanceof BulletList) {
            // 列表项由 ListItem 子节点处理
        } else if (node instanceof OrderedList) {
            // 列表项由 ListItem 子节点处理
        } else if (node instanceof ListItem listItem) {
            XWPFParagraph p = doc.createParagraph();
            p.setIndentationLeft(360);
            XWPFRun r = p.createRun();
            r.setText("- " + getTextContent(listItem));
        } else if (node instanceof Code code) {
            XWPFParagraph p = doc.createParagraph();
            XWPFRun r = p.createRun();
            r.setFontFamily("Courier New");
            r.setFontSize(10);
            r.setText(code.getLiteral());
        } else if (node instanceof FencedCodeBlock codeBlock) {
            XWPFParagraph p = doc.createParagraph();
            XWPFRun r = p.createRun();
            r.setFontFamily("Courier New");
            r.setFontSize(9);
            r.setText(codeBlock.getLiteral());
        } else if (node instanceof ThematicBreak) {
            XWPFParagraph p = doc.createParagraph();
            XWPFRun r = p.createRun();
            r.setText("─────────────────");
        }

        // 递归遍历子节点
        Node child = node.getFirstChild();
        while (child != null) {
            visitNodes(child, doc, currentPara, level + 1);
            child = child.getNext();
        }
    }

    /**
     * 收集所有文本内容（用于 PDF/PPTX）
     */
    private void collectText(Node node, StringBuilder sb) {
        if (node instanceof Text text) {
            sb.append(text.getLiteral());
        } else if (node instanceof Code code) {
            sb.append(code.getLiteral());
        } else if (node instanceof FencedCodeBlock codeBlock) {
            sb.append(codeBlock.getLiteral());
        } else if (node instanceof SoftLineBreak) {
            sb.append("\n");
        } else if (node instanceof Heading heading) {
            sb.append("#".repeat(heading.getLevel())).append(" ");
            for (Node c = heading.getFirstChild(); c != null; c = c.getNext()) {
                collectText(c, sb);
            }
            sb.append("\n\n");
            return;
        } else if (node instanceof Paragraph) {
            for (Node c = node.getFirstChild(); c != null; c = c.getNext()) {
                collectText(c, sb);
            }
            sb.append("\n\n");
            return;
        } else if (node instanceof ListItem) {
            sb.append("- ");
            for (Node c = node.getFirstChild(); c != null; c = c.getNext()) {
                collectText(c, sb);
            }
            sb.append("\n");
            return;
        } else if (node instanceof ThematicBreak) {
            sb.append("\n---\n\n");
            return;
        }
        // 递归子节点
        Node child = node.getFirstChild();
        while (child != null) {
            collectText(child, sb);
            child = child.getNext();
        }
    }

    private String getTextContent(Node node) {
        StringBuilder sb = new StringBuilder();
        collectText(node, sb);
        return sb.toString().trim();
    }

    // ==================== Excel 提取 ====================

    @Override
    public ExcelExtractResponse extractExcel(MultipartFile file, String sheetName,
                                             String columns, String rowRange,
                                             String template) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            return doExtract(workbook, sheetName, columns, rowRange, template);
        }
    }

    @Override
    public ExcelExtractResponse extractExcelBytes(byte[] content, String originalName,
                                                  String sheetName, String columns,
                                                  String rowRange, String template) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            return doExtract(workbook, sheetName, columns, rowRange, template);
        }
    }

    /** 从已打开的 workbook 中提取数据 */
    private ExcelExtractResponse doExtract(Workbook workbook, String sheetName,
                                           String columns, String rowRange,
                                           String template) throws IOException {
        List<String> colLetters = parseColumnLetters(columns);
        int[] colIndices = colLetters.stream().mapToInt(this::columnLetterToIndex).toArray();
        Sheet sheet = resolveSheet(workbook, sheetName);

        int startRow = 0;
        int endRow = sheet.getLastRowNum();
        if (rowRange != null && !rowRange.isBlank()) {
            String[] parts = rowRange.split("-");
            startRow = Integer.parseInt(parts[0].trim()) - 1;
            endRow = parts.length > 1 ? Integer.parseInt(parts[1].trim()) - 1 : startRow;
        }

        ExcelExtractResponse response = new ExcelExtractResponse();
        response.setColumns(colLetters);
        List<List<String>> raw = new ArrayList<>();
        List<String> formatted = new ArrayList<>();

        for (int r = startRow; r <= endRow && r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            List<String> rowValues = new ArrayList<>();
            Map<String, String> colValueMap = new HashMap<>();
            for (int ci = 0; ci < colIndices.length; ci++) {
                String cellValue = getCellValue(row.getCell(colIndices[ci]));
                rowValues.add(cellValue);
                colValueMap.put(colLetters.get(ci), cellValue);
            }
            raw.add(rowValues);
            if (template != null && !template.isBlank()) {
                formatted.add(formatTemplate(template, colValueMap));
            }
        }
        response.setRows(Math.max(0, raw.size() - 1));
        response.setRaw(raw);
        response.setResult(formatted);
        return response;
    }

    private Sheet resolveSheet(Workbook workbook, String sheetName) {
        if (sheetName != null && !sheetName.isBlank()) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet 不存在: " + sheetName);
            }
            return sheet;
        }
        return workbook.getSheetAt(0);
    }

    private List<String> parseColumnLetters(String columns) {
        return Arrays.stream(columns.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private int columnLetterToIndex(String letter) {
        int index = 0;
        for (char c : letter.toUpperCase().toCharArray()) {
            index = index * 26 + (c - 'A' + 1);
        }
        return index - 1; // POI 是 0-based
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                }
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    yield String.valueOf((long) val);
                }
                yield String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    try {
                        yield cell.getStringCellValue();
                    } catch (Exception e2) {
                        yield cell.getCellFormula();
                    }
                }
            }
            default -> "";
        };
    }

    private String formatTemplate(String template, Map<String, String> values) {
        Pattern pattern = Pattern.compile("\\{\\{(\\w+)\\}\\}");
        Matcher matcher = pattern.matcher(template);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            matcher.appendReplacement(sb, values.getOrDefault(key.toUpperCase(), matcher.group(0)));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
