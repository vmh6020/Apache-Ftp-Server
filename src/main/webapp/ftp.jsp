<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>

<html>
<body>
<h2>✅ Đăng nhập FTP thành công!</h2>

<h3>📁 Danh sách file:</h3>
<ul>
<%
    List<String> files = (List<String>) request.getAttribute("files");
    if (files != null) {
        for (String f : files) {
%>
    <li>
        <a href="download?file=<%= f %>"><%= f %></a>
    </li>
<%
        }
    }
%>
</ul>

<h3>⬆️Upload file mới</h3>
<form method="post" action="upload" enctype="multipart/form-data">
<%--    nút chọn file--%>
    <input type="file" name="file" />
<%--    nút submit file--%>
    <input type="submit" value="Upload" />
</form>

</body>
</html>
