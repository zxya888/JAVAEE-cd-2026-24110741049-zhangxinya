<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="我的借用" scope="request"/>
<c:set var="active" value="my" scope="request"/>
<c:url var="pagerUrl" value="/borrow/my">
    <c:param name="status" value="${status}"/>
</c:url>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>我的借用</h2>
        <div class="sub">共 ${pageBean.total} 条记录；逾期未还会影响后续借用，请按时归还</div>
    </div>
    <a class="btn btn-primary" href="${ctx}/borrow/apply">＋ 申请借用</a>
</div>

<div class="card">
    <div class="tabs">
        <a class="${empty status ? 'active' : ''}" href="${ctx}/borrow/my">全部</a>
        <a class="${status == 'PENDING' ? 'active' : ''}" href="${ctx}/borrow/my?status=PENDING">待审批</a>
        <a class="${status == 'APPROVED' ? 'active' : ''}" href="${ctx}/borrow/my?status=APPROVED">借出中</a>
        <a class="${status == 'OVERDUE' ? 'active' : ''}" href="${ctx}/borrow/my?status=OVERDUE">逾期未还</a>
        <a class="${status == 'RETURNED' ? 'active' : ''}" href="${ctx}/borrow/my?status=RETURNED">已归还</a>
        <a class="${status == 'REJECTED' ? 'active' : ''}" href="${ctx}/borrow/my?status=REJECTED">已驳回</a>
    </div>

    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>借用单号</th>
                <th>设备</th>
                <th>数量</th>
                <th>应还时间</th>
                <th>状态</th>
                <th>逾期 / 罚金</th>
                <th class="text-right">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${pageBean.list}" var="b">
                <tr>
                    <td class="num">${b.borrowNo}</td>
                    <td>
                        <div class="title-cell">
                            <strong>${fn:escapeXml(b.deviceName)}</strong>
                            <span>${fn:escapeXml(b.assetNo)} · ${fn:escapeXml(b.location)}</span>
                        </div>
                    </td>
                    <td class="num">${b.quantity}</td>
                    <td class="nowrap ${b.status == 'OVERDUE' ? 'text-danger' : ''}">
                        <fmt:formatDate value="${b.dueDate}" pattern="yyyy-MM-dd HH:mm"/>
                    </td>
                    <td><span class="badge ${b.statusCss}">${b.statusText}</span></td>
                    <td>
                        <c:choose>
                            <c:when test="${b.overdueDays > 0}">
                                <span class="text-danger">${b.overdueDays} 天</span>
                                <span class="muted small">/ ￥<fmt:formatNumber value="${b.fine}" pattern="0.00"/></span>
                            </c:when>
                            <c:otherwise><span class="muted">—</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="text-right">
                        <div class="btn-group">
                            <a class="btn btn-ghost btn-sm" href="${ctx}/borrow/detail?id=${b.id}">详情</a>
                            <c:if test="${b.canCancel}">
                                <form method="post" action="${ctx}/borrow/cancel"
                                      onsubmit="return confirm('确定取消该借用申请吗？');">
                                    <input type="hidden" name="id" value="${b.id}">
                                    <button type="submit" class="btn btn-ghost btn-sm">取消申请</button>
                                </form>
                            </c:if>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty pageBean.list}">
                <tr>
                    <td colspan="7">
                        <div class="empty">
                            <strong>暂无借用记录</strong>
                            前往<a href="${ctx}/device/list">设备台账</a>选择设备提交借用申请
                        </div>
                    </td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <%@ include file="/WEB-INF/views/_pager.jsp" %>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
