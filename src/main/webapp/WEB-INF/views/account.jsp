<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Account — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <h1>${registering ? 'Create a learner account' : 'Sign in'}</h1>
    <c:if test="${not empty formError}"><p role="alert"><c:out value="${formError}"/></p></c:if>
    <form class="account-form" action="${pageContext.request.contextPath}/account" method="post">
        <input type="hidden" name="mode" value="${registering ? 'register' : 'login'}">
        <input type="hidden" name="token" value="${formToken}">
        <c:if test="${registering}">
            <label>Name <input name="name" autocomplete="name" maxlength="100" required></label>
        </c:if>
        <label>Email <input name="email" type="email" autocomplete="email" maxlength="150" required></label>
        <label>Password
            <c:choose>
                <c:when test="${registering}">
                    <input name="password" type="password" autocomplete="new-password"
                           minlength="12" maxlength="128" aria-describedby="password-help" required>
                    <small id="password-help">Use at least 12 characters.</small>
                </c:when>
                <c:otherwise>
                    <input name="password" type="password" autocomplete="current-password" maxlength="128" required>
                </c:otherwise>
            </c:choose>
        </label>
        <button class="button button-dark" type="submit">${registering ? 'Create account' : 'Sign in'}</button>
    </form>
    <p>
        <c:choose>
            <c:when test="${registering}"><a href="${pageContext.request.contextPath}/account">Already have an account? Sign in</a></c:when>
            <c:when test="${registrationOpen}"><a href="${pageContext.request.contextPath}/account?mode=register">Create a learner account</a></c:when>
            <c:otherwise>Public registration is closed.</c:otherwise>
        </c:choose>
    </p>
</main>
</body>
</html>
