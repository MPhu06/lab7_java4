package poly.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;

public class RestIO {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Đọc chuỗi JSON gửi từ client trong body của request.
     */
    public static String readJson(HttpServletRequest req) throws IOException {
        req.setCharacterEncoding("UTF-8");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    /**
     * Ghi chuỗi JSON về client với UTF-8 và Content-Type application/json.
     */
    public static void writeJson(HttpServletResponse resp, String json) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");
        resp.getWriter().print(json);
        resp.getWriter().flush();
    }

    /**
     * Đọc JSON từ request và chuyển thành Java Object.
     */
    public static <T> T readObject(HttpServletRequest req, Class<T> clazz) throws IOException {
        String json = readJson(req);
        return mapper.readValue(json, clazz);
    }

    /**
     * Chuyển Java Object thành JSON và gửi về client.
     */
    public static void writeObject(HttpServletResponse resp, Object data) throws IOException {
        String json = mapper.writeValueAsString(data);
        writeJson(resp, json);
    }

    /**
     * Gửi đối tượng JSON rỗng {} về client.
     */
    public static void writeEmptyObject(HttpServletResponse resp) throws IOException {
        writeJson(resp, "{}");
    }
}
