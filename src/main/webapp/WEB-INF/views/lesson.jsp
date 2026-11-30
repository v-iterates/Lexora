<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title><c:out value="${lesson.title}"/> — Lexora</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css"></head><body>
<%@ include file="shared/header.jspf" %><main class="reading-page story-reading"><a class="back-link" href="${pageContext.request.contextPath}/#stories">← All stories</a>
<header class="reading-heading"><p class="eyebrow"><c:out value="${lesson.theme}"/> · <c:out value="${lesson.language}"/></p><h1><c:out value="${lesson.title}"/></h1><p class="reading-subtitle"><c:out value="${lesson.subtitle}"/></p><div class="lesson-meta centered"><span><c:out value="${lesson.proficiencyLevel}"/></span><span>·</span><span>${lesson.readingMinutes} MIN READ</span></div></header>
<article class="story-paper">
<div class="story-text">
<c:forEach var="paragraph" items="${paragraphs}" varStatus="row">
    <section class="story-paragraph" id="paragraph-${row.count}">
        <p><c:forEach var="part" items="${paragraph.parts()}"><c:choose><c:when test="${part.vocabularyId() != null}"><a class="story-term" href="#word-${part.vocabularyId()}"><c:out value="${part.text()}"/></a></c:when><c:otherwise><c:out value="${part.text()}"/></c:otherwise></c:choose></c:forEach></p>
        <div class="term-definition" role="status"></div>
        <c:if test="${not empty paragraph.englishText()}">
            <details class="paragraph-meaning">
                <summary>Show paragraph ${row.count} in English</summary>
                <p><c:out value="${paragraph.englishText()}"/></p>
            </details>
        </c:if>
    </section>
</c:forEach>
</div>
</article>
<aside class="story-extras" aria-label="After reading">
<c:if test="${not empty lesson.culturalNote}"><div class="culture-note"><span>CULTURAL NOTE</span><p><c:out value="${lesson.culturalNote}"/></p></div></c:if>
<c:if test="${not empty vocabulary}"><details class="story-glossary"><summary>Glossary</summary>
<c:forEach var="word" items="${vocabulary}"><article class="word-card" id="word-${word.id()}"><span class="word-pronunciation"><c:out value="${word.pronunciation()}"/></span><h3><c:out value="${word.word()}"/></h3><p class="word-translation"><c:out value="${word.translation()}"/></p><small><c:out value="${word.example()}"/></small></article></c:forEach>
</details></c:if>
<c:if test="${hasQuiz}"><div class="quiz-invite"><a class="button button-dark" href="${pageContext.request.contextPath}/quiz?id=${lesson.lessonId}">Take the reading quiz →</a></div></c:if>
<c:if test="${not empty vocabulary and vocabulary.size() > 1}"><p><a class="button button-dark" href="${pageContext.request.contextPath}/practice?id=${lesson.lessonId}">Practice vocabulary</a></p></c:if>
</aside></main>
<footer class="site-footer"><a class="brand" href="${pageContext.request.contextPath}/"><span class="brand-mark">✳</span><span>lexora</span></a><span>Keep a word. Keep a world.</span><span>LEXORA / READING ROOM</span></footer>
<script src="${pageContext.request.contextPath}/assets/js/reading.js"></script></body></html>
