<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="设备台账" scope="request"/>
<c:set var="active" value="device" scope="request"/>
<c:set var="staff" value="${loginUser.role == 'ADMIN' or loginUser.role == 'TEACHER'}" scope="request"/>
<c:url var="pagerUrl" value="/device/list">
    <c:param name="keyword" value="${keyword}"/>
    <c:param name="categoryId" value="${categoryId}"/>
    <c:param name="status" value="${status}"/>
</c:url>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>设备台账</h2>
        <div class="sub">共 ${pageBean.total} 条设备记录，可查看库存、存放位置与借用状态</div>
    </div>
    <c:if test="${staff}">
        <a class="btn btn-primary" href="${ctx}/device/form">＋ 新增设备</a>
    </c:if>
</div>

<div class="card mb-16">
    <div class="card-body">
        <form class="toolbar" method="get" action="${ctx}/device/list">
            <label class="field grow">关键字
                <input type="text" name="keyword" value="${fn:escapeXml(keyword)}"
                       placeholder="设备名称 / 资产编号 / 规格型号">
            </label>
            <label class="field">设备分类
                <select name="categoryId">
                    <option value="">全部分类</option>
                    <c:forEach items="${categories}" var="cat">
                        <option value="${cat.id}" ${categoryId == cat.id ? 'selected' : ''}>
                            ${fn:escapeXml(cat.name)}
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label class="field">设备状态
                <select name="status">
                    <option value="">全部状态</option>
                    <option value="AVAILABLE" ${status == 'AVAILABLE' ? 'selected' : ''}>可借用</option>
                    <option value="MAINTENANCE" ${status == 'MAINTENANCE' ? 'selected' : ''}>维修中</option>
                    <option value="SCRAPPED" ${status == 'SCRAPPED' ? 'selected' : ''}>已报废</option>
                </select>
            </label>
            <button type="submit" class="btn btn-primary">搜索</button>
            <a class="btn btn-ghost" href="${ctx}/device/list">重置</a>
        </form>
    </div>
</div>

<div class="card">
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>设备</th>
                <th>分类</th>
                <th>库存（可借 / 总量）</th>
                <th>状态</th>
                <th>存放位置</th>
                <th class="text-right">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${pageBean.list}" var="d">
                <tr>
                    <td>
                        <div class="title-cell">
                            <strong>${fn:escapeXml(d.name)}</strong>
                            <span>${fn:escapeXml(d.assetNo)} · ${fn:escapeXml(d.model)}</span>
                        </div>
                    </td>
                    <td>${fn:escapeXml(d.categoryName)}</td>
                    <td style="min-width:130px;">
                        <div class="num"><strong>${d.availableQty}</strong> / ${d.totalQty}</div>
                        <div class="progress mt-8">
                            <i style="width:${d.totalQty > 0 ? d.availableQty * 100 / d.totalQty : 0}%"></i>
                        </div>
                    </td>
                    <td><span class="badge ${d.statusCss}">${d.statusText}</span></td>
                    <td>${fn:escapeXml(d.location)}</td>
                    <td class="text-right">
                        <div class="btn-group">
                            <a class="btn btn-ghost btn-sm" href="${ctx}/device/detail?id=${d.id}">详情</a>
                            <c:if test="${d.canBorrow}">
                                <a class="btn btn-primary btn-sm" href="${ctx}/borrow/apply?deviceId=${d.id}">借用</a>
                            </c:if>
                            <c:if test="${staff}">
                                <a class="btn btn-ghost btn-sm" href="${ctx}/device/form?id=${d.id}">编辑</a>
                            </c:if>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty pageBean.list}">
                <tr>
                    <td colspan="6">
                        <div class="empty">
                            <strong>没有找到符合条件的设备</strong>
                            请调整搜索条件，或等待管理员录入设备台账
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
