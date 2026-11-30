<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Discussion — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <a class="back-link" href="${pageContext.request.contextPath}/${empty topic ? 'progress' : 'discussion'}">← ${empty topic ? 'My progress' : 'All discussions'}</a>
    <h1><c:choose><c:when test="${empty topic}">Learner discussion</c:when><c:otherwise><c:out value="${topic.title()}"/></c:otherwise></c:choose></h1>
    <c:if test="${posted}"><p role="status">Posted.</p></c:if>
    <c:if test="${not empty error}"><p role="alert"><c:out value="${error}"/></p></c:if>
    <c:choose>
        <c:when test="${empty topic}">
            <c:if test="${empty posts}"><p>No discussions yet.</p></c:if>
            <ul class="discussion-topics">
                <c:forEach var="post" items="${posts}">
                    <li><a href="${pageContext.request.contextPath}/discussion?topic=${post.id()}"><c:out value="${post.title()}"/></a> · Learner ${post.author()}</li>
                </c:forEach>
            </ul>
        </c:when>
        <c:otherwise>
            <article class="learning-panel"><strong>Learner ${topic.author()}</strong><p><c:out value="${topic.body()}"/></p></article>
            <h2>Replies</h2>
            <c:if test="${empty posts}"><p>No replies yet.</p></c:if>
            <c:forEach var="post" items="${posts}">
                <article class="learning-panel"><strong>Learner ${post.author()}</strong><p><c:out value="${post.body()}"/></p></article>
            </c:forEach>
        </c:otherwise>
    </c:choose>
    <h2>${empty topic ? 'Start a discussion' : 'Reply'}</h2>
    <p>Posts are visible to signed-in learners. Keep personal and contact details out of your posts.</p>
    <form class="account-form publishing-form" method="post" action="${pageContext.request.contextPath}/discussion">
        <input type="hidden" name="token" value="${formToken}">
        <c:choose>
            <c:when test="${empty topic}"><label>Topic <input name="title" maxlength="180" value="<c:out value='${param.title}'/>" required></label></c:when>
            <c:otherwise><input type="hidden" name="topic" value="${topic.id()}"></c:otherwise>
        </c:choose>
        <label>Message <textarea name="body" rows="4" maxlength="2000" required><c:out value="${param.body}"/></textarea></label>
        <button class="button button-dark" type="submit">${empty topic ? 'Post topic' : 'Post reply'}</button>
    </form>
</main>
</body>
</html>
