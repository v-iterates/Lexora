<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reading quiz — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="reading-page quiz-page">
    <a class="back-link" href="${pageContext.request.contextPath}/lesson?id=${lesson.lessonId}">← Back to the story</a>
    <header class="reading-heading">
        <p class="eyebrow">Reading quiz</p>
        <h1><c:out value="${lesson.title}"/></h1>
    </header>
    <section class="story-paper">
        <c:if test="${bestScore != null}">
            <p>${signedIn ? 'Best saved score' : 'Best score this session'} <strong>${bestScore}%</strong></p>
        </c:if>
        <c:choose>
            <c:when test="${percentage != null}">
                <h2>${correctCount} of ${questions.size()} correct (${percentage}%)</h2>
                <ol class="quiz-results">
                    <c:forEach var="question" items="${questions}">
                        <c:set var="selected" value="${answers[question.id()]}"/>
                        <c:set var="options" value="${question.options()}"/>
                        <li>
                            <strong><c:out value="${question.text()}"/></strong>
                            <p>Your answer: <c:out value="${options[selected]}"/>
                                (${selected == question.correctOption() ? 'Correct' : 'Incorrect'})</p>
                            <p>Correct answer: <c:out value="${options[question.correctOption()]}"/></p>
                            <c:if test="${not empty question.explanation()}">
                                <p><c:out value="${question.explanation()}"/></p>
                            </c:if>
                        </li>
                    </c:forEach>
                </ol>
                <a class="button button-dark" href="${pageContext.request.contextPath}/quiz?id=${lesson.lessonId}">Try again</a>
                <c:if test="${signedIn}"><a class="button" href="${pageContext.request.contextPath}/progress">My progress</a></c:if>
            </c:when>
            <c:otherwise>
                <p>Choose one answer for each question.</p>
                <c:if test="${not empty validationError}">
                    <p role="alert"><c:out value="${validationError}"/></p>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/quiz">
                    <input type="hidden" name="id" value="${lesson.lessonId}">
                    <input type="hidden" name="token" value="${token}">
                    <c:forEach var="question" items="${questions}" varStatus="number">
                        <c:set var="options" value="${question.options()}"/>
                        <fieldset class="quiz-question">
                            <legend>${number.count}. <c:out value="${question.text()}"/></legend>
                            <c:forEach var="letter" items="${letters}">
                                <label>
                                    <input type="radio" name="answer_${question.id()}" value="${letter}" required>
                                    <c:out value="${options[letter]}"/>
                                </label>
                            </c:forEach>
                        </fieldset>
                    </c:forEach>
                    <button class="button button-dark" type="submit">Check my answers</button>
                </form>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
