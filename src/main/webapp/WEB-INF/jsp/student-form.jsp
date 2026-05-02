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
            <c:when test="${empty student.id}">
                <c:set var="formAction" value="${pageContext.request.contextPath}/students"/>
            </c:when>
            <c:otherwise>
                <c:set var="formAction" value="${pageContext.request.contextPath}/students/update/${student.id}"/>
            </c:otherwise>
        </c:choose>
        <form:form method="post" action="${formAction}" modelAttribute="student">
            <div class="form-grid">
                <div class="form-field">
                    <label for="name">Name</label>
                    <form:input path="name" id="name"/>
                    <form:errors path="name" cssClass="error"/>
                </div>
                <div class="form-field">
                    <label for="email">Email</label>
                    <form:input path="email" id="email"/>
                    <form:errors path="email" cssClass="error"/>
                </div>
                <div class="form-field">
                    <label for="semester">Semester</label>
                    <form:input path="semester" id="semester"/>
                    <form:errors path="semester" cssClass="error"/>
                </div>
                <div class="form-field">
                    <label for="course">Course</label>
                    <form:select path="course.id" id="course">
                        <form:options items="${courses}" itemValue="id" itemLabel="title"/>
                    </form:select>
                    <form:errors path="course" cssClass="error"/>
                </div>
            </div>
            <div class="form-actions">
                <button class="button" type="submit">Save</button>
                <a class="button secondary" href="${pageContext.request.contextPath}/students">Cancel</a>
            </div>
        </form:form>
    </section>
</main>
</body>
</html>
