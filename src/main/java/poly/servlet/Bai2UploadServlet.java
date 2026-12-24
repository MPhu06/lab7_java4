package poly.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import poly.util.JdbcUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/bai2/upload")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,       // 10 MB
        maxRequestSize = 1024 * 1024 * 20     // 20 MB
)
public class Bai2UploadServlet extends HttpServlet {
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        Part part = req.getPart("file");
        if (part == null || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().print("{\"error\":\"Vui lòng chọn file để upload\"}");
            return;
        }

        String realPath = req.getServletContext().getRealPath("/uploads");
        Path uploadDir = realPath != null
                ? Paths.get(realPath)
                : Paths.get(System.getProperty("java.io.tmpdir"), "lab7-uploads");
        if (Files.notExists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        String fileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        Path targetFile = uploadDir.resolve(fileName);
        part.write(targetFile.toString());

        saveUploadLog(req.getParameter("employeeId"), fileName, part.getContentType(), part.getSize());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", fileName);
        result.put("type", part.getContentType());
        result.put("size", part.getSize());

        resp.getWriter().print(mapper.writeValueAsString(result));
        resp.getWriter().flush();
    }

    private void saveUploadLog(String employeeId, String fileName, String fileType, long fileSize) {
        String sql = "INSERT INTO UploadLogs (EmployeeId, FileName, FileType, FileSize) VALUES (?, ?, ?, ?)";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, (employeeId == null || employeeId.isBlank()) ? null : employeeId.trim());
            ps.setString(2, fileName);
            ps.setString(3, fileType != null ? fileType : "application/octet-stream");
            ps.setLong(4, fileSize);
            ps.executeUpdate();
        } catch (SQLException ignored) {
            // Không làm gián đoạn phản hồi upload nếu DB chưa cấu hình đúng
        }
    }
}
