<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Students</title>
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
            <h2>Students</h2>
            <a class="button" href="${pageContext.request.contextPath}/students/new">Add Student</a>
        </div>
        <table>
            <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Semester</th>
                <th>Course</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="student" items="${students}">
                <tr>
                    <td>${student.id}</td>
                    <td>${student.name}</td>
                    <td>${student.email}</td>
                    <td>${student.semester}</td>
                    <td>${student.course.code} - ${student.course.title}</td>
                    <td><a class="button secondary" href="${pageContext.request.contextPath}/students/edit/${student.id}">Update</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>

    <section class="panel">
        <div class="panel-header">
            <h2>Inner Join Result</h2>
        </div>
        <table>
            <thead>
            <tr>
                <th>Student</th>
                <th>Email</th>
                <th>Semester</th>
                <th>Course Code</th>
                <th>Course Title</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="row" items="${studentCourseDetails}">
                <tr>
                    <td>${row.studentName}</td>
                    <td>${row.studentEmail}</td>
                    <td>${row.semester}</td>
                    <td>${row.courseCode}</td>
                    <td>${row.courseTitle}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>
</main>
</body>
</html>
