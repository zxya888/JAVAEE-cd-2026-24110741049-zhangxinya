<%@ page pageEncoding="UTF-8" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty pageTitle ? '校园实验室设备借用系统' : pageTitle} - 校园实验室设备借用系统</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body>
<div class="layout">
    <aside class="sidebar">
        <div class="brand">
            <div class="brand-icon">LAB</div>
            <div>
                <strong>实验室设备借用</strong>
                <small>Equipment Borrowing</small>
            </div>
        </div>

        <nav class="menu">
            <a class="menu-item ${active == 'dashboard' ? 'active' : ''}" href="${ctx}/dashboard">
                <span class="menu-ico">▤</span>数据看板
            </a>
            <a class="menu-item ${active == 'device' ? 'active' : ''}" href="${ctx}/device/list">
                <span class="menu-ico">▦</span>设备台账
            </a>
            <a class="menu-item ${active == 'apply' ? 'active' : ''}" href="${ctx}/borrow/apply">
                <span class="menu-ico">＋</span>申请借用
            </a>
            <a class="menu-item ${active == 'my' ? 'active' : ''}" href="${ctx}/borrow/my">
                <span class="menu-ico">◫</span>我的借用
            </a>
            <a class="menu-item ${active == 'notice' ? 'active' : ''}" href="${ctx}/notice/list">
                <span class="menu-ico">✉</span>消息通知
                <c:if test="${not empty unreadCount and unreadCount > 0}">
                    <span class="dot">${unreadCount}</span>
                </c:if>
            </a>

            <c:if test="${loginUser.role == 'ADMIN' or loginUser.role == 'TEACHER'}">
                <div class="menu-group">借用管理</div>
                <a class="menu-item ${active == 'pending' ? 'active' : ''}"
                   href="${ctx}/manage/borrow/list?tab=pending">
                    <span class="menu-ico">◷</span>待审批申请
                </a>
                <a class="menu-item ${active == 'all' ? 'active' : ''}"
                   href="${ctx}/manage/borrow/list?tab=all">
                    <span class="menu-ico">☰</span>全部借用记录
                </a>
                <a class="menu-item ${active == 'overdue' ? 'active' : ''}"
                   href="${ctx}/manage/borrow/list?tab=overdue">
                    <span class="menu-ico">!</span>逾期清单
                </a>
            </c:if>

            <c:if test="${loginUser.role == 'ADMIN'}">
                <div class="menu-group">系统管理</div>
                <a class="menu-item ${active == 'category' ? 'active' : ''}"
                   href="${ctx}/admin/category/list">
                    <span class="menu-ico">▥</span>设备分类
                </a>
                <a class="menu-item ${active == 'user' ? 'active' : ''}" href="${ctx}/admin/user/list">
                    <span class="menu-ico">◎</span>用户管理
                </a>
            </c:if>
        </nav>

        <div class="sidebar-foot">Java EE · Servlet / JSP / JDBC</div>
    </aside>

    <div class="main">
        <header class="topbar">
            <div class="topbar-title">${empty pageTitle ? '实验室设备借用' : pageTitle}</div>
            <div class="topbar-right">
                <a class="icon-link" href="${ctx}/notice/list">
                    消息
                    <c:if test="${not empty unreadCount and unreadCount > 0}">
                        <span class="badge badge-danger">${unreadCount}</span>
                    </c:if>
                </a>
                <span class="user-chip">
                    <span class="avatar">${fn:substring(loginUser.realName, 0, 1)}</span>
                    <span>${fn:escapeXml(loginUser.realName)}</span>
                    <span class="badge badge-muted">${loginUser.roleText}</span>
                </span>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
            </div>
        </header>

        <main class="content">
            <c:if test="${not empty sessionScope.flashMsg}">
                <div class="flash flash-${empty sessionScope.flashType ? 'info' : sessionScope.flashType}">
                    <c:out value="${sessionScope.flashMsg}"/>
                </div>
                <c:remove var="flashMsg" scope="session"/>
                <c:remove var="flashType" scope="session"/>
            </c:if>
