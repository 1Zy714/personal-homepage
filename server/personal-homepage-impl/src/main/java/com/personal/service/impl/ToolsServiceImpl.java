package com.personal.service.impl;

import com.personal.dto.tools.ExcelExtractResponse;
import com.personal.dto.tools.TimestampResponse;
import com.personal.service.ToolsService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.xslf.usermodel.*;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.Color;
import java.io.*;
import java.nio.charset.StandardCharsets;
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
        String md = new String(file.getBytes(), StandardCharsets.UTF_8);
        Node document = mdParser.parse(md);
        return switch (targetFormat.toLowerCase()) {
            case "docx" -> convertToDocx(document);
            case "pdf" -> convertToPdf(document);
            case "pptx" -> convertToPptx(document);
            default -> throw new IllegalArgumentException("不支持的目标格式: " + targetFormat);
        };
    }

    @Override
    public byte[] convertDocumentBytes(byte[] content, String originalName, String targetFormat) throws IOException {
        String md = new String(content, StandardCharsets.UTF_8);
        Node document = mdParser.parse(md);
        return switch (targetFormat.toLowerCase()) {
            case "docx" -> convertToDocx(document);
            case "pdf" -> convertToPdf(document);
            case "pptx" -> convertToPptx(document);
            default -> throw new IllegalArgumentException("不支持的目标格式: " + targetFormat);
        };
    }

    // ========================================================================
    //  DOCX 渲染
    // ========================================================================

    private byte[] convertToDocx(Node document) throws IOException {
        XWPFDocument doc = new XWPFDocument();
        renderDocxBlocks(document, doc);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.write(out);
        doc.close();
        return out.toByteArray();
    }

    /** 遍历全部块级子节点并渲染到 DOCX */
    private void renderDocxBlocks(Node parent, XWPFDocument doc) {
        Node child = parent.getFirstChild();
        while (child != null) {
            renderDocxBlock(child, doc);
            child = child.getNext();
        }
    }

    /** 渲染单个块级节点 */
    private void renderDocxBlock(Node node, XWPFDocument doc) {
        if (node instanceof Heading heading) {
            XWPFParagraph p = doc.createParagraph();
            p.setSpacingBefore(240);
            p.setSpacingAfter(120);
            // 直接格式化（POI 默认模板无 Heading 样式）
            int fontSize = switch (heading.getLevel()) {
                case 1 -> 26; case 2 -> 22; case 3 -> 18; case 4 -> 16; default -> 14;
            };
            {
                XWPFRun r = p.createRun();
                r.setBold(true);
                r.setFontSize(fontSize);
                // H1/H2 加主题色
                if (heading.getLevel() <= 2) {
                    r.setColor("2C3E50");
                }
            }
            buildDocxInline(heading, p);

        } else if (node instanceof Paragraph para) {
            // 跳过 ListItem 内部的 Paragraph（由列表渲染器处理）
            if (para.getParent() instanceof ListItem) return;

            XWPFParagraph p = doc.createParagraph();
            p.setSpacingAfter(120);
            buildDocxInline(para, p);

        } else if (node instanceof BulletList list) {
            renderDocxBulletList(list, doc);

        } else if (node instanceof OrderedList list) {
            int start = 1;
            renderDocxOrderedList(list, doc, start);

        } else if (node instanceof FencedCodeBlock code) {
            renderDocxCodeBlock(doc, code.getLiteral());

        } else if (node instanceof IndentedCodeBlock code) {
            renderDocxCodeBlock(doc, code.getLiteral());

        } else if (node instanceof BlockQuote quote) {
            renderDocxBlockQuote(quote, doc);

        } else if (node instanceof ThematicBreak) {
            XWPFParagraph p = doc.createParagraph();
            p.setSpacingBefore(120);
            p.setSpacingAfter(120);
            XWPFRun r = p.createRun();
            r.setText("━".repeat(60));
            r.setColor("AAAAAA");
            r.setFontSize(8);
        }
        // 其他未知块级节点：递归处理其子节点
        else if (node.getFirstChild() != null) {
            renderDocxBlocks(node, doc);
        }
    }

    // ---------- DOCX 内联格式 ----------

    /** 将父节点的内联子节点渲染为 XWPFRun */
    private void buildDocxInline(Node parent, XWPFParagraph para) {
        Node child = parent.getFirstChild();
        while (child != null) {
            renderDocxInlineNode(child, para, false, false);
            child = child.getNext();
        }
    }

    /** 渲染单个内联节点，携带当前累积的装饰标记 */
    private void renderDocxInlineNode(Node node, XWPFParagraph para, boolean bold, boolean italic) {
        if (node instanceof Text text) {
            String literal = text.getLiteral();
            if (!literal.isEmpty()) {
                XWPFRun r = para.createRun();
                r.setText(literal);
                if (bold) r.setBold(true);
                if (italic) r.setItalic(true);
            }
        } else if (node instanceof Code code) {
            XWPFRun r = para.createRun();
            r.setFontFamily("Consolas");
            r.setFontSize(10);
            r.setText(code.getLiteral());
            if (bold) r.setBold(true);
            if (italic) r.setItalic(true);
        } else if (node instanceof SoftLineBreak) {
            XWPFRun r = para.createRun();
            r.addBreak();
        } else if (node instanceof StrongEmphasis) {
            // 嵌套 bold；若已在 bold 中则传递 true
            Node child = node.getFirstChild();
            while (child != null) {
                renderDocxInlineNode(child, para, true, italic);
                child = child.getNext();
            }
        } else if (node instanceof Emphasis) {
            Node child = node.getFirstChild();
            while (child != null) {
                renderDocxInlineNode(child, para, bold, true);
                child = child.getNext();
            }
        } else if (node instanceof Link link) {
            // 渲染链接文本，加蓝色
            Node child = link.getFirstChild();
            while (child != null) {
                renderDocxInlineNode(child, para, bold, italic);
                child = child.getNext();
            }
        } else {
            // 兜底：递归处理未知节点的子节点
            Node child = node.getFirstChild();
            while (child != null) {
                renderDocxInlineNode(child, para, bold, italic);
                child = child.getNext();
            }
        }
    }

    // ---------- DOCX 列表 ----------

    private void renderDocxBulletList(BulletList list, XWPFDocument doc) {
        Node child = list.getFirstChild();
        while (child != null) {
            if (child instanceof ListItem item) {
                boolean first = true;
                Node pChild = item.getFirstChild();
                while (pChild != null) {
                    if (pChild instanceof Paragraph) {
                        XWPFParagraph p = doc.createParagraph();
                        p.setIndentationLeft(480);
                        p.setSpacingAfter(60);
                        if (first) {
                            XWPFRun bullet = p.createRun();
                            bullet.setText("• ");
                            bullet.setFontSize(12);
                            first = false;
                        }
                        buildDocxInline(pChild, p);
                    }
                    pChild = pChild.getNext();
                }
            }
            child = child.getNext();
        }
    }

    private void renderDocxOrderedList(OrderedList list, XWPFDocument doc, int start) {
        int counter = start;
        Node child = list.getFirstChild();
        while (child != null) {
            if (child instanceof ListItem item) {
                boolean first = true;
                Node pChild = item.getFirstChild();
                while (pChild != null) {
                    if (pChild instanceof Paragraph) {
                        XWPFParagraph p = doc.createParagraph();
                        p.setIndentationLeft(480);
                        p.setSpacingAfter(60);
                        if (first) {
                            XWPFRun num = p.createRun();
                            num.setText(counter + ". ");
                            first = false;
                        }
                        buildDocxInline(pChild, p);
                    }
                    pChild = pChild.getNext();
                }
                counter++;
            }
            child = child.getNext();
        }
    }

    // ---------- DOCX 代码块 ----------

    private void renderDocxCodeBlock(XWPFDocument doc, String code) {
        // 上间距
        {
            XWPFParagraph spacer = doc.createParagraph();
            spacer.setSpacingAfter(0);
            spacer.setSpacingBefore(120);
        }

        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(0);
        p.setSpacingAfter(0);
        p.setIndentationLeft(240);
        p.setIndentationRight(240);
        // 浅灰背景
        p.getCTP().getPPr().addNewShd().setFill("F0F2F4");

        // 按行添加，才能自动换行时保持一致样式
        String[] lines = code.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                XWPFRun br = p.createRun();
                br.addBreak();
            }
            XWPFRun r = p.createRun();
            r.setFontFamily("Consolas");
            r.setFontSize(9);
            r.setText(lines[i]);
        }

        // 下间距
        {
            XWPFParagraph spacer = doc.createParagraph();
            spacer.setSpacingBefore(0);
            spacer.setSpacingAfter(120);
        }
    }

    // ---------- DOCX 引用块 ----------

    private void renderDocxBlockQuote(BlockQuote quote, XWPFDocument doc) {
        Node child = quote.getFirstChild();
        while (child != null) {
            if (child instanceof Paragraph para) {
                XWPFParagraph p = doc.createParagraph();
                p.setIndentationLeft(480);
                p.setSpacingAfter(120);
                // 左侧灰色竖线效果：加左边框（左缩进 + 左边距着色）
                // 用灰色文字 + 斜体模拟引用风格
                buildDocxInline(para, p);
                // 把整段设成斜体 + 灰色
                for (XWPFRun r : p.getRuns()) {
                    r.setItalic(true);
                    r.setColor("5A6A7A");
                }
            } else {
                // 引用内可能有嵌套块（如嵌套引用）
                renderDocxBlock(child, doc);
            }
            child = child.getNext();
        }
    }

    // ========================================================================
    //  PDF 渲染
    // ========================================================================

    private byte[] convertToPdf(Node document) throws IOException {
        com.lowagie.text.Document pdfDoc = new com.lowagie.text.Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        com.lowagie.text.pdf.PdfWriter.getInstance(pdfDoc, out);
        pdfDoc.open();
        renderPdfBlocks(document, pdfDoc);
        pdfDoc.close();
        return out.toByteArray();
    }

    private void renderPdfBlocks(Node parent, com.lowagie.text.Document pdfDoc) {
        Node child = parent.getFirstChild();
        while (child != null) {
            renderPdfBlock(child, pdfDoc);
            child = child.getNext();
        }
    }

    private void renderPdfBlock(Node node, com.lowagie.text.Document pdfDoc) {
        try {
            if (node instanceof Heading heading) {
                String text = getPlainText(heading);
                int size = switch (heading.getLevel()) {
                    case 1 -> 22; case 2 -> 18; case 3 -> 15; default -> 13;
                };
                var p = new com.lowagie.text.Paragraph(text,
                        com.lowagie.text.FontFactory.getFont(
                                com.lowagie.text.FontFactory.HELVETICA_BOLD, size, new Color(0x2C, 0x3E, 0x50)));
                p.setSpacingBefore(16);
                p.setSpacingAfter(8);
                pdfDoc.add(p);

            } else if (node instanceof Paragraph para) {
                if (para.getParent() instanceof ListItem) return;
                String text = getPlainText(para);
                var p = new com.lowagie.text.Paragraph(text,
                        com.lowagie.text.FontFactory.getFont(
                                com.lowagie.text.FontFactory.HELVETICA, 11));
                p.setSpacingAfter(6);
                pdfDoc.add(p);

            } else if (node instanceof BulletList list) {
                renderPdfBulletList(list, pdfDoc);

            } else if (node instanceof OrderedList list) {
                int start = list.getStartNumber();
                renderPdfOrderedList(list, pdfDoc, start);

            } else if (node instanceof FencedCodeBlock code) {
                renderPdfCodeBlock(pdfDoc, code.getLiteral());

            } else if (node instanceof IndentedCodeBlock code) {
                renderPdfCodeBlock(pdfDoc, code.getLiteral());

            } else if (node instanceof BlockQuote quote) {
                Node qc = quote.getFirstChild();
                while (qc != null) {
                    if (qc instanceof Paragraph qp) {
                        String text = getPlainText(qp);
                        var p = new com.lowagie.text.Paragraph(text,
                                com.lowagie.text.FontFactory.getFont(
                                        com.lowagie.text.FontFactory.HELVETICA, 11,
                                        com.lowagie.text.Font.ITALIC, new Color(0x5A, 0x6A, 0x7A)));
                        p.setIndentationLeft(40);
                        p.setSpacingAfter(6);
                        pdfDoc.add(p);
                    } else {
                        renderPdfBlock(qc, pdfDoc);
                    }
                    qc = qc.getNext();
                }

            } else if (node instanceof ThematicBreak) {
                var p = new com.lowagie.text.Paragraph("─".repeat(60),
                        com.lowagie.text.FontFactory.getFont(
                                com.lowagie.text.FontFactory.HELVETICA, 8, new Color(0xCC, 0xCC, 0xCC)));
                p.setSpacingBefore(8);
                p.setSpacingAfter(8);
                pdfDoc.add(p);
            }
        } catch (com.lowagie.text.DocumentException e) {
            throw new RuntimeException("PDF 渲染失败", e);
        }
    }

    private void renderPdfBulletList(BulletList list, com.lowagie.text.Document pdfDoc)
            throws com.lowagie.text.DocumentException {
        Node child = list.getFirstChild();
        while (child != null) {
            if (child instanceof ListItem item) {
                String text = "• " + getPlainText(item);
                var p = new com.lowagie.text.Paragraph(text,
                        com.lowagie.text.FontFactory.getFont(
                                com.lowagie.text.FontFactory.HELVETICA, 11));
                p.setIndentationLeft(24);
                p.setSpacingAfter(4);
                pdfDoc.add(p);
            }
            child = child.getNext();
        }
    }

    private void renderPdfOrderedList(OrderedList list, com.lowagie.text.Document pdfDoc, int start)
            throws com.lowagie.text.DocumentException {
        int counter = start;
        Node child = list.getFirstChild();
        while (child != null) {
            if (child instanceof ListItem item) {
                String text = counter + ". " + getPlainText(item);
                var p = new com.lowagie.text.Paragraph(text,
                        com.lowagie.text.FontFactory.getFont(
                                com.lowagie.text.FontFactory.HELVETICA, 11));
                p.setIndentationLeft(24);
                p.setSpacingAfter(4);
                pdfDoc.add(p);
                counter++;
            }
            child = child.getNext();
        }
    }

    private void renderPdfCodeBlock(com.lowagie.text.Document pdfDoc, String code)
            throws com.lowagie.text.DocumentException {
        com.lowagie.text.Paragraph p = new com.lowagie.text.Paragraph(code,
                com.lowagie.text.FontFactory.getFont(
                        com.lowagie.text.FontFactory.COURIER, 9, new Color(0x33, 0x33, 0x33)));
        p.setIndentationLeft(24);
        p.setSpacingBefore(8);
        p.setSpacingAfter(8);
        p.setLeading(12);
        pdfDoc.add(p);
    }

    // ========================================================================
    //  PPTX 渲染 — 逐块构建段落，保留结构
    // ========================================================================

    private byte[] convertToPptx(Node document) throws IOException {
        XMLSlideShow ppt = new XMLSlideShow();
        ppt.setPageSize(new java.awt.Dimension(960, 540));
        renderPptxDump(document, ppt);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ppt.write(out);
        ppt.close();
        return out.toByteArray();
    }

    /** 将 MD 按 H1/H2 分页，每页独立标题 + 逐块正文 */
    private void renderPptxDump(Node node, XMLSlideShow ppt) {
        // 第一阶段：按 H1/H2 分组为幻灯片
        List<List<Node>> slides = buildPptxSlides(node);

        // 第二阶段：渲染每页
        for (List<Node> slideNodes : slides) {
            renderOneSlide(ppt, slideNodes);
        }
    }

    /** 按 H1/H2 拆分内容为幻灯片 */
    private List<List<Node>> buildPptxSlides(Node document) {
        List<List<Node>> slides = new ArrayList<>();
        List<Node> currentSlide = null;

        Node child = document.getFirstChild();
        while (child != null) {
            if (child instanceof Heading h && h.getLevel() <= 2) {
                currentSlide = new ArrayList<>();
                currentSlide.add(child);
                slides.add(currentSlide);
            } else if (currentSlide != null) {
                currentSlide.add(child);
            }
            child = child.getNext();
        }

        // 无标题时整篇作为一页
        if (slides.isEmpty()) {
            slides.add(new ArrayList<>());
            child = document.getFirstChild();
            while (child != null) {
                slides.get(0).add(child);
                child = child.getNext();
            }
        }
        return slides;
    }

    /** 渲染单页幻灯片 */
    private void renderOneSlide(XMLSlideShow ppt, List<Node> slideNodes) {
        XSLFSlide slide = ppt.createSlide();

        // 提取标题，收集正文块
        String title = "";
        List<Node> bodyBlocks = new ArrayList<>();
        for (Node n : slideNodes) {
            if (n instanceof Heading h && h.getLevel() <= 2) {
                title = getPlainText(h);
            } else if (n instanceof Paragraph p && p.getParent() instanceof ListItem) {
                // ListItem 内的 Paragraph 由列表处理器处理
            } else {
                bodyBlocks.add(n);
            }
        }

        // ---- 标题 ----
        if (!title.isEmpty()) {
            XSLFTextBox titleBox = slide.createTextBox();
            titleBox.setAnchor(new java.awt.Rectangle(50, 30, 860, 60));
            XSLFTextParagraph tp = titleBox.getTextParagraphs().get(0);
            tp.setTextAlign(TextParagraph.TextAlign.LEFT);
            XSLFTextRun tr = tp.addNewTextRun();
            tr.setText(title);
            tr.setFontSize(28.0);
            tr.setBold(true);
            tr.setFontColor(new java.awt.Color(0x2C, 0x3E, 0x50));
        }

        // ---- 正文 ----
        XSLFTextBox bodyBox = slide.createTextBox();
        int titleH = title.isEmpty() ? 20 : 90;
        bodyBox.setAnchor(new java.awt.Rectangle(50, titleH, 860, 540 - titleH - 20));
        bodyBox.setWordWrap(true);

        boolean isFirstBlock = true;
        for (Node block : bodyBlocks) {
            isFirstBlock = renderPptxBlock(block, bodyBox, isFirstBlock);
        }
    }

    /** 将单个块级节点渲染为 PPTX 段落，返回下一个段落是否为"首个" */
    private boolean renderPptxBlock(Node node, XSLFTextBox bodyBox, boolean isFirst) {
        if (node instanceof Paragraph para) {
            return renderPptxParagraph(bodyBox, getPlainText(para), isFirst,
                    run -> { run.setFontSize(14.0); });
        }

        if (node instanceof Heading h) {
            String text = getPlainText(h);
            if (text.isEmpty()) return isFirst;
            int size = switch (h.getLevel()) {
                case 3 -> 18; case 4 -> 16; default -> 14;
            };
            return renderPptxParagraph(bodyBox, text, isFirst,
                    run -> { run.setFontSize(size); run.setBold(true);
                             run.setFontColor(new java.awt.Color(0x2C, 0x3E, 0x50)); });
        }

        if (node instanceof BulletList list) {
            Node item = list.getFirstChild();
            while (item != null) {
                if (item instanceof ListItem li) {
                    String text = getPlainText(li);
                    if (!text.isEmpty()) {
                        String display = "•  " + text;
                        isFirst = renderPptxParagraph(bodyBox, display, isFirst,
                                run -> { run.setFontSize(13.0);
                                         run.setFontColor(new java.awt.Color(0x44, 0x44, 0x44)); });
                    }
                }
                item = item.getNext();
            }
            return isFirst;
        }

        if (node instanceof OrderedList list) {
            int counter = list.getStartNumber() != null ? list.getStartNumber() : 1;
            Node item = list.getFirstChild();
            while (item != null) {
                if (item instanceof ListItem li) {
                    String text = getPlainText(li);
                    if (!text.isEmpty()) {
                        String display = counter + ".  " + text;
                        isFirst = renderPptxParagraph(bodyBox, display, isFirst,
                                run -> { run.setFontSize(13.0);
                                         run.setFontColor(new java.awt.Color(0x44, 0x44, 0x44)); });
                        counter++;
                    }
                }
                item = item.getNext();
            }
            return isFirst;
        }

        if (node instanceof FencedCodeBlock code) {
            String text = code.getLiteral();
            if (text.isBlank()) return isFirst;
            return renderPptxParagraph(bodyBox, text, isFirst,
                    run -> { run.setFontSize(9.0); run.setFontFamily("Consolas");
                             run.setFontColor(new java.awt.Color(0x33, 0x33, 0x33));
                             ((XSLFTextParagraph)run.getParentParagraph()).setIndent(24.0); });
        }

        if (node instanceof IndentedCodeBlock code) {
            String text = code.getLiteral();
            if (text.isBlank()) return isFirst;
            return renderPptxParagraph(bodyBox, text, isFirst,
                    run -> { run.setFontSize(9.0); run.setFontFamily("Consolas");
                             run.setFontColor(new java.awt.Color(0x33, 0x33, 0x33));
                             ((XSLFTextParagraph)run.getParentParagraph()).setIndent(24.0); });
        }

        if (node instanceof BlockQuote quote) {
            Node qc = quote.getFirstChild();
            while (qc != null) {
                if (qc instanceof Paragraph qp) {
                    String text = getPlainText(qp);
                    if (!text.isEmpty()) {
                        isFirst = renderPptxParagraph(bodyBox, text, isFirst,
                                run -> { run.setFontSize(13.0); run.setItalic(true);
                                         run.setFontColor(new java.awt.Color(0x66, 0x77, 0x88));
                                         ((XSLFTextParagraph)run.getParentParagraph()).setIndent(36.0); });
                    }
                }
                qc = qc.getNext();
            }
            return isFirst;
        }

        // ThematicBreak / 其他 → 跳过
        return isFirst;
    }

    /**
     * 向 bodyBox 追加一段文本
     * @return false（后续段落不再为"首个"）
     */
    private boolean renderPptxParagraph(XSLFTextBox bodyBox, String text,
                                         boolean isFirst,
                                         java.util.function.Consumer<XSLFTextRun> styler) {
        XSLFTextParagraph tp = isFirst
                ? bodyBox.getTextParagraphs().get(0)
                : bodyBox.addNewTextParagraph();
        tp.setTextAlign(TextParagraph.TextAlign.LEFT);
        tp.setSpaceAfter(4.0);
        XSLFTextRun run = tp.addNewTextRun();
        run.setText(text);
        styler.accept(run);
        return false;
    }

    // ========================================================================
    //  文本提取工具（用于 PDF / PPTX 等不支持内联格式的场景）
    // ========================================================================

    /**
     * 收集节点下的纯文本，保留简单的结构标记
     */
    private void collectText(Node node, StringBuilder sb) {
        if (node instanceof Text text) {
            sb.append(text.getLiteral());
        } else if (node instanceof Code code) {
            sb.append(code.getLiteral());
        } else if (node instanceof SoftLineBreak) {
            sb.append("\n");
        } else if (node instanceof HardLineBreak) {
            sb.append("\n");
        } else if (node instanceof Heading heading) {
            for (Node c = heading.getFirstChild(); c != null; c = c.getNext()) {
                collectText(c, sb);
            }
            sb.append("\n\n");
        } else if (node instanceof Paragraph) {
            if (node.getParent() instanceof ListItem) {
                // ListItem 内的 Paragraph 不加额外空行
                for (Node c = node.getFirstChild(); c != null; c = c.getNext()) {
                    collectText(c, sb);
                }
            } else {
                for (Node c = node.getFirstChild(); c != null; c = c.getNext()) {
                    collectText(c, sb);
                }
                sb.append("\n\n");
            }
        } else if (node instanceof ListItem) {
            sb.append("  • ");
            for (Node c = node.getFirstChild(); c != null; c = c.getNext()) {
                collectText(c, sb);
            }
            sb.append("\n");
        } else if (node instanceof FencedCodeBlock codeBlock) {
            sb.append(codeBlock.getLiteral());
            if (!codeBlock.getLiteral().endsWith("\n")) sb.append("\n");
            sb.append("\n");
        } else if (node instanceof IndentedCodeBlock codeBlock) {
            sb.append(codeBlock.getLiteral());
            if (!codeBlock.getLiteral().endsWith("\n")) sb.append("\n");
            sb.append("\n");
        } else if (node instanceof ThematicBreak) {
            sb.append("───\n\n");
        } else if (node instanceof BlockQuote) {
            for (Node c = node.getFirstChild(); c != null; c = c.getNext()) {
                collectText(c, sb);
            }
        } else {
            Node child = node.getFirstChild();
            while (child != null) {
                collectText(child, sb);
                child = child.getNext();
            }
        }
    }

    private String getPlainText(Node node) {
        StringBuilder sb = new StringBuilder();
        collectText(node, sb);
        return sb.toString().trim();
    }

    private String getPlainTextWithNewline(Node node) {
        StringBuilder sb = new StringBuilder();
        collectText(node, sb);
        String result = sb.toString();
        // 保留尾部换行
        while (result.endsWith("\n")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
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
