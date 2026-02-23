<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>Inventory - Book Rental System</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
            <script src="https://unpkg.com/@phosphor-icons/web"></script>
        </head>

        <body>
            <header>
                <nav>
                    <h1><i class="ph-fill ph-books"></i> Book Rental System</h1>
                    <div class="nav-links">
                        <a href="dashboard">Dashboard</a>
                        <a href="books" class="active">Books</a>
                        <a href="customers">Customers</a>
                        <a href="rentals">Rentals</a>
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

                        <%-- Schema Repair Log (Legacy Support) --%>
                            <c:if test="${not empty repairLog}">
                                <div class="badge badge-error"
                                    style="display: block; padding: 1rem; border-radius: var(--r-sm); margin-bottom: 2rem;">
                                    <p
                                        style="font-weight: 700; text-transform: uppercase; font-size: 0.7rem; margin-bottom: 0.25rem;">
                                        Infrastructure Advisory</p>
                                    <c:out value="${repairLog}" />
                                </div>
                            </c:if>

                            <div style="font-size: 0.75rem; color: var(--p-text-low); margin-bottom: 1rem;">
                                [System Diagnostic:
                                <c:out value="${diag}" />]
                            </div>

                            <div
                                style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 3rem;">
                                <div class="section-header">
                                    <h2>Book Management</h2>
                                    <p class="subtitle">Manage the book inventory and details.</p>
                                </div>
                                <a href="books?action=new" class="btn btn-primary" style="width: auto;">
                                    Add Book
                                </a>
                            </div>

                            <div class="table-container">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Title</th>
                                            <th>Author</th>
                                            <th>ISBN</th>
                                            <th>Available Quantity</th>
                                            <th style="text-align: right;">Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="book" items="${listBooks}">
                                            <tr>
                                                <td
                                                    style="color: var(--p-text-low); font-family: monospace; font-size: 0.8125rem;">
                                                    #
                                                    <c:out value="${book.id}" />
                                                </td>
                                                <td style="font-weight: 600; color: var(--p-text-high);">
                                                    <c:out value="${book.title}" />
                                                </td>
                                                <td>
                                                    <c:out value="${book.author}" />
                                                </td>
                                                <td style="font-family: monospace; font-size: 0.8125rem;">
                                                    <c:out value="${book.isbn}" />
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${book.availableQuantity > 3}">
                                                            <span class="badge badge-success">
                                                                <c:out value="${book.availableQuantity}" /> in stock
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${book.availableQuantity > 0}">
                                                            <span class="badge"
                                                                style="background: var(--p-warning-bg); color: var(--p-warning);">
                                                                <c:out value="${book.availableQuantity}" /> low stock
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge badge-error">Out of stock</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="actions">
                                                    <a href="books?action=edit&id=<c:out value='${book.id}' />"
                                                        class="edit">Edit</a>
                                                    <a href="books?action=delete&id=<c:out value='${book.id}' />"
                                                        class="delete"
                                                        onclick="return confirm('Delete this book?')">Delete</a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                                <c:if test="${empty listBooks}">
                                    <div style="padding: 5rem 2rem; text-align: center; color: var(--p-text-low);">
                                        <p style="font-size: 1.125rem;">No books found in the inventory.</p>
                                        <p style="font-size: 0.875rem;">Start by adding a new book using the button
                                            above.</p>
                                    </div>
                                </c:if>
                            </div>
            </div>
        </body>

        </html>