package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class DeleteCandidateServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        try {
            int candidateId = Integer.parseInt(request.getParameter("candidateId"));

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM candidate WHERE Candidate_ID = ?"
            );

            ps.setInt(1, candidateId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                out.print("Candidate deleted successfully");
            } else {
                out.print("Candidate not found");
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("Error while deleting candidate");
        }
    }
}