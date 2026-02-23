<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>Members - Book Rental System</title>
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
                        <a href="customers" class="active">Customers</a>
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

                            <div
                                style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 3rem;">
                                <div class="section-header">
                                    <h2>Customer Management</h2>
                                    <p class="subtitle">Manage customer profiles and information.</p>
                                </div>
                                <a href="customers?action=new" class="btn btn-primary" style="width: auto;">
                                    Register Customer
                                </a>
                            </div>

                            <div class="table-container">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Name</th>
                                            <th>Email</th>
                                            <th>Phone</th>
                                            <th>Status</th>
                                            <th style="text-align: right;">Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="customer" items="${listCustomers}">
                                            <tr>
                                                <td
                                                    style="color: var(--p-text-low); font-family: monospace; font-size: 0.8125rem;">
                                                    #
                                                    <c:out value="${customer.id}" />
                                                </td>
                                                <td style="font-weight: 600; color: var(--p-text-high);">
                                                    <c:out value="${customer.name}" />
                                                </td>
                                                <td>
                                                    <c:out value="${customer.email}" />
                                                </td>
                                                <td style="font-variant-numeric: tabular-nums;">
                                                    <c:out value="${customer.phone}" />
                                                </td>
                                                <td>
                                                    <span class="badge badge-success">Active</span>
                                                </td>
                                                <td class="actions">
                                                    <a href="customers?action=edit&id=<c:out value='${customer.id}' />"
                                                        class="edit">Edit</a>
                                                    <a href="customers?action=delete&id=<c:out value='${customer.id}' />"
                                                        class="delete"
                                                        onclick="return confirm('Delete this customer account?')">Delete</a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                                <c:if test="${empty listCustomers}">
                                    <div style="padding: 5rem 2rem; text-align: center; color: var(--p-text-low);">
                                        <p style="font-size: 1.125rem;">No customers found.</p>
                                        <p style="font-size: 0.875rem;">New customers will appear here after
                                            registration.</p>
                                    </div>
                                </c:if>
                            </div>
            </div>
        </body>

        </html>