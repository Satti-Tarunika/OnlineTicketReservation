package com.ticket;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SearchTicketServlet")
public class SearchTicketServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String from = req.getParameter("from");
        String to = req.getParameter("to");
        String date = req.getParameter("date");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        out.println("<html>");
        out.println("<head>");
        out.println("<title>Available Tickets</title>");
        out.println("</head>");
        out.println("<body>");

        out.println("<h2>Available Tickets</h2>");
        out.println("<p>From: " + from + "</p>");
        out.println("<p>To: " + to + "</p>");
        out.println("<p>Date: " + date + "</p>");

        String sql = "SELECT * FROM tickets "
                   + "WHERE source = ? "
                   + "AND destination = ? "
                   + "AND travel_date = ? "
                   + "AND available_seats > 0";

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, from);
            ps.setString(2, to);
            ps.setString(3, date);

            ResultSet rs = ps.executeQuery();

            out.println("<table border='1' cellpadding='10'>");

            out.println("<tr>");
            out.println("<th>Bus Name</th>");
            out.println("<th>Departure</th>");
            out.println("<th>Arrival</th>");
            out.println("<th>Fare</th>");
            out.println("<th>Available Seats</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int ticketId = rs.getInt("ticket_id");

                out.println("<tr>");

                out.println("<td>"
                        + rs.getString("bus_name")
                        + "</td>");

                out.println("<td>"
                        + rs.getTime("departure_time")
                        + "</td>");

                out.println("<td>"
                        + rs.getTime("arrival_time")
                        + "</td>");

                out.println("<td>₹"
                        + rs.getDouble("fare")
                        + "</td>");

                out.println("<td>"
                        + rs.getInt("available_seats")
                        + "</td>");

                // Book button
                out.println("<td>");
                out.println("<form action='BookingServlet' method='get'>");
                out.println("<input type='hidden' name='ticketId' value='"
                        + ticketId + "'>");
                out.println("<input type='submit' value='Book'>");
                out.println("</form>");
                out.println("</td>");

                out.println("</tr>");
            }

            out.println("</table>");

            if (!found) {
                out.println("<h3>No tickets available.</h3>");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            out.println("<h3>Database Error</h3>");
            out.println("<pre>");
            e.printStackTrace(out);
            out.println("</pre>");
        }

        out.println("</body>");
        out.println("</html>");
    }
}