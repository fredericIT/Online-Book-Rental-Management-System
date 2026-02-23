<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <!DOCTYPE html>
        <html>

        <head>
            <c:set var="isEdit" value="${customer.id != 0}" />
            <title>${isEdit ? 'Edit Customer' : 'Register Customer'} - Book Rental System</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
            <script src="https://unpkg.com/@phosphor-icons/web"></script>
        </head>

        <body>
            <header>
                <nav>
                    <h1><i class="ph-fill ph-books"></i> Book Rental System</h1>
                    <div class="nav-links">
                        <a href="dashboard">Dashboard</a>
                        <a href="customers" class="active">Customers</a>
                        <a href="logout" class="logout">Logout</a>
                    </div>
                </nav>
            </header>

            <div class="container" style="max-width: 640px; margin-top: 4rem;">
                <div class="section-header" style="text-align: center; margin-bottom: 3rem;">
                    <h2>${isEdit ? 'Edit Customer' : 'Register Customer'}</h2>
                    <p class="subtitle">${isEdit ? 'Update customer details' : 'Register a new customer'}</p>
                </div>

                <div class="card">
                    <% String error=(String) request.getAttribute("error"); if (error==null) { error=(String)
                        session.getAttribute("error"); if (error !=null) { session.removeAttribute("error"); } } if
                        (error !=null) { %>
                        <div class="error-msg">
                            <%= error %>
                        </div>
                        <% } %>

                            <form action="customers" method="post">
                                <input type="hidden" name="id" value="<c:out value='${customer.id}' />" />

                                <div class="form-group">
                                    <label for="name">Name</label>
                                    <input type="text" id="name" name="name" value="<c:out value='${customer.name}' />"
                                        placeholder="Enter name" required>
                                </div>

                                <div class="form-group">
                                    <label for="email">Email</label>
                                    <input type="email" id="email" name="email"
                                        value="<c:out value='${customer.email}' />" placeholder="Enter email" required>
                                </div>

                                <div class="form-group">
                                    <label for="phone">Phone</label>
                                    <input type="text" id="phone" name="phone"
                                        value="<c:out value='${customer.phone}' />" placeholder="Enter phone" required>
                                </div>

                                <div class="form-group">
                                    <label for="address">Mailing Address</label>
                                    <textarea id="address" name="address" rows="3"
                                        placeholder="Street, City, State/Province, ZIP"
                                        required><c:out value='${customer.address}' /></textarea>
                                </div>

                                <div style="margin-top: 2.5rem; display: flex; flex-direction: column; gap: 0.5rem;">
                                    <button type="submit" class="btn btn-primary">${isEdit ? 'Update' :
                                        'Register'}</button>
                                    <a href="customers" class="btn btn-secondary">Cancel</a>
                                </div>
                            </form>
                </div>
            </div>
        </body>

        </html>