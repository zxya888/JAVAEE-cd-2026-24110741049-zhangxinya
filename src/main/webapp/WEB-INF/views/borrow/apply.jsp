<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="申请借用" scope="request"/>
<c:set var="active" value="apply" scope="request"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>申请借用</h2>
        <div class="sub">提交申请后由教师或管理员审批，通过后到设备存放位置领取</div>
    </div>
    <a class="btn btn-ghost" href="${ctx}/borrow/my">查看我的借用</a>
</div>

<c:if test="${not empty error}">
    <div class="flash flash-danger"><c:out value="${error}"/></div>
</c:if>

<div class="split">
    <div class="card">
        <div class="card-head">
            <div class="card-title">填写借用信息</div>
            <span class="badge badge-muted">当前 ${fn:length(devices)} 种设备可借</span>
        </div>
        <div class="card-body">
            <form method="post" action="${ctx}/borrow/apply" class="form">
                <label class="field">选择设备 <span class="req">*</span>
                    <select name="deviceId" required>
                        <option value="">请选择可借设备</option>
                        <c:forEach items="${devices}" var="d">
                            <option value="${d.id}" ${selectedDeviceId == d.id ? 'selected' : ''}>
                                ${fn:escapeXml(d.name)}（${fn:escapeXml(d.assetNo)}）· 可借 ${d.availableQty} 台 · ${fn:escapeXml(d.location)}
                            </option>
                        </c:forEach>
                    </select>
                </label>

                <c:if test="${empty devices}">
                    <div class="flash flash-warning">
                        当前没有可借设备，请稍后再试或联系实验室管理员补充库存。
                    </div>
                </c:if>

                <div class="form-row">
                    <label class="field">借用数量 <span class="req">*</span>
                        <input type="number" name="quantity" min="1" max="3"
                               value="${empty quantity ? 1 : quantity}" required>
                    </label>
                    <label class="field">预计归还时间 <span class="req">*</span>
                        <input type="datetime-local" name="dueDate" value="${fn:escapeXml(dueDateValue)}" required>
                    </label>
                </div>

                <label class="field">借用用途 <span class="req">*</span>
                    <textarea name="purpose" required
                              placeholder="请说明课程名称、实验项目或科研用途，便于实验室审核"><c:out value="${purposeValue}"/></textarea>
                </label>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">提交借用申请</button>
                    <a class="btn btn-ghost" href="${ctx}/device/list">返回设备台账</a>
                </div>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">借用规则</div>
        </div>
        <div class="card-body">
            <ul class="auth-points" style="color:var(--muted)">
                <li>单次最多借用 3 台，借用期限最长 30 天</li>
                <li>同时未结清的借用单不超过 3 条</li>
                <li>存在逾期未还记录时，暂停提交新的申请</li>
                <li>逾期按每天每台 1 元计收罚金，从归还登记时结算</li>
                <li>领取设备时请携带学生证/工牌，归还时保持设备完好</li>
            </ul>
            <div class="note-box mt-16">
                <strong>审批流程：</strong>提交申请 → 教师/管理员审批 → 到存放位置领取 →
                使用完毕后在「我的借用」查看状态 → 实验室登记归还。
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
