package com.kev.web;

import com.kev.service.FtpConnector;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;

@WebServlet("/upload")
@MultipartConfig // cho phép servlet xử lý upload file
public class FtpUploadServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        // Lấy user/pass từ session
        String username = (String) request.getSession().getAttribute("ftpUsername");
        String password = (String) request.getSession().getAttribute("ftpPassword");

        if (username == null || password == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        // Lấy file upload từ form
        Part filePart = request.getPart("file"); // input name="file" -> nhận được kiện hàng (obj) chứa toàn bộ thông tin file
        String fileName = filePart.getSubmittedFileName(); //laaysa filename từ kiện hàng

        try (InputStream input = filePart.getInputStream()) { //lấy luồng dữ liệu từ kiện hàng -> cho vào input
            FtpConnector.uploadFile("localhost", 2221, username, password, fileName, input);
        } catch (IOException e) {
            throw new ServletException("Upload thất bại: " + e.getMessage(), e);
        }
        // Sau khi upload xong, quay lại ftp.jsp để thấy file mới
        response.sendRedirect("login"); // gửi yêu cầu get, gọi lại login servlet để refresh danh sách file
    }
}
