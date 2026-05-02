<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Courses</title>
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
    <c:if test="${not empty successMessage}">
        <div class="message">${successMessage}</div>
    </c:if>

    <section class="panel">
        <div class="panel-header">
            <h2>Courses</h2>
            <a class="button" href="${pageContext.request.contextPath}/courses/new">Add Course</a>
        </div>
        <table>
            <thead>
            <tr>
                <th>ID</th>
                <th>Code</th>
                <th>Title</th>
                <th>Instructor</th>
                <th>Credits</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="course" items="${courses}">
                <tr>
                    <td>${course.id}</td>
                    <td>${course.code}</td>
                    <td>${course.title}</td>
                    <td>${course.instructor}</td>
                    <td>${course.credits}</td>
                    <td><a class="button secondary" href="${pageContext.request.contextPath}/courses/edit/${course.id}">Update</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>
</main>
</body>
</html>
