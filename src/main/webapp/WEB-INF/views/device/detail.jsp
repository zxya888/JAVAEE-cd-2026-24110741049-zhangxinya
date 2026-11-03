<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="设备详情" scope="request"/>
<c:set var="active" value="device" scope="request"/>
<c:set var="staff" value="${loginUser.role == 'ADMIN' or loginUser.role == 'TEACHER'}" scope="request"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>${fn:escapeXml(device.name)}</h2>
        <div class="sub">
            资产编号 ${fn:escapeXml(device.assetNo)}
            · ${fn:escapeXml(device.categoryName)}
            · ${fn:escapeXml(device.model)}
        </div>
    </div>
    <div class="btn-group">
        <a class="btn btn-ghost" href="${ctx}/device/list">返回列表</a>
        <c:if test="${staff}">
            <a class="btn btn-ghost" href="${ctx}/device/form?id=${device.id}">编辑设备</a>
        </c:if>
        <c:if test="${device.canBorrow}">
            <a class="btn btn-primary" href="${ctx}/borrow/apply?deviceId=${device.id}">申请借用</a>
        </c:if>
    </div>
</div>

<div class="split">
    <div class="card">
        <div class="card-head">
            <div class="card-title">设备信息</div>
            <span class="badge ${device.statusCss}">${device.statusText}</span>
        </div>
        <div class="card-body">
            <dl class="kv">
                <dt>设备名称</dt>
                <dd>${fn:escapeXml(device.name)}</dd>
                <dt>资产编号</dt>
                <dd>${fn:escapeXml(device.assetNo)}</dd>
                <dt>设备分类</dt>
                <dd>${fn:escapeXml(device.categoryName)}</dd>
                <dt>规格型号</dt>
                <dd>${fn:escapeXml(device.model)}</dd>
                <dt>存放位置</dt>
                <dd>${fn:escapeXml(device.location)}</dd>
                <dt>库存总量</dt>
                <dd>${device.totalQty} 台</dd>
                <dt>可借数量</dt>
                <dd><strong class="text-success">${device.availableQty}</strong> 台（已借出 ${device.borrowedQty} 台）</dd>
                <dt>单价</dt>
                <dd>${empty device.price ? '未登记' : device.price} 元</dd>
                <dt>购置日期</dt>
                <dd><fmt:formatDate value="${device.purchaseDate}" pattern="yyyy-MM-dd"/></dd>
                <dt>备注说明</dt>
                <dd>${empty device.description ? '—' : fn:escapeXml(device.description)}</dd>
                <dt>入库时间</dt>
                <dd><fmt:formatDate value="${device.createTime}" pattern="yyyy-MM-dd HH:mm"/></dd>
            </dl>

            <div class="mt-16">
                <div class="progress">
                    <i style="width:${device.totalQty > 0 ? device.availableQty * 100 / device.totalQty : 0}%"></i>
                </div>
                <div class="hint mt-8">
                    可借比例：${device.totalQty > 0 ? device.availableQty * 100 / device.totalQty : 0}%
                </div>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">状态与操作</div>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${staff}">
                    <form method="post" action="${ctx}/device/status" class="form">
                        <input type="hidden" name="id" value="${device.id}">
                        <label class="field">设备状态
                            <select name="status">
                                <option value="AVAILABLE" ${device.status == 'AVAILABLE' ? 'selected' : ''}>可借用</option>
                                <option value="MAINTENANCE" ${device.status == 'MAINTENANCE' ? 'selected' : ''}>维修中（暂停外借）</option>
                                <option value="SCRAPPED" ${device.status == 'SCRAPPED' ? 'selected' : ''}>已报废</option>
                            </select>
                        </label>
                        <div class="hint">
                            设备尚有未归还数量时，不能切换为维修或报废状态。
                        </div>
                        <div class="form-actions">
                            <button type="submit" class="btn btn-primary">保存状态</button>
                        </div>
                    </form>

                    <c:if test="${loginUser.role == 'ADMIN'}">
                        <hr style="border:none;border-top:1px solid var(--border);margin:18px 0;">
                        <form method="post" action="${ctx}/device/delete"
                              onsubmit="return confirm('确定删除该设备吗？删除后不可恢复。');">
                            <input type="hidden" name="id" value="${device.id}">
                            <div class="hint mb-16">
                                仅当该设备没有待审批、借出中或逾期单据时才能删除；日常停用建议使用「维修中」状态。
                            </div>
                            <button type="submit" class="btn btn-danger btn-sm">删除设备</button>
                        </form>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <div class="note-box">
                        设备状态由实验室管理员维护。如需借用，请点击页面右上角的「申请借用」，
                        审批通过后到 <strong>${fn:escapeXml(device.location)}</strong> 领取设备。
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
