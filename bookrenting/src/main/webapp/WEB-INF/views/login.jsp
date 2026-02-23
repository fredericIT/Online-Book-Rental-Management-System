<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <!DOCTYPE html>
    <html>

    <head>
        <title>Login - Book Rental System</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
        <script src="https://unpkg.com/@phosphor-icons/web"></script>
    </head>

    <body>
        <div class="login-container">
            <div style="text-align: center; margin-bottom: 2rem;">
                <i class="ph-fill ph-books" style="font-size: 3.5rem; color: var(--p-emerald);"></i>
            </div>
            <h2>User Login</h2>
            <p style="text-align: center; color: var(--p-text-med); margin-bottom: 2rem;">Welcome back! Please enter
                your credentials.</p>

            <% String error=(String) request.getAttribute("error"); if (error !=null) { %>
                <div class="error-msg">
                    <%= error %>
                </div>
                <% } %>

                    <% if (request.getParameter("registered") !=null) { %>
                        <div class="badge badge-success"
                            style="display: block; margin-bottom: 2rem; text-align: center; border-radius: var(--r-sm);">
                            Account created successfully.
                        </div>
                        <% } %>

                            <form action="login" method="post">
                                <div class="form-group">
                                    <label for="username">Username</label>
                                    <input type="text" id="username" name="username" placeholder="Enter your username"
                                        required>
                                </div>
                                <div class="form-group">
                                    <label for="password">Password</label>
                                    <input type="password" id="password" name="password" placeholder="••••••••"
                                        required>
                                </div>
                                <button type="submit" class="btn btn-primary">Login</button>

                                <div
                                    style="margin-top: 1.5rem; text-align: center; font-size: 0.875rem; color: var(--p-text-med);">
                                    First time here? <a href="register"
                                        style="color: var(--p-emerald); font-weight: 700; text-decoration: none;">Create
                                        an account</a>
                                </div>

                                <div
                                    style="margin-top: 3rem; padding-top: 2rem; border-top: 1px solid var(--p-border); font-size: 0.8125rem;">
                                    <p
                                        style="margin-bottom: 1rem; font-weight: 700; color: var(--p-text-high); text-transform: uppercase; letter-spacing: 0.05em;">
                                        Admin Credentials</p>
                                    <p style="color: var(--p-text-low); margin-bottom: 0.5rem;">Default Admin:
                                        <code>admin</code> / <code>admin123</code>
                                    </p>
                                </div>
                            </form>
        </div>
    </body>

    </html>