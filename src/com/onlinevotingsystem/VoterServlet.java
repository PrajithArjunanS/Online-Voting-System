package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

public class VoterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "SELECT Voter_ID, Name, Email, Department, Status FROM voter ORDER BY Voter_ID"
            );

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                if (!first) json.append(",");

                json.append("{");
                json.append("\"id\":").append(rs.getInt("Voter_ID")).append(",");
                json.append("\"name\":\"").append(rs.getString("Name")).append("\",");
                json.append("\"email\":\"").append(rs.getString("Email")).append("\",");
                json.append("\"department\":\"").append(rs.getString("Department")).append("\",");
                json.append("\"status\":\"").append(rs.getString("Status")).append("\"");
                json.append("}");

                first = false;
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        json.append("]");
        out.print(json.toString());
    }
}