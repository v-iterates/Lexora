<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My progress — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <h1>My progress</h1>
    <p>Signed in as <c:out value="${learner.name()}"/>. Submit a story quiz to save your progress.</p>
    <c:choose>
        <c:when test="${empty entries}"><p>No stories are available yet.</p></c:when>
        <c:otherwise>
            <table class="progress-table">
                <thead><tr><th scope="col">Story</th><th scope="col">Best score</th><th scope="col">Attempts</th></tr></thead>
                <tbody>
                <c:forEach var="entry" items="${entries}">
                    <tr>
                        <th scope="row"><a href="${pageContext.request.contextPath}/lesson?id=${entry.lessonId()}"><c:out value="${entry.title()}"/></a></th>
                        <td>
                            <c:choose>
                                <c:when test="${entry.bestScore() != null}">${entry.bestScore()}%</c:when>
                                <c:otherwise>Not attempted</c:otherwise>
                            </c:choose>
                        </td>
                        <td>${entry.attempts()}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
    <form class="sign-out" method="post" action="${pageContext.request.contextPath}/account">
        <input type="hidden" name="mode" value="logout">
        <input type="hidden" name="token" value="${formToken}">
        <button class="button button-dark" type="submit">Sign out</button>
    </form>
</main>
</body>
</html>
