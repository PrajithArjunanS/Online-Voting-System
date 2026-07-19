package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AddCandidateServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        try {
            int voterId = Integer.parseInt(request.getParameter("voterId"));
            int electionId = Integer.parseInt(request.getParameter("electionId"));
            int positionId = Integer.parseInt(request.getParameter("positionId"));
            String manifesto = request.getParameter("manifesto");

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
                out.print("Candidate added successfully");
            } else {
                out.print("Candidate could not be added");
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("Error while adding candidate");
        }
    }
}