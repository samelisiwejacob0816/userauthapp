<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>User Profile - User Auth App</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- TEMPORARY DEBUG -->
<div style="background: yellow; padding: 10px; margin: 10px 0; border: 2px solid red;">
    <strong>DEBUG INFO:</strong><br>
    User Role: <span style="color: blue;">${user.role}</span><br>
    Is Admin (user.admin): <span style="color: red;">${user.admin}</span><br>
    Username: ${user.username}<br>
    Session User: ${sessionScope.user}
</div>

    <div class="container">
        <div class="header">
            <h2>User Profile</h2>
            <div class="user-info">
                Welcome, <strong>${user.fullName}</strong>!
                (<span class="role">${user.role}</span>)

                <!-- Admin Dashboard Link - FIXED CONDITION -->
                <c:if test="${user.admin}">
                    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Admin Dashboard</a>
                </c:if>

                <form action="${pageContext.request.contextPath}/logout" method="post" style="display: inline;">
                    <button type="submit" class="btn btn-secondary">Logout</button>
                </form>
            </div>
        </div>

        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <div class="profile-section">
            <h3>Profile Information</h3>

            <form action="${pageContext.request.contextPath}/profile" method="post">
                <input type="hidden" name="action" value="updateProfile">

                <div class="form-group">
                    <label for="username">Username:</label>
                    <input type="text" id="username" value="${user.username}" readonly
                           class="readonly-field">
                    <small>Username cannot be changed</small>
                </div>

                <div class="form-group">
                    <label for="email">Email:</label>
                    <input type="email" id="email" name="email" value="${user.email}" required>
                </div>

                <div class="form-group">
                    <label for="fullName">Full Name:</label>
                    <input type="text" id="fullName" name="fullName" value="${user.fullName}" required>
                </div>

                <div class="form-group">
                    <label>Role:</label>
                    <input type="text" value="${user.role}" readonly class="readonly-field">
                </div>

                <div class="form-group">
                    <label>Member Since:</label>
                    <input type="text" value="${user.createdAt}" readonly class="readonly-field">
                </div>

                <button type="submit" class="btn btn-primary">Update Profile</button>
            </form>
        </div>

        <div class="profile-section">
            <h3>Change Password</h3>

            <form action="${pageContext.request.contextPath}/profile" method="post">
                <input type="hidden" name="action" value="updatePassword">

                <div class="form-group">
                    <label for="currentPassword">Current Password:</label>
                    <input type="password" id="currentPassword" name="currentPassword" required>
                </div>

                <div class="form-group">
                    <label for="newPassword">New Password:</label>
                    <input type="password" id="newPassword" name="newPassword" required
                           minlength="8">
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm New Password:</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required>
                </div>

                <button type="submit" class="btn btn-primary">Change Password</button>
            </form>
        </div>
    </div>
</body>
</html>