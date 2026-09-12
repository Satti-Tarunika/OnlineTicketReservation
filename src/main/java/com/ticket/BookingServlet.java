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

@WebServlet("/BookingServlet")
public class BookingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String ticketId = req.getParameter("ticketId");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        out.println("<html>");
        out.println("<head>");
        out.println("<title>Book Ticket</title>");
        out.println("</head>");
        out.println("<body>");

        out.println("<h2>Book Your Ticket</h2>");

        try {

            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM tickets WHERE ticket_id = ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(ticketId));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                out.println("<h3>" + rs.getString("bus_name") + "</h3>");

                out.println("<p>From: "
                        + rs.getString("source")
                        + "</p>");

                out.println("<p>To: "
                        + rs.getString("destination")
                        + "</p>");

                out.println("<p>Date: "
                        + rs.getDate("travel_date")
                        + "</p>");

                out.println("<p>Departure: "
                        + rs.getTime("departure_time")
                        + "</p>");

                out.println("<p>Fare: ₹"
                        + rs.getDouble("fare")
                        + "</p>");

                out.println("<p>Available Seats: "
                        + rs.getInt("available_seats")
                        + "</p>");

                out.println("<hr>");

                out.println("<form action='ConfirmBookingServlet' method='post'>");

                out.println("<input type='hidden' name='ticketId' value='"
                        + ticketId + "'>");

                out.println("Passenger Name:<br>");
                out.println("<input type='text' name='passengerName' required>");
                out.println("<br><br>");

                out.println("Phone Number:<br>");
                out.println("<input type='text' name='phone' required>");
                out.println("<br><br>");

                out.println("<input type='submit' value='Confirm Booking'>");

                out.println("</form>");

            } else {

                out.println("<h3>Ticket not found.</h3>");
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