<%-- esta pagina solo sirve como prueba visual rapida del proyecto. no es parte principal de la exposicion. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.sql.*" %>
<!DOCTYPE html>
<html>
<head>
    <title>Test conexion directa</title>
    <style>
        body { font-family: monospace; padding: 20px; background: #111; color: #eee; font-size: 14px; }
        .ok { color: #2dd4bf; font-weight: bold; }
        .err { color: #ef4444; font-weight: bold; }
        .box { background: #222; padding: 15px; margin: 15px 0; border-radius: 8px; border-left: 4px solid #2dd4bf; }
        .box-err { border-left-color: #ef4444; }
    </style>
</head>
<body>

<h2>Test directo de conexion (sin usar la clase Conexion)</h2>

<%
    String url = "jdbc:mysql://localhost:3306/farmacia_magistral?allowPublicKeyRetrieval=true&useSSL=false";
    String user = "root";
    String pass = "1234"; // debe coincidir con dao/Conexion.java; antes decia "9585" y por eso fallaba la conexion aqui

    out.println("<div class='box'>");
    out.println("<b>URL:</b> " + url + "<br>");
    out.println("<b>USER:</b> " + user + "<br>");
    out.println("<b>PASS:</b> " + pass + "<br>");
    out.println("</div>");

    try {
        out.println("<p>Paso 1: Cargando driver com.mysql.cj.jdbc.Driver ...</p>");
        Class.forName("com.mysql.cj.jdbc.Driver");
        out.println("<p class='ok'>OK - Driver cargado.</p>");

        out.println("<p>Paso 2: Conectando a MySQL ...</p>");
        Connection cn = DriverManager.getConnection(url, user, pass);
        out.println("<p class='ok'>OK - Conexion abierta exitosamente!</p>");

        out.println("<p>Paso 3: Consultando tabla usuarios ...</p>");
        PreparedStatement pst = cn.prepareStatement("SELECT id, username, password FROM usuarios");
        ResultSet rs = pst.executeQuery();
        out.println("<table border='1' cellpadding='8'><tr><th>ID</th><th>Username</th><th>Password</th></tr>");
        while (rs.next()) {
            out.println("<tr><td>" + rs.getInt("id") + "</td><td>" + rs.getString("username") + "</td><td>" + rs.getString("password") + "</td></tr>");
        }
        out.println("</table>");
        rs.close();
        pst.close();
        cn.close();
        out.println("<p class='ok'>=== TODO FUNCIONA ===</p>");

    } catch (Exception e) {
        out.println("<div class='box box-err'>");
        out.println("<p class='err'>=== ERROR ENCONTRADO ===</p>");
        out.println("<p><b>Tipo:</b> " + e.getClass().getName() + "</p>");
        out.println("<p><b>Mensaje:</b> " + e.getMessage() + "</p>");
        out.println("<p><b>Stack trace:</b></p><pre>");
        e.printStackTrace(new java.io.PrintWriter(out));
        out.println("</pre></div>");
    }
%>

</body>
</html>
