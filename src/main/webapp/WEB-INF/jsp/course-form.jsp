<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>${formTitle}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
</head>
<body>
<div class="topbar">
    <h1>Student Course Manager</h1>
    <div class="nav">
        <a href="${pageContext.request.contextPath}/students">Students</a>
        <a href="${pageContext.request.contextPath}/courses">Courses</a>
    </div>
</div>
<main class="container">
    <section class="panel">
        <div class="panel-header">
            <h2>${formTitle}</h2>
        </div>
        <c:choose>
            <c:when test="${empty course.id}">
                <c:set var="formAction" value="${pageContext.request.contextPath}/courses"/>
            </c:when>
            <c:otherwise>
                <c:set var="formAction" value="${pageContext.request.contextPath}/courses/update/${course.id}"/>
            </c:otherwise>
        </c:choose>
        <form:form method="post" action="${formAction}" modelAttribute="course">
            <div class="form-grid">
                <div class="form-field">
                    <label for="code">Code</label>
                    <form:input path="code" id="code"/>
                    <form:errors path="code" cssClass="error"/>
                </div>
                <div class="form-field">
                    <label for="title">Title</label>
                    <form:input path="title" id="title"/>
                    <form:errors path="title" cssClass="error"/>
                </div>
                <div class="form-field">
                    <label for="instructor">Instructor</label>
                    <form:input path="instructor" id="instructor"/>
                    <form:errors path="instructor" cssClass="error"/>
                </div>
                <div class="form-field">
                    <label for="credits">Credits</label>
                    <form:input path="credits" id="credits" type="number"/>
                    <form:errors path="credits" cssClass="error"/>
                </div>
            </div>
            <div class="form-actions">
                <button class="button" type="submit">Save</button>
                <a class="button secondary" href="${pageContext.request.contextPath}/courses">Cancel</a>
            </div>
        </form:form>
    </section>
</main>
</body>
</html>
