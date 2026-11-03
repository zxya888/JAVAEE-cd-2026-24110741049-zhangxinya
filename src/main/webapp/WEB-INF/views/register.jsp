<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册 - 校园实验室设备借用管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="auth-body">
<div class="auth-wrap">
    <section class="auth-intro">
        <div class="auth-logo">LAB</div>
        <h1>注册学生账号</h1>
        <p>注册后即可浏览实验室设备并提交借用申请；教师与管理员账号由实验室统一开通。</p>
        <ul class="auth-points">
            <li>注册账号默认为学生角色</li>
            <li>请填写真实姓名与学号，便于实验室核验</li>
            <li>账号注册后可直接登录使用</li>
        </ul>
    </section>

    <section class="auth-card">
        <h2>创建账号</h2>
        <p class="sub">带 <span class="text-danger">*</span> 为必填项</p>

        <c:if test="${not empty error}">
            <div class="flash flash-danger"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register" class="form">
            <div class="form-row">
                <label class="field">账号 <span class="req">*</span>
                    <input type="text" name="username" value="${fn:escapeXml(username)}"
                           placeholder="3~20 个字符" required>
                </label>
                <label class="field">真实姓名 <span class="req">*</span>
                    <input type="text" name="realName" value="${fn:escapeXml(realName)}"
                           placeholder="用于借用登记" required>
                </label>
            </div>
            <div class="form-row">
                <label class="field">学号
                    <input type="text" name="studentNo" value="${fn:escapeXml(studentNo)}"
                           placeholder="如 2023010101">
                </label>
                <label class="field">联系电话
                    <input type="tel" name="phone" value="${fn:escapeXml(phone)}" placeholder="选填">
                </label>
            </div>
            <label class="field">邮箱
                <input type="email" name="email" value="${fn:escapeXml(email)}" placeholder="选填">
            </label>
            <div class="form-row">
                <label class="field">密码 <span class="req">*</span>
                    <input type="password" name="password" placeholder="6~20 个字符" required>
                </label>
                <label class="field">确认密码 <span class="req">*</span>
                    <input type="password" name="confirmPassword" placeholder="再次输入密码" required>
                </label>
            </div>
            <button type="submit" class="btn btn-primary btn-block">注册账号</button>
        </form>

        <div class="auth-links">
            已有账号？<a href="${pageContext.request.contextPath}/login">返回登录</a>
        </div>
    </section>
</div>
</body>
</html>
