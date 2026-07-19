package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

public class AddVoterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        try {
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            String department = request.getParameter("department");
            String password = request.getParameter("password");

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO voter (Name, Email, Department, Status, Password) VALUES (?, ?, ?, 'Active', ?)"
            );

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, department);
            ps.setString(4, password);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                out.print("Voter added successfully");
            } else {
                out.print("Voter could not be added");
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("Error while adding voter");
        }
    }
}