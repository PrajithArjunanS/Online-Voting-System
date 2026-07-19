package com.onlinevotingsystem;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

public class DeleteVoterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        try {
            int voterId = Integer.parseInt(request.getParameter("voterId"));

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM voter WHERE Voter_ID = ?"
            );

            ps.setInt(1, voterId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                out.print("Voter deleted successfully");
            } else {
                out.print("Voter not found");
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("Error while deleting voter");
        }
    }
}