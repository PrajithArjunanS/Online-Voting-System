package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String role = request.getParameter("role");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            Connection con = DBConnection.getConnection();

            if (con == null) {
                out.print("{\"status\":\"error\", \"message\":\"Database connection failed\"}");
                return;
            }

            PreparedStatement ps;

            if ("admin".equals(role)) {
                ps = con.prepareStatement(
                    "SELECT * FROM Admin WHERE Username = ? AND Password = ?"
                );

                ps.setString(1, email);
                ps.setString(2, password);

            } else {
                ps = con.prepareStatement(
                    "SELECT * FROM Voter WHERE Email = ? AND Password = ?"
                );

                ps.setString(1, email);
                ps.setString(2, password);
            }

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("role", role);

                if ("admin".equals(role)) {
                    session.setAttribute("adminId", rs.getInt("Admin_ID"));
                    session.setAttribute("username", rs.getString("Username"));

                    out.print("{\"status\":\"success\", \"role\":\"admin\", \"name\":\"Admin\"}");
                } else {
                    session.setAttribute("voterId", rs.getInt("Voter_ID"));
                    session.setAttribute("name", rs.getString("Name"));

                    out.print("{\"status\":\"success\", \"role\":\"voter\", \"name\":\"" + rs.getString("Name") + "\"}");
                }

            } else {
                out.print("{\"status\":\"failed\", \"message\":\"Invalid login details\"}");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"status\":\"error\", \"message\":\"Server error occurred\"}");
        }
    }
}