<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <!DOCTYPE html>
    <html>

    <head>
        <title>Register - Book Rental System</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
        <script src="https://unpkg.com/@phosphor-icons/web"></script>
    </head>

    <body>
        <div class="login-container">
            <div style="text-align: center; margin-bottom: 2rem;">
                <i class="ph-fill ph-books" style="font-size: 3.5rem; color: var(--p-emerald);"></i>
            </div>
            <h2>User Registration</h2>
            <p style="text-align: center; color: var(--p-text-med); margin-bottom: 2rem;">Join the Book Rental System.
                Create your account below.</p>

            <% String error=(String) request.getAttribute("error"); if (error !=null) { %>
                <div class="error-msg">
                    <%= error %>
                </div>
                <% } %>

                    <form action="register" method="post">
                        <div class="form-group">
                            <label for="username">Username</label>
                            <input type="text" id="username" name="username" placeholder="Choose a username" required>
                        </div>
                        <div class="form-group">
                            <label for="password">Password</label>
                            <input type="password" id="password" name="password" placeholder="••••••••" required>
                        </div>
                        <div class="form-group">
                            <label for="confirmPassword">Confirm Password</label>
                            <input type="password" id="confirmPassword" name="confirmPassword" placeholder="••••••••"
                                required>
                        </div>

                        <div class="form-group">
                            <label for="role">User Role</label>
                            <select id="role" name="role" required>
                                <option value="STAFF">Staff Member</option>
                                <option value="ADMIN">Administrator</option>
                                <option value="CUSTOMER">Customer</option>
                            </select>
                        </div>

                        <button type="submit" class="btn btn-primary">Register</button>

                        <div
                            style="margin-top: 1.5rem; text-align: center; font-size: 0.875rem; color: var(--p-text-med);">
                            Already have an account? <a href="login"
                                style="color: var(--p-emerald); font-weight: 700; text-decoration: none;">Login here</a>
                        </div>
                    </form>
        </div>
    </body>

    </html>