<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home" id="stories">
    <c:choose>
        <c:when test="${not empty openingStory}">
            <article class="opening-story" aria-labelledby="opening-title">
                <p class="story-meta"><c:out value="${openingStory.language}"/> · <c:out value="${openingStory.proficiencyLevel}"/></p>
                <h1 id="opening-title"><c:out value="${openingStory.title}"/></h1>
                <div class="opening-passage">
                    <c:forEach var="paragraph" items="${openingParagraphs}">
                        <p><c:out value="${paragraph}"/></p>
                    </c:forEach>
                </div>
                <c:set var="storyUrl" value="${pageContext.request.contextPath}/lesson?id=${openingStory.lessonId}"/>
                <c:choose>
                    <c:when test="${not empty continueAt}">
                        <a class="button button-dark" href="${storyUrl}#paragraph-${continueAt}">Continue reading →</a>
                    </c:when>
                    <c:otherwise>
                        <a class="button button-dark" href="${storyUrl}">Open the story →</a>
                    </c:otherwise>
                </c:choose>
            </article>
            <c:if test="${not empty otherStories}">
                <section class="other-stories" aria-labelledby="other-title">
                    <h2 id="other-title">More stories</h2>
                    <ul>
                        <c:forEach var="story" items="${otherStories}">
                            <li>
                                <a href="${pageContext.request.contextPath}/lesson?id=${story.lessonId}">
                                    <span class="story-list-title"><c:out value="${story.title}"/></span>
                                    <span class="story-meta"><c:out value="${story.language}"/> · <c:out value="${story.proficiencyLevel}"/></span>
                                </a>
                            </li>
                        </c:forEach>
                    </ul>
                </section>
            </c:if>
        </c:when>
        <c:otherwise>
            <h1>Stories</h1>
            <p>No stories are available yet.</p>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
