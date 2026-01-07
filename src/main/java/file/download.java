package file;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/download")
public class download extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/employee",
                    "root",
                    ""
            );

          
            if (id == null) {

                PreparedStatement ps = con.prepareStatement(
                        "SELECT id, File_name FROM empdata WHERE File_data IS NOT NULL"
                );

                ResultSet rs = ps.executeQuery();

                response.setContentType("text/html");
                var out = response.getWriter();

                out.println("<h2>Uploaded Files</h2>");
                out.println("<table border='1' cellpadding='8'>");
                out.println("<tr><th>ID</th><th>File Name</th><th>Action</th></tr>");

                boolean found = false;

                while (rs.next()) {
                    found = true;
                    out.println("<tr>");
                    out.println("<td>" + rs.getInt("id") + "</td>");
                    out.println("<td>" + rs.getString("File_name") + "</td>");
                    out.println("<td><a href='download?id=" + rs.getInt("id") + "'>Download</a></td>");
                    out.println("</tr>");
                }

                if (!found) {
                    out.println("<tr><td colspan='3'>No files uploaded</td></tr>");
                }

                out.println("</table>");
                out.println("<br><a href='index.jsp'>Back</a>");
            }

           
            else {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT File_name, File_type, File_data FROM empdata WHERE id=? AND File_data IS NOT NULL"
                );
                ps.setInt(1, Integer.parseInt(id));

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    response.setContentType(rs.getString("File_type"));
                    response.setHeader(
                            "Content-Disposition",
                            "attachment; Filename=\"" + rs.getString("File_name") + "\""
                    );

                    OutputStream os = response.getOutputStream();
                    os.write(rs.getBytes("File_data"));
                    os.flush();
                }
            }

            con.close();

        } catch (Exception e) {
            response.getWriter().println("Error : " + e);
        }
    }
}
