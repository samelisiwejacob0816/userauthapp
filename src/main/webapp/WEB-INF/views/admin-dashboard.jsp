<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard - User Auth App</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .admin-container {
            max-width: 1200px;
        }
        .users-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }
        .users-table th, .users-table td {
            border: 1px solid #ddd;
            padding: 12px;
            text-align: left;
        }
        .users-table th {
            background-color: #f2f2f2;
            font-weight: bold;
        }
        .users-table tr:nth-child(even) {
            background-color: #f9f9f9;
        }
        .role-badge {
            padding: 4px 8px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: bold;
        }
        .role-admin {
            background-color: #e74c3c;
            color: white;
        }
        .role-user {
            background-color: #3498db;
            color: white;
        }
        .admin-actions {
            margin-bottom: 30px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
    </style>
</head>
<body>
    <div class="container admin-container">
        <div class="header">
            <h2>Admin Dashboard</h2>
            <div class="user-info">
                Welcome, <strong>${user.fullName}</strong>!
                (<span class="role role-admin">ADMIN</span>)
                <a href="${pageContext.request.contextPath}/profile" class="btn btn-secondary">My Profile</a>
                <form action="${pageContext.request.contextPath}/logout" method="post" style="display: inline;">
                    <button type="submit" class="btn btn-secondary">Logout</button>
                </form>
            </div>
        </div>

        <div class="admin-actions">
            <h3>User Management</h3>
            <span>Total Users: ${users.size()}</span>
        </div>

        <c:if test="${not empty users}">
            <table class="users-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Full Name</th>
                        <th>Role</th>
                        <th>Created At</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="user" items="${users}">
                        <tr>
                            <td>${user.id}</td>
                            <td>${user.username}</td>
                            <td>${user.email}</td>
                            <td>${user.fullName}</td>
                            <td>
                                <span class="role-badge ${user.role == 'ADMIN' ? 'role-admin' : 'role-user'}">
                                    ${user.role}
                                </span>
                            </td>
                            <td>${user.createdAt}</td>
                            <td>Active</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:if>

        <c:if test="${empty users}">
            <div class="alert alert-error">No users found in the system.</div>
        </c:if>

        <div class="profile-section">
            <h3>Admin Actions</h3>
            <div style="display: flex; gap: 10px;">
                <a href="${pageContext.request.contextPath}/profile" class="btn btn-primary">Back to Profile</a>
                <button class="btn btn-primary" onclick="refreshPage()">Refresh User List</button>
            </div>
        </div>
    </div>

    <script>
        function refreshPage() {
            location.reload();
        }
    </script>
</body>
</html>