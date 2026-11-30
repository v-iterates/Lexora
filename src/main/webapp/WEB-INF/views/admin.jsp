<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin dashboard — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <h1>Admin dashboard</h1>
    <p><a class="button button-dark" href="${pageContext.request.contextPath}/admin/users">Manage users</a></p>
    <p><a class="button button-dark" href="${pageContext.request.contextPath}/admin/system">System settings and activity</a></p>
    <c:if test="${not empty notice}"><p role="status"><c:out value="${notice}"/></p></c:if>
    <c:choose>
        <c:when test="${not empty preview}">
            <a class="back-link" href="${pageContext.request.contextPath}/admin">← Pending lessons</a>
            <h2><c:out value="${preview.title()}"/></h2>
            <p class="submission-preview"><c:out value="${preview.story()}"/></p>
            <c:if test="${not empty preview.culturalNote()}">
                <h3>Cultural note</h3><p><c:out value="${preview.culturalNote()}"/></p>
            </c:if>
            <h3>Reading quiz</h3>
            <c:if test="${empty questions}"><p>No quiz questions.</p></c:if>
            <c:forEach var="question" items="${questions}">
                <p><strong><c:out value="${question.text()}"/></strong></p>
                <c:set var="options" value="${question.options()}"/>
                <ol type="A">
                    <c:forEach var="letter" items="${letters}">
                        <li><c:out value="${options[letter]}"/><c:if test="${question.correctOption() == letter}"> (correct)</c:if></li>
                    </c:forEach>
                </ol>
                <p><c:out value="${question.explanation()}"/></p>
            </c:forEach>
            <form method="post" action="${pageContext.request.contextPath}/admin" class="review-actions">
                <input type="hidden" name="token" value="${formToken}">
                <input type="hidden" name="id" value="${lessonId}">
                <input type="hidden" name="version" value="${preview.version()}">
                <button class="button button-dark" type="submit" name="decision" value="approve">Approve and publish</button>
                <button class="button" type="submit" name="decision" value="reject">Reject</button>
            </form>
        </c:when>
        <c:otherwise>
            <h2>Pending lessons</h2>
            <c:choose>
                <c:when test="${empty entries}"><p>No lessons are waiting for review.</p></c:when>
                <c:otherwise>
                    <table class="progress-table">
                        <thead><tr><th scope="col">Story</th><th scope="col">Instructor</th><th scope="col">Language</th></tr></thead>
                        <tbody>
                        <c:forEach var="entry" items="${entries}">
                            <tr>
                                <th scope="row"><a href="${pageContext.request.contextPath}/admin?id=${entry.id()}"><c:out value="${entry.title()}"/></a></th>
                                <td><c:out value="${entry.instructor()}"/></td>
                                <td><c:out value="${entry.language()}"/> · <c:out value="${entry.level()}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
    <%@ include file="shared/sign-out.jspf" %>
</main>
</body>
</html>
