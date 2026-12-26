package com.enterprise.ems.web;

import com.enterprise.ems.dao.EmployeeDao;
import com.enterprise.ems.model.Employee;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/employees")
public class EmployeeUiServlet extends HttpServlet {

    private final EmployeeDao dao = new EmployeeDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String editId = req.getParameter("editId");
            if (editId != null && !editId.isEmpty()) {
                req.setAttribute("editEmployee", dao.findById(Integer.parseInt(editId)));
            }
            req.setAttribute("employees", dao.findAll());
            req.setAttribute("serverInfo", getServletContext().getServerInfo());
            req.getRequestDispatcher("/WEB-INF/views/employees.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Database error loading employees", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("delete".equals(action)) {
                dao.delete(Integer.parseInt(req.getParameter("id")));
            } else if ("update".equals(action)) {
                Employee emp = new Employee(
                        Integer.parseInt(req.getParameter("id")),
                        req.getParameter("fullName"),
                        req.getParameter("email"),
                        req.getParameter("department"),
                        req.getParameter("role")
                );
                dao.update(emp);
            } else {
                Employee emp = new Employee(
                        0,
                        req.getParameter("fullName"),
                        req.getParameter("email"),
                        req.getParameter("department"),
                        req.getParameter("role")
                );
                dao.create(emp);
            }
            resp.sendRedirect(req.getContextPath() + "/employees");
        } catch (SQLException e) {
            throw new ServletException("Database error processing employee action", e);
        }
    }
}
