package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CandidateServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        StringBuilder json = new StringBuilder();
        json.append("[");

        try {
            Connection con = DBConnection.getConnection();

            String sql =
                "SELECT c.Candidate_ID, " +
                "       v.Name, " +
                "       c.Election_ID, " +
                "       c.Position_ID, " +
                "       c.Manifesto, " +
                "       c.Approval_Status " +
                "FROM candidate c " +
                "JOIN voter v ON c.Voter_ID = v.Voter_ID " +
                "WHERE c.Approval_Status = 'Approved'";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            boolean first = true;

            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }

                json.append("{");
                json.append("\"id\":").append(rs.getInt("Candidate_ID")).append(",");
                json.append("\"name\":\"").append(escapeJson(rs.getString("Name"))).append("\",");
                json.append("\"party\":\"Independent\",");
                json.append("\"electionId\":").append(rs.getInt("Election_ID")).append(",");
                json.append("\"positionId\":").append(rs.getInt("Position_ID")).append(",");
                json.append("\"manifesto\":\"").append(escapeJson(rs.getString("Manifesto"))).append("\",");
                json.append("\"status\":\"").append(escapeJson(rs.getString("Approval_Status"))).append("\"");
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

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}