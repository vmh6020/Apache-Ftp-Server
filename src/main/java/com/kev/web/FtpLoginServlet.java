package com.kev.web;

import com.kev.service.FtpConnector;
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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/login")
public class FtpLoginServlet extends HttpServlet {
    private DataSource dataSource;

    // Hàm này được gọi một lần khi servlet khởi tạo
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (isValidUser(username, password)) {
            // Lưu thông tin user vào session để tái sử dụng
            HttpSession session = request.getSession();
            session.setAttribute("ftpUsername", username);
            session.setAttribute("ftpPassword", password);

            // Gọi FtpConnector -> tạo ra người dùng ảo, để lấy danh sách file
            List<String> files = FtpConnector.listFiles("localhost", 2221, username, password);

            // Đưa danh sách file vào request để JSP hiển thị
            request.setAttribute("files", files);

            // Forward sang ftp.jsp
            request.getRequestDispatcher("/ftp.jsp").forward(request, response);

        } else {
            //  Sai tài khoản, quay về index.jsp và báo lỗi
            request.setAttribute("login-error", "Sai tài khoản hoặc mật khẩu FTP!");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }
    // Trong file FtpLoginServlet.java

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        // kiểm tra xem đã có session chưa
        HttpSession session = request.getSession(false); // false: không tạo session mới nếu chưa có

        // Nếu có session rồi -> đã đăng nhâập -> được phép uploadfile tiếp
        if (session != null && session.getAttribute("ftpUsername") != null) {

            // Lấy lại username/password từ thẻ
            String username = (String) session.getAttribute("ftpUsername");
            String password = (String) session.getAttribute("ftpPassword");

            // Thực hiện lại y hệt công việc kiểm kê
            List<String> files = FtpConnector.listFiles("localhost", 2221, username, password);
            request.setAttribute("files", files);

            // đưa lại về ftp.jsp để xem file
            request.getRequestDispatcher("/ftp.jsp").forward(request, response);

        } else {
            // Ko có session?, nhót về cổng chính để đăng nhập lại
            response.sendRedirect("index.jsp");
        }
    }
    boolean isValidUser(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false;
        }

        String storedHashedPassword = null;

        // Câu lệnh SQL để lấy mật khẩu đã mã hóa từ DB
        String sql = "SELECT userpassword FROM ftp_users WHERE username = ? AND enabled = true";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    storedHashedPassword = rs.getString("userpassword");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        // Nếu không tìm thấy user hoặc không lấy được mật khẩu
        if (storedHashedPassword == null) {
            return false;
        }
        // Mã hóa  MD5
        String inputHashedPassword = DigestUtils.md5Hex(password);

        // So sánh mk DB và mk vừa mã hóa
        return storedHashedPassword.equalsIgnoreCase(inputHashedPassword);
    }

}
