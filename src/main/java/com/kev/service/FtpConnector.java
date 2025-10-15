package com.kev.service;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class FtpConnector {

    // Hàm tiện ích kết nối FTP
    private static FTPClient connect(String server, int port, String user, String pass) throws IOException {
        FTPClient ftp = new FTPClient();
        ftp.connect(server, port);
        if (!FTPReply.isPositiveCompletion(ftp.getReplyCode())) {
            throw new IOException("❌ Server từ chối kết nối");
        }
        if (!ftp.login(user, pass)) { //xác minh đăng nhập hàm
            throw new IOException("❌ Sai user/pass");
        }
        ftp.enterLocalPassiveMode(); //thống nhất phương thức trao đổi dữ liệu
        ftp.setFileType(FTP.BINARY_FILE_TYPE); //thống nhất định dạng tài liệu
        return ftp; //giao lại đường dây đã setup ngon nghẻ
    }

    // List file
    public static List<String> listFiles(String server, int port, String user, String pass) throws IOException {
        FTPClient ftp = connect(server, port, user, pass);
        List<String> names = new ArrayList<>();
        try {
            for (FTPFile file : ftp.listFiles()) {
                if (file.isFile()) {
                    names.add(file.getName());
                }
            }
            ftp.logout();
        } finally {
            if (ftp.isConnected()) ftp.disconnect(); // đảm bảo dù thành công hay không thì ftp vẫn được đóng, giaải phóng tài nguyên.
        }
        return names;
    }

    // Download file (server → client)
    public static void downloadFile(String server, int port, String user, String pass,
                                    String remoteFile, OutputStream output) throws IOException {
        FTPClient ftp = connect(server, port, user, pass); //thủ thư nhận yêu cầu, đăng nhập vào hệ thống
        try {
            if (!ftp.retrieveFile(remoteFile, output)) {  //thủ thư ti file, đọc từng dòng và sao chép file vào output, trả về true nếu thành công
                throw new IOException("❌ Không thể tải file: " + remoteFile);
            }
            ftp.logout();
        } finally {
            if (ftp.isConnected()) ftp.disconnect();
        }
    }

    // Upload file (client → server)
    public static void uploadFile(String server, int port, String user, String pass,
                                  String remoteFile, InputStream input) throws IOException {
        FTPClient ftp = connect(server, port, user, pass);
        try {
            if (!ftp.storeFile(remoteFile, input)) {
                throw new IOException("❌ Upload thất bại: " + remoteFile);
            }
            ftp.logout();
        } finally {
            if (ftp.isConnected()) ftp.disconnect();
        }
    }

    //storefile: xác định inputstream + fiel name
    //retrieve: xác định outputstream + file name
    //stream : giống như cái kiện hàng giúp chứa đồ(data), đc xác định loại hàng(data) sẽ nhận, gửi
}