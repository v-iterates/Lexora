<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Instructor progress — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <a class="back-link" href="${pageContext.request.contextPath}/instructor">← Instructor dashboard</a>
    <h1>Learner progress and feedback</h1>
    <c:if test="${sent}"><p role="status">Feedback sent.</p></c:if>
    <h2>Lesson analytics</h2>
    <c:if test="${empty analytics}"><p>Submit a lesson to start tracking its results.</p></c:if>
    <c:if test="${not empty analytics}">
        <table class="progress-table">
            <thead><tr><th scope="col">Lesson</th><th scope="col">Learners</th><th scope="col">Attempts</th><th scope="col">Average best score</th></tr></thead>
            <tbody>
            <c:forEach var="row" items="${analytics}">
                <tr><th scope="row"><c:out value="${row.lesson()}"/></th><td>${row.learners()}</td><td>${row.attempts()}</td>
                    <td><c:choose><c:when test="${row.averageBest() != null}"><meter min="0" max="100" value="${row.averageBest()}"></meter> ${row.averageBest()}%</c:when><c:otherwise>—</c:otherwise></c:choose></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:if>
    <h2>Learner results</h2>
    <c:if test="${empty results}"><p>No learners have submitted a quiz for your lessons.</p></c:if>
    <c:forEach var="result" items="${results}">
        <section class="learning-panel">
            <h3><c:out value="${result.learner()}"/> · <c:out value="${result.lesson()}"/></h3>
            <p>Best score ${result.score()}% · Attempts ${result.attempts()}</p>
            <form class="account-form publishing-form" method="post" action="${pageContext.request.contextPath}/instructor/progress">
                <input type="hidden" name="token" value="${formToken}">
                <input type="hidden" name="learner" value="${result.learnerId()}">
                <input type="hidden" name="lesson" value="${result.lessonId()}">
                <label>Feedback <textarea name="message" maxlength="1000" rows="2" required></textarea></label>
                <button class="button button-dark" type="submit">Send feedback</button>
            </form>
        </section>
    </c:forEach>
    <h2>Sent feedback</h2>
    <c:if test="${empty feedback}"><p>No feedback sent yet.</p></c:if>
    <c:forEach var="entry" items="${feedback}">
        <article class="learning-panel"><strong><c:out value="${entry.person()}"/> · <c:out value="${entry.lesson()}"/></strong><p><c:out value="${entry.message()}"/></p></article>
    </c:forEach>
</main>
</body>
</html>
