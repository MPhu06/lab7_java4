package poly.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/bai1/employee")
public class Bai1JsonServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");
        String json = "{\"manv\":\"TeoNV\",\"hoTen\":\"Nguyễn Văn Tèo\",\"gioiTinh\":true,\"luong\":950.5}";
        resp.getWriter().print(json);
        resp.getWriter().flush();
    }
}
