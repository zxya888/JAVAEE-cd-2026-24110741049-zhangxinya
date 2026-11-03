<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="用户管理" scope="request"/>
<c:set var="active" value="user" scope="request"/>
<c:url var="pagerUrl" value="/admin/user/list">
    <c:param name="keyword" value="${keyword}"/>
    <c:param name="role" value="${role}"/>
</c:url>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>用户管理</h2>
        <div class="sub">共 ${pageBean.total} 个账号；可新增教师/管理员账号、启停账号与重置密码</div>
    </div>
</div>

<div class="card mb-16">
    <div class="card-body">
        <form class="toolbar" method="get" action="${ctx}/admin/user/list">
            <label class="field grow">关键字
                <input type="text" name="keyword" value="${fn:escapeXml(keyword)}"
                       placeholder="账号 / 姓名 / 学号工号">
            </label>
            <label class="field">角色
                <select name="role">
                    <option value="">全部角色</option>
                    <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>学生</option>
                    <option value="TEACHER" ${role == 'TEACHER' ? 'selected' : ''}>教师</option>
                    <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>管理员</option>
                </select>
            </label>
            <button type="submit" class="btn btn-primary">搜索</button>
            <a class="btn btn-ghost" href="${ctx}/admin/user/list">重置</a>
        </form>
    </div>
</div>

<div class="split">
    <div class="card">
        <div class="card-head">
            <div class="card-title">账号列表</div>
            <span class="hint">密码采用 MD5 摘要存储</span>
        </div>
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th>账号 / 姓名</th>
                    <th>角色</th>
                    <th>学号工号</th>
                    <th>状态</th>
                    <th>最近登录</th>
                    <th class="text-right">操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${pageBean.list}" var="u">
                    <tr>
                        <td>
                            <div class="title-cell">
                                <strong>${fn:escapeXml(u.realName)}</strong>
                                <span>${fn:escapeXml(u.username)}</span>
                            </div>
                        </td>
                        <td>
                            <span class="badge ${u.role == 'ADMIN' ? 'badge-danger' : (u.role == 'TEACHER' ? 'badge-info' : 'badge-muted')}">
                                ${u.roleText}
                            </span>
                        </td>
                        <td>${empty u.studentNo ? '—' : fn:escapeXml(u.studentNo)}</td>
                        <td>
                            <span class="badge ${u.status == 1 ? 'badge-success' : 'badge-muted'}">${u.statusText}</span>
                        </td>
                        <td class="nowrap">
                            <c:choose>
                                <c:when test="${empty u.lastLoginTime}">—</c:when>
                                <c:otherwise>
                                    <fmt:formatDate value="${u.lastLoginTime}" pattern="MM-dd HH:mm"/>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-right">
                            <div class="btn-group">
                                <a class="btn btn-ghost btn-sm"
                                   href="${ctx}/admin/user/list?editId=${u.id}">编辑</a>
                                <c:if test="${u.id != loginUser.id}">
                                    <form method="post" action="${ctx}/admin/user/status" class="inline-form">
                                        <input type="hidden" name="id" value="${u.id}">
                                        <input type="hidden" name="status" value="${u.status == 1 ? 0 : 1}">
                                        <button type="submit" class="btn btn-ghost btn-sm">
                                            ${u.status == 1 ? '禁用' : '启用'}
                                        </button>
                                    </form>
                                </c:if>
                            </div>
                            <form method="post" action="${ctx}/admin/user/reset" class="inline-form"
                                  style="margin-top:6px;" onsubmit="return confirm('确定重置该账号密码吗？');">
                                <input type="hidden" name="id" value="${u.id}">
                                <input type="text" name="password" placeholder="新密码(6位以上)" required minlength="6">
                                <button type="submit" class="btn btn-ghost btn-sm">重置密码</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty pageBean.list}">
                    <tr>
                        <td colspan="6">
                            <div class="empty">没有找到符合条件的账号</div>
                        </td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <%@ include file="/WEB-INF/views/_pager.jsp" %>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">${not empty editUser ? '编辑用户' : '新增用户'}</div>
            <c:if test="${not empty editUser}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/user/list">切换到新增</a>
            </c:if>
        </div>
        <div class="card-body">
            <form method="post" action="${ctx}/admin/user/save" class="form">
                <c:if test="${not empty editUser}">
                    <input type="hidden" name="id" value="${editUser.id}">
                </c:if>
                <label class="field">登录账号 <span class="req">*</span>
                    <input type="text" name="username" value="${fn:escapeXml(editUser.username)}"
                           placeholder="3~20 个字符" ${not empty editUser ? 'readonly' : 'required'}>
                </label>
                <label class="field">真实姓名 <span class="req">*</span>
                    <input type="text" name="realName" value="${fn:escapeXml(editUser.realName)}" required>
                </label>
                <label class="field">角色 <span class="req">*</span>
                    <select name="role" required>
                        <option value="STUDENT" ${editUser.role == 'STUDENT' ? 'selected' : ''}>学生</option>
                        <option value="TEACHER" ${editUser.role == 'TEACHER' ? 'selected' : ''}>教师</option>
                        <option value="ADMIN" ${editUser.role == 'ADMIN' ? 'selected' : ''}>管理员</option>
                    </select>
                </label>
                <label class="field">学号 / 工号
                    <input type="text" name="studentNo" value="${fn:escapeXml(editUser.studentNo)}">
                </label>
                <label class="field">手机号
                    <input type="tel" name="phone" value="${fn:escapeXml(editUser.phone)}">
                </label>
                <label class="field">邮箱
                    <input type="email" name="email" value="${fn:escapeXml(editUser.email)}">
                </label>
                <c:if test="${empty editUser}">
                    <label class="field">初始密码 <span class="req">*</span>
                        <input type="password" name="password" placeholder="至少 6 位" required>
                    </label>
                </c:if>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${not empty editUser ? '保存修改' : '新增用户'}
                    </button>
                    <c:if test="${not empty editUser}">
                        <a class="btn btn-ghost" href="${ctx}/admin/user/list">取消</a>
                    </c:if>
                </div>
            </form>
            <div class="note-box mt-16">
                <strong>权限说明：</strong>管理员可维护分类与用户；教师可维护设备台账并审批借用；
                学生可浏览设备、提交申请与查看自己的借用记录。
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
