<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Instructor dashboard — Lexora</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/lexora.css">
</head>
<body>
<%@ include file="shared/header.jspf" %>
<main class="story-home">
    <h1>Instructor dashboard</h1>
    <p><a class="button button-dark" href="${pageContext.request.contextPath}/instructor/progress">Learner progress and feedback</a></p>
    <c:if test="${not empty notice}"><p role="status"><c:out value="${notice}"/></p></c:if>
    <h2>Your submissions</h2>
    <c:choose>
        <c:when test="${empty entries}"><p>You have no submissions yet.</p></c:when>
        <c:otherwise>
            <table class="progress-table">
                <thead><tr><th scope="col">Story</th><th scope="col">Status</th><th scope="col">Actions</th></tr></thead>
                <tbody>
                    <c:forEach var="entry" items="${entries}">
                        <tr>
                            <th scope="row"><c:out value="${entry.title()}"/></th><td><c:out value="${entry.status()}"/></td>
                            <td><c:if test="${entry.status() != 'PENDING'}"><a href="${pageContext.request.contextPath}/instructor?id=${entry.id()}#submission-form">Edit</a></c:if></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <h2 id="submission-form">${empty editId ? 'Submit a story and quiz' : 'Revise your story and quiz'}</h2>
    <c:if test="${revision.status() == 'APPROVED'}"><p>Submitting this revision takes the story out of the library until it is approved again.</p></c:if>
    <c:set var="draft" value="${empty revision ? null : revision.submission()}"/>
    <c:set var="chosenLevel" value="${param.level == null ? draft.level() : param.level}"/>
    <c:set var="chosenAnswer" value="${param.answer == null ? draft.answer() : param.answer}"/>
    <c:if test="${not empty error}"><p role="alert"><c:out value="${error}"/></p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/instructor" class="account-form publishing-form">
        <input type="hidden" name="token" value="${formToken}">
        <input type="hidden" name="submissionToken" value="${submissionToken}">
        <c:if test="${not empty editId}">
            <input type="hidden" name="id" value="${editId}">
            <input type="hidden" name="version" value="<c:out value='${empty error ? revision.version() : param.version}'/>">
        </c:if>
        <label>Story title <input name="title" maxlength="180" value="<c:out value='${param.title == null ? draft.title() : param.title}'/>" required></label>
        <label>Language <input name="language" maxlength="60" value="<c:out value='${param.language == null ? draft.language() : param.language}'/>" required></label>
        <label>Difficulty
            <select name="level" required>
                <c:forEach var="level" items="${levels}">
                    <option value="${level}" ${chosenLevel == level ? 'selected' : ''}>${level}</option>
                </c:forEach>
            </select>
        </label>
        <label>Story text <textarea name="story" rows="7" maxlength="20000" required><c:out value="${param.story == null ? draft.story() : param.story}"/></textarea></label>
        <label>Cultural note (optional) <textarea name="culturalNote" rows="3" maxlength="2000"><c:out value="${param.culturalNote == null ? draft.culturalNote() : param.culturalNote}"/></textarea></label>
        <fieldset>
            <legend>Reading quiz</legend>
            <label>Question <textarea name="question" rows="2" maxlength="500" required><c:out value="${param.question == null ? draft.question() : param.question}"/></textarea></label>
            <c:forEach var="letter" items="${letters}" varStatus="option">
                <c:set var="optionField" value="option${letter}"/>
                <label>Option ${letter} <input name="${optionField}" maxlength="250" value="<c:out value='${param[optionField] == null ? draft.options()[option.index] : param[optionField]}'/>" required></label>
            </c:forEach>
            <label>Correct option
                <select name="answer" required>
                    <option value="">Choose the correct option</option>
                    <c:forEach var="letter" items="${letters}">
                        <option value="${letter}" ${chosenAnswer == letter ? 'selected' : ''}>${letter}</option>
                    </c:forEach>
                </select>
            </label>
            <label>Answer explanation <textarea name="explanation" rows="3" maxlength="1000" required><c:out value="${param.explanation == null ? draft.explanation() : param.explanation}"/></textarea></label>
        </fieldset>
        <button class="button button-dark" type="submit">${empty editId ? 'Submit for review' : 'Resubmit for review'}</button>
        <c:if test="${not empty editId}"><a href="${pageContext.request.contextPath}/instructor">Cancel edit</a></c:if>
    </form>
    <%@ include file="shared/sign-out.jspf" %>
</main>
</body>
</html>
