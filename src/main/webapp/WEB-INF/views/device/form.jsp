<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="isEdit" value="${not empty device}"/>
<c:set var="pageTitle" value="${isEdit ? '编辑设备' : '新增设备'}" scope="request"/>
<c:set var="active" value="device" scope="request"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>${isEdit ? '编辑设备' : '新增设备'}</h2>
        <div class="sub">资产编号需唯一；库存总量变更时会自动重算可借数量</div>
    </div>
    <a class="btn btn-ghost" href="${ctx}/device/list">返回设备列表</a>
</div>

<div class="card" style="max-width: 940px;">
    <div class="card-body">
        <form method="post" action="${ctx}/device/save" class="form">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${device.id}">
            </c:if>

            <div class="form-row">
                <label class="field">资产编号 <span class="req">*</span>
                    <input type="text" name="assetNo" value="${fn:escapeXml(device.assetNo)}"
                           placeholder="如 DZ-001" required>
                </label>
                <label class="field">设备名称 <span class="req">*</span>
                    <input type="text" name="name" value="${fn:escapeXml(device.name)}"
                           placeholder="如 数字示波器" required>
                </label>
            </div>

            <div class="form-row">
                <label class="field">设备分类 <span class="req">*</span>
                    <select name="categoryId" required>
                        <option value="">请选择分类</option>
                        <c:forEach items="${categories}" var="cat">
                            <option value="${cat.id}" ${device.categoryId == cat.id ? 'selected' : ''}>
                                ${fn:escapeXml(cat.name)}
                            </option>
                        </c:forEach>
                    </select>
                </label>
                <label class="field">规格型号
                    <input type="text" name="model" value="${fn:escapeXml(device.model)}"
                           placeholder="如 DS1054Z">
                </label>
            </div>

            <div class="form-row">
                <label class="field">存放位置
                    <input type="text" name="location" value="${fn:escapeXml(device.location)}"
                           placeholder="如 实验楼A301">
                </label>
                <label class="field">库存总量 <span class="req">*</span>
                    <input type="number" name="totalQty" min="1"
                           value="${empty device ? 1 : device.totalQty}" required>
                </label>
            </div>

            <c:if test="${isEdit}">
                <div class="note-box">
                    当前可借 <strong>${device.availableQty}</strong> 台，已借出 <strong>${device.borrowedQty}</strong> 台。
                    调整库存总量后，可借数量 = 新总量 - 已借出数量，不能小于已借出数量。
                </div>
            </c:if>

            <div class="form-row">
                <label class="field">单价（元）
                    <input type="text" name="price" value="${device.price}" placeholder="选填，如 3200.00">
                </label>
                <label class="field">购置日期
                    <input type="date" name="purchaseDate"
                           value="<fmt:formatDate value='${device.purchaseDate}' pattern='yyyy-MM-dd'/>">
                </label>
            </div>

            <label class="field">备注说明
                <textarea name="description" placeholder="可填写配件、使用注意事项等"><c:out value="${device.description}"/></textarea>
            </label>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">${isEdit ? '保存修改' : '新增设备'}</button>
                <a class="btn btn-ghost" href="${ctx}/device/list">取消</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
