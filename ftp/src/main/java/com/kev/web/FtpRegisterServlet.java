package com.kev.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.codec.digest.DigestUtils;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/register")
public class FtpRegisterServlet extends HttpServlet {
    private DataSource dataSource;
    @Override
    public void init() throws ServletException { //automatically run
        try {
            // Lấy DataSource đã được cấu hình trong context.xml
            InitialContext initContext = new InitialContext();
            Context envContext = (Context) initContext.lookup("java:comp/env");
            dataSource = (DataSource) envContext.lookup("jdbc/myWebAppDB");
        } catch (Exception e) {
            throw new ServletException("Không thể khởi tạo DataSource", e);
        }
    }
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String userpassword = DigestUtils.md5Hex(password);
        String homedirectory = "D:\\Programming\\Java\\FPT-Internship\\ApacheFTP\\apache-ftpserver-1.2.1\\res\\home" + username;
        boolean enabled = true;
        boolean writepermission = false;
        if (isUsernameTaken(username)) {
            request.setAttribute("register-error", "Tên người dùng '" + username + "' đã tồn tại!");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }
        String sql = "INSERT INTO ftp_users (username, userpassword, homedirectory, enabled, writepermission) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);) {
            ps.setString(1, username);
            ps.setString(2, userpassword);
            ps.setString(3, homedirectory);
            ps.setBoolean(4, enabled);
            ps.setBoolean(5, writepermission);
            ps.executeUpdate();
            HttpSession session = request.getSession();
            session.setAttribute("register-success", "Đăng kí thành công ✅! Bạn có thể login 🧑‍💻!");
            response.sendRedirect("index.jsp");
        } catch (SQLException e) {
            e.printStackTrace();
            request.removeAttribute("login-error");
            request.setAttribute("register-error", "Lỗi hệ thống, không thể đăng ký!");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
    private boolean isUsernameTaken(String username) {
        String sql = "SELECT username FROM ftp_users WHERE username = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (var rs = ps.executeQuery()) {
                return rs.next(); // Nếu rs.next() là true, nghĩa là tìm thấy => username đã tồn tại
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Trong trường hợp lỗi, an toàn nhất là coi như username đã tồn tại để tránh tạo trùng
            return true;
        }
    }
}

