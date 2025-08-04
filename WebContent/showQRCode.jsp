<%@ page import="java.util.Base64" %>
<%
    byte[] qrImage = (byte[]) request.getAttribute("qrImage");
    String base64Image = Base64.getEncoder().encodeToString(qrImage);
%>
<html>
<body>
  <h2>QR Code for Split Amount</h2>
  <img src="data:image/png;base64,<%= base64Image %>" alt="QR Code">
</body>
</html>
