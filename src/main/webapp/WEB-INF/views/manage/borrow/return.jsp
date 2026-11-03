<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="归还登记" scope="request"/>
<c:set var="active" value="overdue" scope="request"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>归还登记</h2>
        <div class="sub">核对设备状态后登记归还；逾期罚金按实际逾期天数结算</div>
    </div>
    <a class="btn btn-ghost" href="${ctx}/manage/borrow/list?tab=overdue">返回逾期清单</a>
</div>

<div class="split">
    <div class="card">
        <div class="card-head">
            <div class="card-title">借用单信息</div>
            <span class="badge ${borrow.statusCss}">${borrow.statusText}</span>
        </div>
        <div class="card-body">
            <dl class="kv">
                <dt>借用单号</dt>
                <dd>${borrow.borrowNo}</dd>
                <dt>借用人</dt>
                <dd>
                    ${fn:escapeXml(borrow.realName)}
                    <span class="muted small">（${fn:escapeXml(borrow.username)}
                        <c:if test="${not empty borrow.studentNo}"> / ${fn:escapeXml(borrow.studentNo)}</c:if>）</span>
                </dd>
                <dt>联系电话</dt>
                <dd>${empty borrow.phone ? '—' : fn:escapeXml(borrow.phone)}</dd>
                <dt>设备名称</dt>
                <dd>${fn:escapeXml(borrow.deviceName)}</dd>
                <dt>资产编号</dt>
                <dd>${fn:escapeXml(borrow.assetNo)}</dd>
                <dt>存放位置</dt>
                <dd>${fn:escapeXml(borrow.location)}</dd>
                <dt>借用数量</dt>
                <dd>${borrow.quantity} 台</dd>
                <dt>借出时间</dt>
                <dd><fmt:formatDate value="${borrow.borrowDate}" pattern="yyyy-MM-dd HH:mm"/></dd>
                <dt>应还时间</dt>
                <dd><strong class="${overdueDays > 0 ? 'text-danger' : ''}">
                    <fmt:formatDate value="${borrow.dueDate}" pattern="yyyy-MM-dd HH:mm"/></strong></dd>
                <dt>借用用途</dt>
                <dd>${fn:escapeXml(borrow.purpose)}</dd>
            </dl>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">归还结算</div>
        </div>
        <div class="card-body">
            <div class="note-box">
                当前时间：<fmt:formatDate value="${now}" pattern="yyyy-MM-dd HH:mm"/><br>
                逾期天数：
                <strong class="${overdueDays > 0 ? 'text-danger' : 'text-success'}">${overdueDays} 天</strong><br>
                预计罚金：
                <strong class="${overdueDays > 0 ? 'text-danger' : ''}">￥<fmt:formatNumber
                        value="${estimatedFine}" pattern="0.00"/></strong>
                <span class="small">（每天每台 ￥<fmt:formatNumber value="1" pattern="0.00"/> ×
                    ${borrow.quantity} 台 × ${overdueDays} 天）</span>
            </div>

            <form method="post" action="${ctx}/manage/borrow/return" class="form mt-16">
                <input type="hidden" name="id" value="${borrow.id}">
                <label class="field">损坏 / 丢失数量
                    <input type="number" name="damageQty" min="0" max="${borrow.quantity}" value="0">
                </label>
                <div class="hint">
                    损坏或丢失的设备会从台账总量中扣减；完好设备自动回补为可借库存。
                    不填视为全部完好归还。
                </div>
                <label class="field">归还备注
                    <textarea name="returnRemark" placeholder="如：设备完好、配件齐全；或说明损坏情况"></textarea>
                </label>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary"
                            onclick="return confirm('确认完成归还登记？设备库存、逾期天数与罚金将同步更新。');">
                        确认归还
                    </button>
                    <a class="btn btn-ghost" href="${ctx}/manage/borrow/list?tab=overdue">取消</a>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
