<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle"
       value="${tab == 'pending' ? '待审批申请' : (tab == 'overdue' ? '逾期清单' : '全部借用记录')}"
       scope="request"/>
<c:set var="active"
       value="${tab == 'pending' ? 'pending' : (tab == 'overdue' ? 'overdue' : 'all')}" scope="request"/>
<c:url var="pagerUrl" value="/manage/borrow/list">
    <c:param name="tab" value="${tab}"/>
    <c:param name="keyword" value="${keyword}"/>
    <c:param name="status" value="${status}"/>
    <c:param name="dateFrom" value="${dateFrom}"/>
    <c:param name="dateTo" value="${dateTo}"/>
</c:url>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>${pageTitle}</h2>
        <div class="sub">
            共 ${pageBean.total} 条记录；审批通过后自动扣减库存，归还登记后自动回补库存并结算逾期罚金
        </div>
    </div>
</div>

<div class="card">
    <div class="tabs">
        <a class="${tab == 'pending' ? 'active' : ''}" href="${ctx}/manage/borrow/list?tab=pending">待审批申请</a>
        <a class="${tab == 'all' ? 'active' : ''}" href="${ctx}/manage/borrow/list?tab=all">全部借用记录</a>
        <a class="${tab == 'overdue' ? 'active' : ''}" href="${ctx}/manage/borrow/list?tab=overdue">逾期清单</a>
    </div>

    <div class="card-body">
        <form class="toolbar" method="get" action="${ctx}/manage/borrow/list">
            <input type="hidden" name="tab" value="${tab}">
            <label class="field grow">关键字
                <input type="text" name="keyword" value="${fn:escapeXml(keyword)}"
                       placeholder="借用单号 / 设备 / 借用人 / 学号">
            </label>
            <c:if test="${tab == 'all'}">
                <label class="field">借用状态
                    <select name="status">
                        <option value="">全部状态</option>
                        <option value="PENDING" ${status == 'PENDING' ? 'selected' : ''}>待审批</option>
                        <option value="APPROVED" ${status == 'APPROVED' ? 'selected' : ''}>借出中</option>
                        <option value="OVERDUE" ${status == 'OVERDUE' ? 'selected' : ''}>逾期未还</option>
                        <option value="RETURNED" ${status == 'RETURNED' ? 'selected' : ''}>已归还</option>
                        <option value="REJECTED" ${status == 'REJECTED' ? 'selected' : ''}>已驳回</option>
                        <option value="CANCELLED" ${status == 'CANCELLED' ? 'selected' : ''}>已取消</option>
                    </select>
                </label>
            </c:if>
            <label class="field">申请开始日期
                <input type="date" name="dateFrom" value="${fn:escapeXml(dateFrom)}">
            </label>
            <label class="field">申请结束日期
                <input type="date" name="dateTo" value="${fn:escapeXml(dateTo)}">
            </label>
            <button type="submit" class="btn btn-primary">查询</button>
            <a class="btn btn-ghost" href="${ctx}/manage/borrow/list?tab=${tab}">重置</a>
        </form>
    </div>

    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>借用单号</th>
                <th>借用人</th>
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
                    <td>
                        <div class="title-cell">
                            <strong>${b.borrowNo}</strong>
                            <span>申请 <fmt:formatDate value="${b.createTime}" pattern="MM-dd HH:mm"/></span>
                        </div>
                    </td>
                    <td>
                        <div class="title-cell">
                            <strong>${fn:escapeXml(b.realName)}</strong>
                            <span>${empty b.studentNo ? fn:escapeXml(b.username) : fn:escapeXml(b.studentNo)}</span>
                        </div>
                    </td>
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
                            <c:if test="${b.status == 'PENDING'}">
                                <a class="btn btn-primary btn-sm" href="${ctx}/borrow/detail?id=${b.id}">审批</a>
                            </c:if>
                            <c:if test="${b.canReturn}">
                                <a class="btn btn-warn btn-sm"
                                   href="${ctx}/manage/borrow/return?id=${b.id}">归还</a>
                            </c:if>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty pageBean.list}">
                <tr>
                    <td colspan="8">
                        <div class="empty">
                            <c:choose>
                                <c:when test="${tab == 'pending'}">当前没有待审批的借用申请</c:when>
                                <c:when test="${tab == 'overdue'}">当前没有逾期未还的设备</c:when>
                                <c:otherwise>没有找到符合条件的借用记录</c:otherwise>
                            </c:choose>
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
