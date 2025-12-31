package com.library;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/LibraryServlet")
public class LibraryServlet extends HttpServlet {

    Connection con;

    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/library_db", // use your DB name
                "root",
                "root"
            );
        } catch (Exception e) {
            throw new ServletException("DB Connection Error: " + e.getMessage());
        }
    }

    public void service(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String action = req.getParameter("action");

        if(action == null) {
            out.println("<h2>No action received!</h2>");
            return;
        }

        try {
            if(action.equals("add")) {
                String title = req.getParameter("title");
                String author = req.getParameter("author");
                String price = req.getParameter("price");

                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO books(title, author, price) VALUES (?, ?, ?)"
                );
                ps.setString(1, title);
                ps.setString(2, author);
                ps.setDouble(3, Double.parseDouble(price));
                ps.executeUpdate();

                out.println("<h2>Book Added Successfully</h2>");
            }

            else if(action.equals("view")) {
                out.println("<h2>Available Books</h2>");
                out.println("<table border='1'>");
                out.println("<tr><th>ID</th><th>Title</th><th>Author</th><th>Price</th></tr>");

                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM books");

                while(rs.next()) {
                    out.println("<tr>");
                    out.println("<td>"+rs.getInt(1)+"</td>");
                    out.println("<td>"+rs.getString(2)+"</td>");
                    out.println("<td>"+rs.getString(3)+"</td>");
                    out.println("<td>"+rs.getDouble(4)+"</td>");
                    out.println("</tr>");
                }

                out.println("</table>");
            }
        } catch(Exception e) {
            out.println("<h2>Error: "+e.getMessage()+"</h2>");
        }
    }

    public void destroy() {
        try { con.close(); } catch(Exception e) {}
    }
}