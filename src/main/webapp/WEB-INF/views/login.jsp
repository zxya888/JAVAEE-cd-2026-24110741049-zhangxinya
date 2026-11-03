<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 校园实验室设备借用管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="auth-body">
<div class="auth-wrap">
    <section class="auth-intro">
        <div class="auth-logo">LAB</div>
        <h1>校园实验室<br>设备借用管理系统</h1>
        <p>面向实验室设备台账、在线借用、审批归还与逾期提醒的一体化管理系统。</p>
        <ul class="auth-points">
            <li>设备分类台账与实时可借库存</li>
            <li>在线申请、教师审批、归还登记</li>
            <li>定时扫描逾期并推送站内提醒</li>
            <li>借用统计看板与操作日志留痕</li>
        </ul>
    </section>

    <section class="auth-card">
        <h2>账号登录</h2>
        <p class="sub">学生使用学号账号，教师与管理员使用工号账号</p>

        <c:if test="${not empty sessionScope.flashMsg}">
            <div class="flash flash-${empty sessionScope.flashType ? 'info' : sessionScope.flashType}">
                <c:out value="${sessionScope.flashMsg}"/>
            </div>
            <c:remove var="flashMsg" scope="session"/>
            <c:remove var="flashType" scope="session"/>
        </c:if>
        <c:if test="${not empty error}">
            <div class="flash flash-danger"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" class="form">
            <label class="field">账号
                <input type="text" name="username" value="${fn:escapeXml(username)}"
                       placeholder="请输入账号" required autocomplete="username">
            </label>
            <label class="field">密码
                <input type="password" name="password" placeholder="请输入密码" required
                       autocomplete="current-password">
            </label>
            <button type="submit" class="btn btn-primary btn-block">登录系统</button>
        </form>

        <div class="auth-links">
            还没有账号？<a href="${pageContext.request.contextPath}/register">注册学生账号</a>
        </div>
        <div class="demo-box">
            演示账号：<br>
            管理员 admin / admin123　教师 teacher / teacher123　学生 student / student123
        </div>
    </section>
</div>
</body>
</html>
