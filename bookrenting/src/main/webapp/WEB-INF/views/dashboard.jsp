<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <!DOCTYPE html>
    <html>

    <head>
        <title>Dashboard - Book Rental System</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
        <script src="https://unpkg.com/@phosphor-icons/web"></script>
    </head>

    <body>
        <header>
            <nav>
                <h1><i class="ph-fill ph-books"></i> Book Rental System</h1>
                <div class="nav-links">
                    <a href="dashboard" class="active">Dashboard</a>
                    <a href="books">Books</a>
                    <a href="customers">Customers</a>
                    <a href="rentals">Rentals</a>
                    <a href="logout" class="logout">Logout</a>
                </div>
            </nav>
        </header>

        <div class="container">
            <div class="user-welcome">
                <h2>Admin Hub</h2>
                <p class="subtitle">Welcome back, ${user.username}. Here is your system overview.</p>
            </div>

            <div class="card-grid">
                <div class="card">
                    <h3>Book Management</h3>
                    <p>Manage the book inventory, add new books, and update details.</p>
                    <a href="books">Manage Inventory &rarr;</a>
                </div>

                <div class="card">
                    <h3>Customer Management</h3>
                    <p>Manage customer profiles, registration, and contact information.</p>
                    <a href="customers">Manage Customers &rarr;</a>
                </div>

                <div class="card">
                    <h3>Rental Management</h3>
                    <p>Handle rental transactions, returns, and history tracking.</p>
                    <a href="rentals">Manage Rentals &rarr;</a>
                </div>
            </div>
        </div>
    </body>

    </html>