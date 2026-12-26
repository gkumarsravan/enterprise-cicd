<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Enterprise Employee Management System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark mb-4">
    <div class="container">
        <span class="navbar-brand mb-0 h1">Enterprise EMS</span>
        <span class="badge bg-info text-dark">Runtime: ${serverInfo}</span>
    </div>
</nav>

<div class="container">
    <div class="card mb-4 shadow-sm">
        <div class="card-header fw-bold">
            ${not empty editEmployee ? 'Update Employee' : 'Add New Employee'}
        </div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/employees" class="row g-3">
                <input type="hidden" name="action" value="${not empty editEmployee ? 'update' : 'create'}">
                <c:if test="${not empty editEmployee}">
                    <input type="hidden" name="id" value="${editEmployee.id}">
                </c:if>
                <div class="col-md-3">
                    <input type="text" name="fullName" class="form-control" placeholder="Full Name"
                           value="${editEmployee.fullName}" required>
                </div>
                <div class="col-md-3">
                    <input type="email" name="email" class="form-control" placeholder="Email"
                           value="${editEmployee.email}" required>
                </div>
                <div class="col-md-2">
                    <input type="text" name="department" class="form-control" placeholder="Department"
                           value="${editEmployee.department}" required>
                </div>
                <div class="col-md-2">
                    <input type="text" name="role" class="form-control" placeholder="Role"
                           value="${editEmployee.role}" required>
                </div>
                <div class="col-md-2 d-grid">
                    <button type="submit" class="btn btn-primary">
                        ${not empty editEmployee ? 'Save Changes' : 'Add Employee'}
                    </button>
                </div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header d-flex justify-content-between align-items-center">
            <span class="fw-bold">Employee Directory</span>
            <a href="${pageContext.request.contextPath}/health" target="_blank" class="btn btn-sm btn-outline-success">
                Check /health JSON
            </a>
        </div>
        <div class="table-responsive">
            <table class="table table-striped table-hover mb-0">
                <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Department</th>
                    <th>Role</th>
                    <th class="text-end">Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="emp" items="${employees}">
                    <tr>
                        <td>${emp.id}</td>
                        <td><c:out value="${emp.fullName}"/></td>
                        <td><c:out value="${emp.email}"/></td>
                        <td><c:out value="${emp.department}"/></td>
                        <td><c:out value="${emp.role}"/></td>
                        <td class="text-end">
                            <a href="${pageContext.request.contextPath}/employees?editId=${emp.id}"
                               class="btn btn-sm btn-warning">Edit</a>
                            <form method="post" action="${pageContext.request.contextPath}/employees" class="d-inline">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${emp.id}">
                                <button type="submit" class="btn btn-sm btn-danger"
                                        onclick="return confirm('Delete employee?')">Delete</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>
