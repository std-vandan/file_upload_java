package file;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

@WebServlet("/upload")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,        // 10 MB per file
        maxRequestSize = 1024 * 1024 * 10      // 10 MB total request
)
public class upload extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        Part filePart = request.getPart("file");

        // Safety check
        if (filePart == null || filePart.getSize() == 0) {
            response.getWriter().println("No file selected!");
            return;
        }

        String fileName = filePart.getSubmittedFileName();
        String fileType = filePart.getContentType(); // can be any type
        InputStream fileData = filePart.getInputStream();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/employee",
                    "root",
                    ""
            );

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO empdata (File_name, File_type, File_data) VALUES (?,?,?)"
            );

            ps.setString(1, fileName);
            ps.setString(2, fileType);     // any file type allowed
            ps.setBlob(3, fileData);       // up to 10MB

            ps.executeUpdate();
            con.close();

            response.getWriter().println("<h3>File Uploaded Successfully</h3>");
            response.getWriter().println("<a href='index.jsp'>Back</a>");

        } catch (Exception e) {
            response.getWriter().println("<h3>Error :</h3>" + e);
        }
    }
}
