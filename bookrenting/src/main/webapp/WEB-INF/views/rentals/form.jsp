<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>New Transaction - Book Rental System</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
            <script src="https://unpkg.com/@phosphor-icons/web"></script>
        </head>

        <body>
            <header>
                <nav>
                    <h1><i class="ph-fill ph-books"></i> Book Rental System</h1>
                    <div class="nav-links">
                        <a href="dashboard">Dashboard</a>
                        <a href="rentals" class="active">Rentals</a>
                        <a href="logout" class="logout">Logout</a>
                    </div>
                </nav>
            </header>

            <div class="container" style="max-width: 540px; margin-top: 4rem;">
                <div class="section-header" style="text-align: center; margin-bottom: 3rem;">
                    <h2>New Rental</h2>
                    <p class="subtitle">Complete the fields below to create a new rental transaction.</p>
                </div>

                <div class="card">
                    <% String error=(String) request.getAttribute("error"); if (error==null) { error=(String)
                        session.getAttribute("error"); if (error !=null) { session.removeAttribute("error"); } } if
                        (error !=null) { %>
                        <div class="error-msg">
                            <%= error %>
                        </div>
                        <% } %>

                            <form action="rentals" method="post">
                                <div class="form-group">
                                    <label for="customerId">Select Customer</label>
                                    <select id="customerId" name="customerId" required>
                                        <option value="">-- Select Customer --</option>
                                        <c:forEach var="customer" items="${listCustomers}">
                                            <option value="${customer.id}">
                                                <c:out value="${customer.name}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div class="form-group">
                                    <label for="bookId">Select Book</label>
                                    <select id="bookId" name="bookId" required>
                                        <option value="">-- Select Book --</option>
                                        <c:forEach var="book" items="${listBooks}">
                                            <option value="${book.id}" ${book.availableQuantity <=0 ? 'disabled' : '' }>
                                                <c:out value="${book.title}" />
                                                (Available:
                                                <c:out value="${book.availableQuantity}" />)
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div style="margin-top: 3rem; display: flex; flex-direction: column; gap: 0.5rem;">
                                    <button type="submit" class="btn btn-primary">Process Rental</button>
                                    <a href="rentals" class="btn btn-secondary">Cancel</a>
                                </div>
                            </form>
                </div>
            </div>
        </body>

        </html>