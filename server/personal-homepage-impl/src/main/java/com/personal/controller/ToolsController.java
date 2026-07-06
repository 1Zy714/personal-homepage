package com.personal.controller;

import com.personal.common.Result;
import com.personal.dto.tools.ExcelExtractRequest;
import com.personal.dto.tools.ExcelExtractResponse;
import com.personal.dto.tools.TimestampRequest;
import com.personal.dto.tools.TimestampResponse;
import com.personal.service.TempFileService;
import com.personal.service.ToolsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

/**
 * 工具控制器 —— 时间戳转换、文档转换、Excel 提取
 */
@RestController
@RequestMapping("/api/tools")
public class ToolsController {

    private static final Logger log = LoggerFactory.getLogger(ToolsController.class);

    private final ToolsService toolsService;
    private final TempFileService tempFileService;

    public ToolsController(ToolsService toolsService, TempFileService tempFileService) {
        this.toolsService = toolsService;
        this.tempFileService = tempFileService;
    }

    /**
     * 时间戳转换（双向）
     */
    @PostMapping("/timestamp")
    public Result<TimestampResponse> convertTimestamp(@RequestBody TimestampRequest request) {
        log.info("时间戳转换: value={}, type={}, format={}",
                request.getValue(), request.getType(), request.getFormat());
        TimestampResponse response = toolsService.convertTimestamp(
                request.getValue(), request.getType(), request.getFormat());
        return Result.success(response);
    }

    /**
     * MD 文档格式转换（docx / pdf / pptx）
     */
    @PostMapping("/convert")
    public ResponseEntity<byte[]> convertDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("targetFormat") String targetFormat) {
        log.info("文档转换: file={}, size={}, target={}", file.getOriginalFilename(), file.getSize(), targetFormat);

        try {
            byte[] result = toolsService.convertDocument(file, targetFormat);

            String ext = switch (targetFormat.toLowerCase()) {
                case "docx" -> "docx";
                case "pdf" -> "pdf";
                case "pptx" -> "pptx";
                default -> targetFormat;
            };

            String originalName = file.getOriginalFilename();
            String baseName = originalName != null && originalName.contains(".")
                    ? originalName.substring(0, originalName.lastIndexOf('.'))
                    : "document";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename(baseName + "." + ext, StandardCharsets.UTF_8)
                    .build());
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(result.length);

            return ResponseEntity.ok().headers(headers).body(result);
        } catch (Exception e) {
            log.error("文档转换失败", e);
            return ResponseEntity.badRequest().body(("转换失败: " + e.getMessage()).getBytes());
        }
    }

    /**
     * Excel 数据提取
     */
    @PostMapping("/excel/extract")
    public Result<ExcelExtractResponse> extractExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "sheetName", required = false) String sheetName,
            @RequestParam("includeColumns") String includeColumns,
            @RequestParam(value = "rowRange", required = false) String rowRange,
            @RequestParam(value = "formatTemplate", required = false) String formatTemplate) {
        log.info("Excel 提取: file={}, sheet={}, columns={}, rows={}",
                file.getOriginalFilename(), sheetName, includeColumns, rowRange);

        try {
            ExcelExtractResponse response = toolsService.extractExcel(
                    file, sheetName, includeColumns, rowRange, formatTemplate);
            return Result.success(response);
        } catch (Exception e) {
            log.error("Excel 提取失败", e);
            return Result.error(400, "提取失败: " + e.getMessage());
        }
    }

    /**
     * AI 聊天文件上传 —— 上传后返回文件 ID，AI 工具可通过 ID 处理
     */
    @PostMapping("/upload")
    public Result<UploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileId = tempFileService.save(file);
            return Result.success(new UploadResponse(fileId, file.getOriginalFilename(), file.getSize()));
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.error(400, "上传失败: " + e.getMessage());
        }
    }

    /** 上传响应 */
    public record UploadResponse(String fileId, String originalName, long size) {}
}
