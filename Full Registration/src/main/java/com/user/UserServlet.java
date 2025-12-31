package com.user;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/UserServlet")  // URL mapping for your HTML forms
public class UserServlet extends HttpServlet {

    private Connection con;

    // ================= init() =================
    @Override
    public void init() throws ServletException {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to database (replace root & password)
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/user_db",
                    "root", "root"); // <-- put your MySQL password here

            System.out.println("Database Connected Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("DB Connection Error: " + e.getMessage());
        }
    }

    // ================= service() =================
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (action == null) {
            out.println("<h3>Invalid Request!</h3>");
            return;
        }

        // ===== Registration =====
        if ("register".equalsIgnoreCase(action)) {
            try {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO users(username, password) VALUES(?, ?)");
                ps.setString(1, username);
                ps.setString(2, password);
                int i = ps.executeUpdate();
                if (i > 0) {
                    out.println("<h3>Registration Successful!</h3>");
                    out.println("<a href='login.html'>Login Here</a>");
                } else {
                    out.println("<h3>Registration Failed!</h3>");
                    out.println("<a href='register.html'>Try Again</a>");
                }
            } catch (Exception e) {
                out.println("<h3>Error: " + e.getMessage() + "</h3>");
            }
        } 
        // ===== Login =====
        else if ("login".equalsIgnoreCase(action)) {
            try {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM users WHERE username=? AND password=?");
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    out.println("<h3>Welcome, " + username + "!</h3>");
                } else {
                    out.println("<h3>Invalid Credentials!</h3>");
                    out.println("<a href='login.html'>Try Again</a>");
                }
            } catch (Exception e) {
                out.println("<h3>Error: " + e.getMessage() + "</h3>");
            }
        } 
        // ===== Invalid action =====
        else {
            out.println("<h3>Unknown action!</h3>");
        }
    }

    // ================= destroy() =================
    @Override
    public void destroy() {
        try {
            if (con != null) {
                con.close();
                System.out.println("Database Connection Closed!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}