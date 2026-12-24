package poly.servlet;

import poly.dao.EmployeeDAO;
import poly.model.Employee;
import poly.util.RestIO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/employees/*")
public class EmployeeRestServlet extends HttpServlet {
    private final EmployeeDAO dao = new EmployeeDAO();

    /**
     * Lấy ID nhân viên từ pathInfo, xử lý an toàn null và dấu '/' ở đầu/cuối.
     */
    private String extractId(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) {
            return null;
        }
        String trimmed = pathInfo.replaceAll("^/+|/+$", "");
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void sendDbError(HttpServletResponse resp, SQLException e) throws IOException {
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        RestIO.writeObject(resp, Map.of("error", e.getMessage()));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String id = extractId(req);
        try {
            if (id == null) {
                RestIO.writeObject(resp, dao.findAll());
                return;
            }
            Employee emp = dao.findById(id);
            if (emp == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                RestIO.writeEmptyObject(resp);
                return;
            }
            RestIO.writeObject(resp, emp);
        } catch (SQLException e) {
            sendDbError(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Employee emp = RestIO.readObject(req, Employee.class);
        if (emp == null || emp.getId() == null || emp.getId().trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            RestIO.writeEmptyObject(resp);
            return;
        }
        emp.setId(emp.getId().trim());
        try {
            dao.create(emp);
            RestIO.writeObject(resp, emp);
        } catch (SQLException e) {
            sendDbError(resp, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String id = extractId(req);
        if (id == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            RestIO.writeEmptyObject(resp);
            return;
        }
        Employee emp = RestIO.readObject(req, Employee.class);
        emp.setId(id);
        try {
            int updated = dao.update(emp);
            if (updated == 0) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
            RestIO.writeEmptyObject(resp);
        } catch (SQLException e) {
            sendDbError(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String id = extractId(req);
        if (id == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            RestIO.writeEmptyObject(resp);
            return;
        }
        try {
            int deleted = dao.delete(id);
            if (deleted == 0) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
            RestIO.writeEmptyObject(resp);
        } catch (SQLException e) {
            sendDbError(resp, e);
        }
    }
}
