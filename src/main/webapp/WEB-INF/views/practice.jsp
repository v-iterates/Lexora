<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Vocabulary practice — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <a class="back-link" href="${pageContext.request.contextPath}/lesson?id=${lesson.lessonId}">← Back to the story</a>
    <h1>Vocabulary practice</h1>
    <p><c:out value="${lesson.title}"/></p>
    <h2><c:out value="${term}"/></h2>
    <c:choose>
        <c:when test="${correct != null}">
            <p role="status">${correct ? 'Correct.' : 'Try again next time.'} The meaning is <strong><c:out value="${meaning}"/></strong>.</p>
            <a class="button button-dark" href="${pageContext.request.contextPath}/practice?id=${lesson.lessonId}&amp;step=${next}">Next word</a>
        </c:when>
        <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/practice">
                <input type="hidden" name="id" value="${lesson.lessonId}">
                <input type="hidden" name="step" value="${step}">
                <fieldset class="quiz-question">
                    <legend>Choose the English meaning</legend>
                    <c:forEach var="option" items="${options}">
                        <label><input type="radio" name="choice" value="<c:out value='${option}'/>" required> <c:out value="${option}"/></label>
                    </c:forEach>
                </fieldset>
                <button type="submit" class="button button-dark">Check answer</button>
            </form>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
