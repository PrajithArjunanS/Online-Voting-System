package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CandidateManageServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        int voterId = Integer.parseInt(request.getParameter("voterId"));
        int electionId = Integer.parseInt(request.getParameter("electionId"));
        int positionId = Integer.parseInt(request.getParameter("positionId"));
        String manifesto = request.getParameter("manifesto");

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO candidate (Voter_ID, Election_ID, Position_ID, Manifesto, Approval_Status) VALUES (?, ?, ?, ?, 'Approved')"
            );

            ps.setInt(1, voterId);
            ps.setInt(2, electionId);
            ps.setInt(3, positionId);
            ps.setString(4, manifesto);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                out.print("{\"status\":\"success\"}");
            } else {
                out.print("{\"status\":\"failed\"}");
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"status\":\"error\"}");
        }
    }

    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        int candidateId = Integer.parseInt(request.getParameter("candidateId"));

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM candidate WHERE Candidate_ID = ?"
            );

            ps.setInt(1, candidateId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                out.print("{\"status\":\"success\"}");
            } else {
                out.print("{\"status\":\"failed\"}");
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"status\":\"error\"}");
        }
    }
}