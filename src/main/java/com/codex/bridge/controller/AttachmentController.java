package com.codex.bridge.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/attachments")
public class AttachmentController {
    private static final long MAX_IMAGE_BYTES = 20L * 1024 * 1024;
    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private final JdbcTemplate jdbc;

    public AttachmentController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/{relatedType}/{relatedId}")
    public String list(@PathVariable String relatedType, @PathVariable int relatedId, Model model) {
        requireRelatedRecord(relatedType, relatedId);
        model.addAttribute("title", "图片附件管理");
        model.addAttribute("relatedType", relatedType);
        model.addAttribute("relatedId", relatedId);
        model.addAttribute("attachments", jdbc.queryForList("""
            SELECT * FROM attachments WHERE related_type=? AND related_id=? ORDER BY uploaded_at DESC, id DESC
        """, relatedType, relatedId));
        return "attachments/list";
    }

    @PostMapping("/{relatedType}/{relatedId}")
    public String upload(@PathVariable String relatedType, @PathVariable int relatedId,
                         @RequestParam MultipartFile file, @RequestParam(required = false) String description,
                         RedirectAttributes redirect) {
        requireRelatedRecord(relatedType, relatedId);
        storeImage(relatedType, relatedId, file, description);
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "图片已上传。");
        return "redirect:/attachments/" + relatedType + "/" + relatedId;
    }

    /** Upload used by a periodic-inspection component row. The returned reference is written into item 19-4. */
    @PostMapping("/periodic-inspection/{inspectionId}/images")
    @ResponseBody
    public Map<String, Object> uploadPeriodicItemImage(@PathVariable int inspectionId,
                                                        @RequestParam MultipartFile file,
                                                        @RequestParam(required = false) String description) {
        requireRelatedRecord("periodic-inspection", inspectionId);
        Map<String, Object> attachment = storeImage("periodic-inspection", inspectionId, file, description);
        int id = ((Number) attachment.get("id")).intValue();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("reference", attachmentReference(id));
        response.put("fileName", attachment.get("file_name"));
        response.put("filePath", attachment.get("file_path"));
        response.put("deleteUrl", "/attachments/periodic-inspection/" + inspectionId + "/" + id);
        return response;
    }

    @DeleteMapping("/{relatedType}/{relatedId}/{attachmentId}")
    @ResponseBody
    public Map<String, Boolean> delete(@PathVariable String relatedType, @PathVariable int relatedId,
                                       @PathVariable int attachmentId) {
        requireRelatedRecord(relatedType, relatedId);
        List<Map<String, Object>> files = jdbc.queryForList("""
            SELECT file_path FROM attachments WHERE id=? AND related_type=? AND related_id=?
        """, attachmentId, relatedType, relatedId);
        if (files.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "未找到当前记录下的图片。");

        jdbc.update("DELETE FROM attachments WHERE id=? AND related_type=? AND related_id=?", attachmentId, relatedType, relatedId);
        deleteStoredFile(String.valueOf(files.get(0).get("file_path")));
        return Map.of("deleted", true);
    }

    private Map<String, Object> storeImage(String relatedType, int relatedId, MultipartFile file, String description) {
        validateImage(file);
        String extension = extension(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + "." + extension;
        Path uploadRoot = uploadRoot();
        Path target = uploadRoot.resolve(storedName).normalize();
        if (!target.startsWith(uploadRoot)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "无效的图片路径。");

        try {
            Files.createDirectories(uploadRoot);
            file.transferTo(target);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "图片保存失败，请重试。", ex);
        }

        Number id = new SimpleJdbcInsert(jdbc).withTableName("attachments")
            .usingColumns("related_type", "related_id", "file_name", "file_path", "file_type", "description")
            .usingGeneratedKeyColumns("id")
            .executeAndReturnKey(Map.of(
                "related_type", relatedType,
                "related_id", relatedId,
                "file_name", safeOriginalName(file.getOriginalFilename()),
                "file_path", "/uploads/" + storedName,
                "file_type", file.getContentType(),
                "description", description == null ? "" : description.trim()
            ));
        return jdbc.queryForMap("SELECT * FROM attachments WHERE id=?", id.intValue());
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择图片文件。");
        if (file.getSize() > MAX_IMAGE_BYTES) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "单张图片不能超过 20MB。");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String extension = extension(file.getOriginalFilename());
        if (!IMAGE_TYPES.contains(contentType) || !IMAGE_EXTENSIONS.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "仅支持 JPG、PNG、WEBP 图片。");
        }
    }

    private void requireRelatedRecord(String relatedType, int relatedId) {
        String table = switch (relatedType) {
            case "bridge" -> "bridges";
            case "basic-card" -> "bridge_basic_cards";
            case "initial-inspection" -> "initial_inspections";
            case "periodic-inspection" -> "periodic_inspections";
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "不支持的附件类型。");
        };
        Integer count = jdbc.queryForObject("SELECT COUNT(1) FROM " + table + " WHERE id=?", Integer.class, relatedId);
        if (count == null || count == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "关联记录不存在。");
    }

    private void deleteStoredFile(String filePath) {
        String name = Path.of(filePath).getFileName().toString();
        Path target = uploadRoot().resolve(name).normalize();
        if (!target.startsWith(uploadRoot())) return;
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // The database row is already gone; a leftover file can be cleaned up later without blocking deletion.
        }
    }

    private Path uploadRoot() {
        return Path.of("uploads").toAbsolutePath().normalize();
    }

    private String extension(String name) {
        if (name == null) return "";
        int position = name.lastIndexOf('.');
        return position < 0 ? "" : name.substring(position + 1).toLowerCase(Locale.ROOT);
    }

    private String safeOriginalName(String name) {
        String value = name == null ? "image" : name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        return value.isEmpty() ? "image" : value;
    }

    public static String attachmentReference(int id) {
        return "附件 #" + id;
    }
}
