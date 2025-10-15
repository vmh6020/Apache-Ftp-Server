package com.kev.ftp;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.listener.ListenerFactory;
import org.apache.ftpserver.usermanager.DbUserManagerFactory;
import org.apache.ftpserver.usermanager.Md5PasswordEncryptor;

import javax.naming.InitialContext;
import javax.sql.DataSource;

@WebListener //tu tao ra object listener va chay tu dong cac ham nay khi start, stop
public class FtpServerLifecyclceListener implements ServletContextListener {
    private FtpServer server;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            ListenerFactory listener = new ListenerFactory();
            FtpServerFactory serverFactory = new FtpServerFactory();

            listener.setPort(2221);
            serverFactory.addListener("default", listener.createListener());

            InitialContext ic = new InitialContext();
            DataSource dataSource = (DataSource) ic.lookup("java:comp/env/jdbc/myWebAppDB");

            DbUserManagerFactory userManagerFactory  = new DbUserManagerFactory();
            userManagerFactory.setDataSource(dataSource);

            // ✅ SỬ DỤNG ALIAS (AS) ĐỂ "DỊCH" TÊN CỘT
            String sqlSelectUser = "SELECT " +
                    "username          AS userid, " + // Dịch 'username' thành 'userid'
                    "userpassword      AS userpassword, " +
                    "homedirectory     AS homedirectory, " +
                    "enabled           AS enableflag, " + // Dịch 'enabled' thành 'enableflag'
                    "writepermission   AS writepermission, " +
                    "idletime          AS idletime, " +
                    "uploadrate        AS uploadrate, " +
                    "downloadrate      AS downloadrate, " +
                    "maxloginnumber    AS maxloginnumber, " +
                    "maxloginperip     AS maxloginperip " +
                    "FROM ftp_users WHERE username = '{userid}'";

//          bang huong dan cho manager cho cac truong hop cu the, dung khi database khong dung format
            userManagerFactory.setSqlUserAdmin("SELECT username FROM ftp_users WHERE username='{userid}'"); // Kiểm tra user có tồn tại
            userManagerFactory.setSqlUserAuthenticate("SELECT userpassword FROM ftp_users WHERE username='{userid}'");
            userManagerFactory.setSqlUserSelect(sqlSelectUser);
            userManagerFactory.setSqlUserSelectAll("SELECT username FROM ftp_users");
            // Các lệnh này là bắt buộc khi vào chế độ thủ công
            userManagerFactory.setSqlUserInsert("INSERT INTO ftp_users (username, userpassword, homedirectory, enabled, writepermission) VALUES ('{userid}', '{userpassword}', '{homedirectory}', {enabled}, {writepermission})");
            userManagerFactory.setSqlUserUpdate("UPDATE ftp_users SET userpassword='{userpassword}', homedirectory='{homedirectory}', enabled={enabled}, writepermission={writepermission} WHERE username='{userid}'");
            userManagerFactory.setSqlUserDelete("DELETE FROM ftp_users WHERE username = '{userid}'");
//          userManagerFactory.setPasswordEncryptor(new ClearTextPasswordEncryptor());
            userManagerFactory.setPasswordEncryptor(new Md5PasswordEncryptor());

            //giao userManagerFactory da cau hinh cho serverFactory
            serverFactory.setUserManager(userManagerFactory.createUserManager());

            // start server
            this.server = serverFactory.createServer();
            server.start();

            System.out.println("FTP Server đã khởi động và kết nối với Database thành công!");

        } catch (Exception e) {
            // IN LỖI CHI TIẾT RA CONSOLE LOG CỦA TOMCAT
            System.err.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            System.err.println("!!! LỖI NGHIÊM TRỌNG KHI KHỞI TẠO FTP SERVER LISTENER !!!");
            e.printStackTrace(System.err); // In ra luồng lỗi để dễ thấy hơn
            System.err.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");

            // Dòng này rất quan trọng để Tomcat biết rằng có lỗi và dừng lại
            throw new RuntimeException("Không thể khởi động FTP Server", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (server != null) {
            server.stop();
        }
    }
}