import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {
    public static void main(String[] args) throws IOException {
        System.out.println("Starting Password Reset Service on port 8080...");
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        server.createContext("/", new UIHandler());
        server.createContext("/api/reset", new ResetHandler());
        
        server.setExecutor(null);
        server.start();
        System.out.println("Server started. Access at http://localhost:8080/");
    }

    // ==========================================
    // Business Logic (Tested by JUnit)
    // ==========================================
    
    public static boolean validateEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    public static boolean validateOTP(String otp) {
        // Strict mock OTP: must be exactly "123456"
        return "123456".equals(otp);
    }

    public static boolean validateNewPassword(String password) {
        // Password must be at least 8 characters long
        return password != null && password.length() >= 8;
    }

    // ==========================================
    // HTTP Handlers (REST Backend)
    // ==========================================
    
    static class UIHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            byte[] responseBytes = getHtml().getBytes(StandardCharsets.UTF_8);
            t.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            t.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = t.getResponseBody();
            os.write(responseBytes);
            os.close();
        }
    }

    static class ResetHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                InputStream is = t.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                
                String[] pairs = body.split("&");
                String email = "";
                String otp = "";
                String newPass = "";
                
                for(String pair : pairs) {
                    String[] kv = pair.split("=");
                    if(kv.length == 2) {
                        if(kv[0].equals("email")) email = kv[1];
                        if(kv[0].equals("otp")) otp = kv[1];
                        if(kv[0].equals("newPass")) newPass = kv[1];
                    }
                }
                
                // URL Decode strings simply (we know simple %40 usually comes for @)
                email = email.replace("%40", "@");

                boolean isEmailValid = validateEmail(email);
                boolean isOtpValid = validateOTP(otp);
                boolean isPassValid = validateNewPassword(newPass);
                
                String response;
                int code;
                
                if (!isEmailValid) {
                    response = "Error: Invalid email address format.";
                    code = 400;
                } else if (!isOtpValid) {
                    response = "Error: Invalid or Expired OTP! Check your email.";
                    code = 400;
                } else if (!isPassValid) {
                    response = "Error: Password must be at least 8 characters long.";
                    code = 400;
                } else {
                    response = "Success: Password has been successfully reset! You can now login safely.";
                    code = 200;
                }
                
                byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
                t.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                t.sendResponseHeaders(code, responseBytes.length);
                OutputStream os = t.getResponseBody();
                os.write(responseBytes);
                os.close();
            }
        }
    }

    public static String getHtml() {
        return "<!DOCTYPE html>\n" +
"<html lang='en'>\n" +
"<head>\n" +
"    <meta charset='UTF-8'>\n" +
"    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
"    <title>Secure Password Reset</title>\n" +
"    <link href='https://fonts.googleapis.com/css2?family=Roboto:wght@300;400;700&display=swap' rel='stylesheet'>\n" +
"    <style>\n" +
"        * { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Roboto', sans-serif; }\n" +
"        body { background: #121212; color: #ffffff; display: flex; justify-content: center; align-items: center; height: 100vh; }\n" +
"        .card { background: #1e1e1e; padding: 40px; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.5); width: 100%; max-width: 400px; border: 1px solid #333; }\n" +
"        .card h2 { text-align: center; color: #bb86fc; margin-bottom: 30px; font-size: 26px; }\n" +
"        .card p { color: #aaaaaa; font-size: 14px; margin-bottom: 20px; text-align: center; }\n" +
"        .input-group { margin-bottom: 20px; }\n" +
"        .input-group label { display: block; margin-bottom: 8px; font-weight: 400; color: #cfcfcf; font-size: 14px; }\n" +
"        .input-group input { width: 100%; padding: 12px; border: 1px solid #444; border-radius: 6px; font-size: 15px; outline: none; background: #2c2c2c; color: white; transition: border-color 0.3s; }\n" +
"        .input-group input:focus { border-color: #bb86fc; }\n" +
"        .btn { background: #bb86fc; color: #000; border: none; padding: 14px; width: 100%; border-radius: 6px; font-size: 16px; font-weight: 700; cursor: pointer; transition: background 0.3s, transform 0.2s; }\n" +
"        .btn:hover { background: #a370f7; transform: scale(1.02); }\n" +
"        #status { margin-top: 20px; text-align: center; font-weight: 600; font-size: 14px; min-height: 20px; }\n" +
"        .success { color: #03dac6; }\n" +
"        .error { color: #cf6679; }\n" +
"    </style>\n" +
"</head>\n" +
"<body>\n" +
"    <div class='card'>\n" +
"        <h2>🔒 Password Recovery</h2>\n" +
"        <p>Enter the 6-digit OTP sent to your email.</p>\n" +
"        <div class='input-group'>\n" +
"            <label>Email Address</label>\n" +
"            <input type='text' id='email' placeholder='name@example.com'>\n" +
"        </div>\n" +
"        <div class='input-group'>\n" +
"            <label>6-Digit OTP</label>\n" +
"            <input type='text' id='otp' placeholder='123456'>\n" +
"        </div>\n" +
"        <div class='input-group'>\n" +
"            <label>New Password</label>\n" +
"            <input type='password' id='newPass' placeholder='Min 8 characters'>\n" +
"        </div>\n" +
"        <button class='btn' onclick='resetPassword()'>Secure Reset</button>\n" +
"        <div id='status'></div>\n" +
"    </div>\n" +
"\n" +
"    <script>\n" +
"        async function resetPassword() {\n" +
"            const email = document.getElementById('email').value;\n" +
"            const otp = document.getElementById('otp').value;\n" +
"            const newPass = document.getElementById('newPass').value;\n" +
"            const msgBox = document.getElementById('status');\n" +
"            msgBox.innerText = 'Verifying OTP...';\n" +
"            msgBox.className = '';\n" +
"\n" +
"            try {\n" +
"                const payload = `email=${encodeURIComponent(email)}&otp=${encodeURIComponent(otp)}&newPass=${encodeURIComponent(newPass)}`;\n" +
"                const res = await fetch('/api/reset', {\n" +
"                    method: 'POST',\n" +
"                    body: payload\n" +
"                });\n" +
"                const text = await res.text();\n" +
"                if(res.ok) {\n" +
"                    msgBox.innerText = '✅ ' + text;\n" +
"                    msgBox.className = 'success';\n" +
"                } else {\n" +
"                    msgBox.innerText = '❌ ' + text;\n" +
"                    msgBox.className = 'error';\n" +
"                }\n" +
"            } catch(e) {\n" +
"                msgBox.innerText = '❌ Backend connection failed.';\n" +
"                msgBox.className = 'error';\n" +
"            }\n" +
"        }\n" +
"    </script>\n" +
"</body>\n" +
"</html>";
    }
}
