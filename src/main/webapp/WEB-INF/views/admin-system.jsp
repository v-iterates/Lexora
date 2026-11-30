<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>System settings — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <a class="back-link" href="${pageContext.request.contextPath}/admin">← Admin dashboard</a>
    <h1>System settings</h1>
    <c:if test="${saved}"><p role="status">Settings saved.</p></c:if>
    <form class="account-form publishing-form" method="post" action="${pageContext.request.contextPath}/admin/system">
        <input type="hidden" name="token" value="${formToken}">
        <label>Public learner registration
            <select name="registration">
                <option value="open" ${settings.registrationOpen() ? 'selected' : ''}>Open</option>
                <option value="closed" ${settings.registrationOpen() ? '' : 'selected'}>Closed</option>
            </select>
        </label>
        <label>Default target language <input name="defaultLanguage" maxlength="60" value="<c:out value='${settings.defaultLanguage()}'/>" required></label>
        <button class="button button-dark" type="submit">Save settings</button>
    </form>
    <h2>Recent activity</h2>
    <p>Refreshes every 10 seconds while this page is open.</p>
    <div id="activity-feed" data-url="${pageContext.request.contextPath}/admin/system?view=activity">
        <%@ include file="shared/activity-list.jspf" %>
    </div>
    <script src="${pageContext.request.contextPath}/assets/js/activity.js"></script>
</main>
</body>
</html>
