<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <!DOCTYPE html>
        <html>

        <head>
            <c:set var="isEdit" value="${book.id != 0}" />
            <title>${isEdit ? 'Edit Book' : 'Add Book'} - Book Rental System</title>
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
                        <a href="logout" class="logout">Logout</a>
                    </div>
                </nav>
            </header>

            <div class="container" style="max-width: 640px; margin-top: 4rem;">
                <div class="section-header" style="text-align: center; margin-bottom: 3rem;">
                    <h2>${isEdit ? 'Edit Book' : 'Add New Book'}</h2>
                    <p class="subtitle">${isEdit ? 'Update details of an existing book' : 'Enter book details to add to
                        inventory'}</p>
                </div>

                <div class="card">
                    <% String error=(String) request.getAttribute("error"); if (error==null) { error=(String)
                        session.getAttribute("error"); if (error !=null) { session.removeAttribute("error"); } } if
                        (error !=null) { %>
                        <div class="error-msg">
                            <%= error %>
                        </div>
                        <% } %>

                            <form action="books" method="post">
                                <input type="hidden" name="id" value="<c:out value='${book.id}' />" />

                                <div class="form-group">
                                    <label for="title">Title</label>
                                    <input type="text" id="title" name="title" value="<c:out value='${book.title}' />"
                                        placeholder="Enter book title" required>
                                </div>

                                <div class="form-group">
                                    <label for="author">Author</label>
                                    <input type="text" id="author" name="author"
                                        value="<c:out value='${book.author}' />" placeholder="Enter author name"
                                        required>
                                </div>

                                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1.5rem;">
                                    <div class="form-group">
                                        <label for="isbn">ISBN</label>
                                        <input type="text" id="isbn" name="isbn" value="<c:out value='${book.isbn}' />"
                                            placeholder="Enter ISBN" required>
                                    </div>

                                    <div class="form-group">
                                        <label for="quantity">Quantity</label>
                                        <input type="number" id="quantity" name="quantity"
                                            value="<c:out value='${book.quantity}' />" min="0" required>
                                    </div>
                                </div>

                                <div style="margin-top: 2.5rem; display: flex; flex-direction: column; gap: 0.5rem;">
                                    <button type="submit" class="btn btn-primary">${isEdit ? 'Update Book' :
                                        'Add Book'}</button>
                                    <a href="books" class="btn btn-secondary">Cancel</a>
                                </div>
                            </form>
                </div>
            </div>
        </body>

        </html>