package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

public class VoteServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        int voterId = Integer.parseInt(request.getParameter("voterId"));
        int candidateId = Integer.parseInt(request.getParameter("candidateId"));
        int electionId = Integer.parseInt(request.getParameter("electionId"));

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            PreparedStatement check = con.prepareStatement(
                "SELECT COUNT(*) FROM vote WHERE Voter_ID = ? AND Election_ID = ?"
            );
            check.setInt(1, voterId);
            check.setInt(2, electionId);

            ResultSet rs = check.executeQuery();
            rs.next();

            if (rs.getInt(1) > 0) {
                con.rollback();
                out.print("You have already voted in this election");
                return;
            }

            PreparedStatement insertVote = con.prepareStatement(
                "INSERT INTO vote (Voter_ID, Candidate_ID, Election_ID, Vote_Time) VALUES (?, ?, ?, NOW())"
            );
            insertVote.setInt(1, voterId);
            insertVote.setInt(2, candidateId);
            insertVote.setInt(3, electionId);
            insertVote.executeUpdate();

            PreparedStatement updateResult = con.prepareStatement(
                "UPDATE result SET Total_Votes = Total_Votes + 1 WHERE Candidate_ID = ? AND Election_ID = ?"
            );
            updateResult.setInt(1, candidateId);
            updateResult.setInt(2, electionId);

            int updated = updateResult.executeUpdate();

            if (updated == 0) {
                PreparedStatement insertResult = con.prepareStatement(
                    "INSERT INTO result (Candidate_ID, Election_ID, Total_Votes) VALUES (?, ?, 1)"
                );
                insertResult.setInt(1, candidateId);
                insertResult.setInt(2, electionId);
                insertResult.executeUpdate();
                insertResult.close();
            }

            PreparedStatement updateVoter = con.prepareStatement(
                "UPDATE voter SET Status = 'Voted' WHERE Voter_ID = ?"
            );
            updateVoter.setInt(1, voterId);
            updateVoter.executeUpdate();

            con.commit();
            out.print("Vote submitted successfully");

            rs.close();
            check.close();
            insertVote.close();
            updateResult.close();
            updateVoter.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            out.print("Error while submitting vote");
        }
    }
}