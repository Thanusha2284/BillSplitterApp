import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class BillSplitterServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        double billAmount = Double.parseDouble(request.getParameter("billAmount"));
        int numberOfPeople = Integer.parseInt(request.getParameter("numberOfPeople"));
        String tipStr = request.getParameter("tipAmount");
        double tipAmount = (tipStr != null && !tipStr.isEmpty()) ? Double.parseDouble(tipStr) : 0.0;

        double totalAmount = billAmount + tipAmount;
        double amountPerPerson = totalAmount / numberOfPeople;

        // JDBC Connection
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/billsplitter", "root", "password");

            PreparedStatement ps = conn.prepareStatement("INSERT INTO bills (bill_amount, tip_amount, people_count, total_amount, per_person) VALUES (?, ?, ?, ?, ?)");
            ps.setDouble(1, billAmount);
            ps.setDouble(2, tipAmount);
            ps.setInt(3, numberOfPeople);
            ps.setDouble(4, totalAmount);
            ps.setDouble(5, amountPerPerson);
            ps.executeUpdate();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Generate QR Code
        String qrText = String.format("Amount per person: Rs. %.2f", amountPerPerson);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(qrText, BarcodeFormat.QR_CODE, 250, 250);
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        } catch (Exception e) {
            e.printStackTrace();
        }

        byte[] qrImage = out.toByteArray();
        request.setAttribute("qrImage", qrImage);
        request.getRequestDispatcher("showQRCode.jsp").forward(request, response);
    }
}
