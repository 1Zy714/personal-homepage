package com.personal.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 临时文件存储服务 —— AI 聊天中上传的文件临时存储，30分钟后自动清理。
 */
@Service
public class TempFileService {

    private static final Logger log = LoggerFactory.getLogger(TempFileService.class);

    private final Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"), "ai-uploads");

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(tempDir);
        // 每小时清理过期文件
        Executors.newSingleThreadScheduledExecutor()
                .scheduleAtFixedRate(this::cleanup, 1, 1, TimeUnit.HOURS);
    }

    /**
     * 保存上传文件，返回文件 ID
     */
    public String save(MultipartFile file) throws IOException {
        String fileId = UUID.randomUUID().toString().substring(0, 12);
        Path target = tempDir.resolve(fileId);
        Files.copy(file.getInputStream(), target);
        // 同时保存原始文件名信息
        Files.writeString(tempDir.resolve(fileId + ".meta"), file.getOriginalFilename() + "\n" + file.getSize());
        log.info("文件已暂存: fileId={}, name={}, size={}", fileId, file.getOriginalFilename(), file.getSize());
        return fileId;
    }

    /**
     * 读取文件内容
     */
    public byte[] read(String fileId) throws IOException {
        Path path = tempDir.resolve(fileId);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("文件不存在或已过期: " + fileId);
        }
        return Files.readAllBytes(path);
    }

    /**
     * 获取原始文件名
     */
    public String getOriginalName(String fileId) throws IOException {
        Path meta = tempDir.resolve(fileId + ".meta");
        if (Files.exists(meta)) {
            return Files.readAllLines(meta).get(0);
        }
        return fileId;
    }

    /**
     * 清理超过30分钟的文件
     */
    private void cleanup() {
        long now = System.currentTimeMillis();
        long expireMs = 30 * 60 * 1000;
        try (var files = Files.list(tempDir)) {
            files.forEach(p -> {
                try {
                    if (Files.isRegularFile(p) && !p.toString().endsWith(".meta")) {
                        long lastMod = Files.getLastModifiedTime(p).toMillis();
                        if (now - lastMod > expireMs) {
                            Files.deleteIfExists(p);
                            Files.deleteIfExists(tempDir.resolve(p.getFileName() + ".meta"));
                            log.debug("清理过期文件: {}", p.getFileName());
                        }
                    }
                } catch (IOException ignored) {}
            });
        } catch (IOException ignored) {}
    }
}
