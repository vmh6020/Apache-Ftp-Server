package com.kev.web;

import com.kev.service.FtpConnector;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/download")
public class FtpDownloadServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        // Lấy tên file từ query string (?file=abc.txt)
        String fileName = request.getParameter("file");
        if (fileName == null || fileName.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu tên file cần tải");
            return;
        }

        // Lấy user/pass đã lưu trong session (sau khi login)
        String username = (String) request.getSession().getAttribute("ftpUsername");
        String password = (String) request.getSession().getAttribute("ftpPassword");

        if (username == null || password == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        // Thiết lập header tải file
        response.setContentType("application/octet-stream"); //báo cho trình duyệt đây l luồng dữ liệu byte thô, không phải file văn bản hay hình ảnh, không trưng baày -> tiêu chuẩn an toàn báo cho trình duệt đây là quá trình tải file
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        //name: nhãn do mình từ đặt, value: attachment -> xử lý file như một file đính kèm -> kích hoạt của sổ pop up save as
        // và sau khi mở của sổ save as: gợi ý người dùng filename đã set sẵn filename = filename...
        
        // Gọi FtpConnector để tải file
        try {
            FtpConnector.downloadFile("localhost", 2221, username, password, fileName, response.getOutputStream());
        } catch (IOException e) {
            throw new ServletException("Không thể tải file từ FTP: " + e.getMessage(), e);
        }
    }
}
