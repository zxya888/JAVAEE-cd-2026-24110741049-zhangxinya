<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="消息通知" scope="request"/>
<c:set var="active" value="notice" scope="request"/>
<c:url var="pagerUrl" value="/notice/list"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>消息通知</h2>
        <div class="sub">
            共 ${pageBean.total} 条消息；逾期提醒与到期预警由后台定时任务自动推送
        </div>
    </div>
    <c:if test="${pageBean.total > 0}">
        <form method="post" action="${ctx}/notice/readAll">
            <button type="submit" class="btn btn-ghost">全部标记已读</button>
        </form>
    </c:if>
</div>

<div class="card">
    <c:forEach items="${pageBean.list}" var="n">
        <div class="notice-item ${n.readStatus ? '' : 'unread'}">
            <span class="notice-dot"></span>
            <div class="notice-main">
                <div class="notice-title">
                    <span class="badge ${n.typeCss}">${n.typeText}</span>
                    <c:out value="${n.title}"/>
                    <c:if test="${not n.readStatus}">
                        <span class="badge badge-danger">未读</span>
                    </c:if>
                </div>
                <div class="notice-content"><c:out value="${n.content}"/></div>
                <c:if test="${not empty n.relatedId}">
                    <div class="mt-8">
                        <a class="small" href="${ctx}/borrow/detail?id=${n.relatedId}">查看关联借用单</a>
                    </div>
                </c:if>
            </div>
            <div style="display:flex;flex-direction:column;align-items:flex-end;gap:8px;">
                <span class="notice-time">
                    <fmt:formatDate value="${n.createTime}" pattern="yyyy-MM-dd HH:mm"/>
                </span>
                <c:if test="${not n.readStatus}">
                    <form method="post" action="${ctx}/notice/read">
                        <input type="hidden" name="id" value="${n.id}">
                        <button type="submit" class="btn btn-ghost btn-sm">标记已读</button>
                    </form>
                </c:if>
            </div>
        </div>
    </c:forEach>
    <c:if test="${empty pageBean.list}">
        <div class="empty">
            <strong>暂无消息</strong>
            借用审批结果、到期预警与逾期提醒会显示在这里
        </div>
    </c:if>
    <%@ include file="/WEB-INF/views/_pager.jsp" %>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
