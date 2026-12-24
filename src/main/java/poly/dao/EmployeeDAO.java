package poly.dao;

import poly.model.Employee;
import poly.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> findAll() throws SQLException {
        String sql = "SELECT Id, Name, Gender, Salary FROM Employees ORDER BY Id";
        List<Employee> list = new ArrayList<>();
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Employee findById(String id) throws SQLException {
        String sql = "SELECT Id, Name, Gender, Salary FROM Employees WHERE Id = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Employee create(Employee emp) throws SQLException {
        String sql = "INSERT INTO Employees (Id, Name, Gender, Salary) VALUES (?, ?, ?, ?)";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getId());
            ps.setString(2, emp.getName());
            ps.setBoolean(3, emp.isGender());
            ps.setDouble(4, emp.getSalary());
            ps.executeUpdate();
        }
        return emp;
    }

    public int update(Employee emp) throws SQLException {
        String sql = "UPDATE Employees SET Name = ?, Gender = ?, Salary = ? WHERE Id = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getName());
            ps.setBoolean(2, emp.isGender());
            ps.setDouble(3, emp.getSalary());
            ps.setString(4, emp.getId());
            return ps.executeUpdate();
        }
    }

    public int delete(String id) throws SQLException {
        String sql = "DELETE FROM Employees WHERE Id = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate();
        }
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getString("Id"),
                rs.getString("Name"),
                rs.getBoolean("Gender"),
                rs.getDouble("Salary")
        );
    }
}
