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
    <div class="review-actions">
        <a class="button button-dark" href="${pageContext.request.contextPath}/profile">My profile</a>
        <a class="button button-dark" href="${pageContext.request.contextPath}/discussion">Learner discussion</a>
    </div>
    <c:choose>
        <c:when test="${empty entries}"><p>No stories are available yet.</p></c:when>
        <c:otherwise>
            <p><label>Stories with a quiz attempt <progress value="${completed}" max="${entries.size()}"></progress> ${completed} of ${entries.size()}</label></p>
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
    <h2>Instructor feedback</h2>
    <c:if test="${empty feedback}"><p>No feedback yet.</p></c:if>
    <c:forEach var="entry" items="${feedback}">
        <article class="learning-panel"><strong><c:out value="${entry.person()}"/> · <c:out value="${entry.lesson()}"/></strong><p><c:out value="${entry.message()}"/></p></article>
    </c:forEach>
    <%@ include file="shared/sign-out.jspf" %>
</main>
</body>
</html>
