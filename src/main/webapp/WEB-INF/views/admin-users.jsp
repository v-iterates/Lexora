<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Manage users — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <a class="back-link" href="${pageContext.request.contextPath}/admin">← Admin dashboard</a>
    <h1>Manage users</h1>
    <c:if test="${not empty notice}"><p role="status"><c:out value="${notice}"/></p></c:if>
    <c:if test="${not empty error}"><p role="alert"><c:out value="${error}"/></p></c:if>
    <table class="progress-table">
        <thead><tr><th scope="col">Name</th><th scope="col">Email</th><th scope="col">Role</th><th scope="col">Status</th><th scope="col">Actions</th></tr></thead>
        <tbody>
            <c:forEach var="user" items="${users}">
                <tr>
                    <th scope="row"><c:out value="${user.name()}"/></th>
                    <td><c:out value="${user.email()}"/></td>
                    <td>${user.role().name()}</td>
                    <td>${user.active() ? 'Active' : 'Inactive'}</td>
                    <td>
                        <c:choose>
                            <c:when test="${user.role().name() == 'ADMIN'}">Protected</c:when>
                            <c:otherwise><a href="${pageContext.request.contextPath}/admin/users?id=${user.id()}#account-form">Edit</a></c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
    <h2 id="account-form">${empty editing ? 'Create an account' : 'Edit account'}</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/users" class="account-form publishing-form">
        <input type="hidden" name="token" value="${formToken}">
        <input type="hidden" name="action" value="${empty editing ? 'create' : 'update'}">
        <c:if test="${not empty editing}"><input type="hidden" name="id" value="${editing.id()}"></c:if>
        <label>Name <input name="name" maxlength="100" value="<c:out value='${param.name == null ? editing.name() : param.name}'/>" required></label>
        <label>Email <input name="email" type="email" maxlength="150" value="<c:out value='${param.email == null ? editing.email() : param.email}'/>" required></label>
        <label>Role
            <select name="role" required>
                <c:set var="selectedRole" value="${empty param.role ? editing.role() : param.role}"/>
                <c:forEach var="role" items="${roles}">
                    <option value="${role.name()}" ${role.name() == selectedRole.toString() ? 'selected' : ''}>${role.name()}</option>
                </c:forEach>
            </select>
        </label>
        <c:choose>
            <c:when test="${empty editing}">
                <label>Initial password <input type="password" name="password" minlength="12" maxlength="128" autocomplete="new-password" required></label>
                <small>Use at least 12 characters.</small>
            </c:when>
            <c:otherwise>
                <label>Status
                    <select name="active">
                        <option value="yes" ${editing.active() ? 'selected' : ''}>Active</option>
                        <option value="no" ${editing.active() ? '' : 'selected'}>Inactive</option>
                    </select>
                </label>
            </c:otherwise>
        </c:choose>
        <button class="button button-dark" type="submit">${empty editing ? 'Create account' : 'Save changes'}</button>
    </form>
    <c:if test="${not empty editing}">
        <details class="sign-out">
            <summary>Delete account</summary>
            <p>Deleting this account can remove its saved progress and posts. To keep these records, set the account to Inactive.</p>
            <form method="post" action="${pageContext.request.contextPath}/admin/users">
                <input type="hidden" name="token" value="${formToken}">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="${editing.id()}">
                <label><input type="checkbox" name="confirm" value="yes" required> Confirm permanent deletion</label>
                <button class="button button-dark" type="submit">Delete account</button>
            </form>
        </details>
        <p><a href="${pageContext.request.contextPath}/admin/users">Cancel edit</a></p>
    </c:if>
    <%@ include file="shared/sign-out.jspf" %>
</main>
</body>
</html>
