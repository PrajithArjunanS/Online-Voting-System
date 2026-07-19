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

public class ResultServlet extends HttpServlet {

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

            String sql =
                "SELECT c.Candidate_ID, v.Name, c.Manifesto, r.Election_ID, r.Total_Votes " +
                "FROM result r " +
                "JOIN candidate c ON r.Candidate_ID = c.Candidate_ID " +
                "JOIN voter v ON c.Voter_ID = v.Voter_ID " +
                "ORDER BY r.Total_Votes DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                if (!first) json.append(",");

                json.append("{");
                json.append("\"candidateId\":").append(rs.getInt("Candidate_ID")).append(",");
                json.append("\"name\":\"").append(escapeJson(rs.getString("Name"))).append("\",");
                json.append("\"manifesto\":\"").append(escapeJson(rs.getString("Manifesto"))).append("\",");
                json.append("\"electionId\":").append(rs.getInt("Election_ID")).append(",");
                json.append("\"votes\":").append(rs.getInt("Total_Votes"));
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
        if (value == null) return "";

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}