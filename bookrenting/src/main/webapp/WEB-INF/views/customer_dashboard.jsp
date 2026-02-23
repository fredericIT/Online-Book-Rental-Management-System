<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>My Account - Book Rental System</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
            <script src="https://unpkg.com/@phosphor-icons/web"></script>
        </head>

        <body>
            <header>
                <nav>
                    <h1><i class="ph-fill ph-books"></i> Book Rental System</h1>
                    <div class="nav-links">
                        <span>Welcome, <strong>
                                <c:out value="${user.username}" />
                            </strong></span>
                        <a href="logout" class="logout">Logout</a>
                    </div>
                </nav>
            </header>

            <div class="container">
                <div class="user-welcome">
                    <h2>My Dashboard</h2>
                    <p class="subtitle">Quick access to your profile and rental history.</p>
                </div>

                <div class="card" style="max-width: 440px; margin-bottom: 4rem;">
                    <h3 style="margin-bottom: 1.5rem;">My Account Details</h3>
                    <div style="display: flex; flex-direction: column; gap: 0.875rem;">
                        <p style="margin-bottom: 0;">
                            <span style="color: var(--p-text-low); font-weight: 500;">User ID:</span>
                            <span style="font-family: monospace; font-weight: 600;">#
                                <c:out value="${user.id}" />
                            </span>
                        </p>
                        <p style="margin-bottom: 0;">
                            <span style="color: var(--p-text-low); font-weight: 500;">Username:</span>
                            <span style="font-weight: 600;">
                                <c:out value="${user.username}" />
                            </span>
                        </p>
                        <p style="margin-bottom: 0;">
                            <span style="color: var(--p-text-low); font-weight: 500;">Role:</span>
                            <span class="badge badge-success">
                                <c:out value="${user.role}" />
                            </span>
                        </p>
                    </div>
                </div>

                <div class="section-header" style="margin-bottom: 2rem;">
                    <h3>My Rentals</h3>
                    <p class="subtitle">History of your rentals with the Book Rental System.</p>
                </div>

                <div class="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>Book</th>
                                <th>Rental Date</th>
                                <th>Return Date</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="rental" items="${rentals}">
                                <tr>
                                    <td style="font-weight: 600; color: var(--p-text-high);">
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
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                    <c:if test="${empty rentals}">
                        <div style="padding: 5rem 2rem; text-align: center; color: var(--p-text-low);">
                            <p style="font-size: 1.125rem;">No rentals found in your history.</p>
                            <p style="font-size: 0.875rem;">Visit the library to rent your first book!</p>
                        </div>
                    </c:if>
                </div>
            </div>
        </body>

        </html>