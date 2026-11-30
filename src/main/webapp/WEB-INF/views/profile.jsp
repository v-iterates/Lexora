<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My profile — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <a class="back-link" href="${pageContext.request.contextPath}/progress">← My progress</a>
    <h1>My profile</h1>
    <c:if test="${saved}"><p role="status">Profile saved.</p></c:if>
    <c:if test="${not empty error}"><p role="alert"><c:out value="${error}"/></p></c:if>
    <form class="account-form" method="post" action="${pageContext.request.contextPath}/profile">
        <input type="hidden" name="token" value="${formToken}">
        <label>Name <input name="name" maxlength="100" value="<c:out value='${profile.name()}'/>" required></label>
        <label>Email <input name="email" type="email" maxlength="150" value="<c:out value='${profile.email()}'/>" required></label>
        <label>Target language <input name="language" maxlength="60" value="<c:out value='${profile.language()}'/>" required></label>
        <button class="button button-dark" type="submit">Save profile</button>
    </form>
</main>
</body>
</html>
