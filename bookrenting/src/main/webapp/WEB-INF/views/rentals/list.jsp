<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>Operations - Book Rental System</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
            <script src="https://unpkg.com/@phosphor-icons/web"></script>
        </head>

        <body>
            <header>
                <nav>
                    <h1><i class="ph-fill ph-books"></i> Book Rental System</h1>
                    <div class="nav-links">
                        <a href="dashboard">Dashboard</a>
                        <a href="books">Books</a>
                        <a href="customers">Customers</a>
                        <a href="rentals" class="active">Rentals</a>
                        <a href="logout" class="logout">Logout</a>
                    </div>
                </nav>
            </header>

            <div class="container">
                <% String error=(String) request.getAttribute("error"); if (error==null) { error=(String)
                    session.getAttribute("error"); if (error !=null) { session.removeAttribute("error"); } } if (error
                    !=null) { %>
                    <div class="error-msg">
                        <%= error %>
                    </div>
                    <% } %>

                        <div
                            style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 3rem;">
                            <div class="section-header">
                                <h2>Rental Management</h2>
                                <p class="subtitle">Manage book rental transactions.</p>
                            </div>
                            <a href="rentals?action=new" class="btn btn-primary" style="width: auto;">
                                New Rental
                            </a>
                        </div>

                        <div class="table-container">
                            <table>
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Customer</th>
                                        <th>Book</th>
                                        <th>Rental Date</th>
                                        <th>Return Date</th>
                                        <th>Status</th>
                                        <th style="text-align: right;">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="rental" items="${listRentals}">
                                        <tr>
                                            <td
                                                style="color: var(--p-text-low); font-family: monospace; font-size: 0.8125rem;">
                                                #
                                                <c:out value="${rental.id}" />
                                            </td>
                                            <td style="font-weight: 600; color: var(--p-text-high);">
                                                <c:out value="${rental.customerName}" />
                                            </td>
                                            <td>
                                                <c:out value="${rental.bookTitle}" />
                                            </td>
                                            <td>
                                                <c:out value="${rental.rentalDate}" />
                                            </td>
                                            <td style="color: var(--p-text-low);">
                                                <c:out value="${rental.returnDate != null ? rental.returnDate : '-'}" />
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${rental.status == 'RENTED'}">
                                                        <span class="badge"
                                                            style="background: var(--p-warning-bg); color: var(--p-warning);">RENTED</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge badge-success">RETURNED</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="actions">
                                                <c:if test="${rental.status == 'RENTED'}">
                                                    <a href="rentals?action=return&id=<c:out value='${rental.id}' />"
                                                        class="edit"
                                                        style="background: var(--p-success); color: white; width: auto; padding: 0.5rem 1rem;">
                                                        Return
                                                    </a>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                            <c:if test="${empty listRentals}">
                                <div style="padding: 5rem 2rem; text-align: center; color: var(--p-text-low);">
                                    <p style="font-size: 1.125rem;">No rental records found.</p>
                                    <p style="font-size: 0.875rem;">Start a new rental to see activity here.</p>
                                </div>
                            </c:if>
                        </div>
            </div>
        </body>

        </html>