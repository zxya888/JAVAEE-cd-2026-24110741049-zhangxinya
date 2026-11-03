<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="借用单详情" scope="request"/>
<c:set var="active" value="${manageMode ? 'all' : 'my'}" scope="request"/>
<c:set var="staff" value="${loginUser.role == 'ADMIN' or loginUser.role == 'TEACHER'}" scope="request"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>
<c:choose>
    <c:when test="${manageMode}">
        <c:set var="backUrl" value="${ctx}/manage/borrow/list?tab=all" scope="request"/>
    </c:when>
    <c:otherwise>
        <c:set var="backUrl" value="${ctx}/borrow/my" scope="request"/>
    </c:otherwise>
</c:choose>

<div class="page-head">
    <div>
        <h2>借用单 ${borrow.borrowNo}</h2>
        <div class="sub">
            提交于 <fmt:formatDate value="${borrow.createTime}" pattern="yyyy-MM-dd HH:mm"/>
            · <span class="badge ${borrow.statusCss}">${borrow.statusText}</span>
        </div>
    </div>
    <div class="btn-group">
        <a class="btn btn-ghost" href="${backUrl}">返回列表</a>
        <c:if test="${staff and borrow.canReturn}">
            <a class="btn btn-warn" href="${ctx}/manage/borrow/return?id=${borrow.id}">归还登记</a>
        </c:if>
        <c:if test="${not staff and borrow.canCancel}">
            <form method="post" action="${ctx}/borrow/cancel"
                  onsubmit="return confirm('确定取消该借用申请吗？');">
                <input type="hidden" name="id" value="${borrow.id}">
                <button type="submit" class="btn btn-ghost">取消申请</button>
            </form>
        </c:if>
    </div>
</div>

<c:choose>
    <c:when test="${borrow.status == 'PENDING'}">
        <div class="flash flash-warning">该申请等待审批，审批通过后将扣减设备可借数量并向借用人发送站内通知。</div>
    </c:when>
    <c:when test="${borrow.status == 'APPROVED'}">
        <div class="flash flash-info">
            设备已借出，请于 <strong><fmt:formatDate value="${borrow.dueDate}" pattern="yyyy-MM-dd HH:mm"/></strong>
            前归还；到期前 24 小时系统会自动发送提醒。
        </div>
    </c:when>
    <c:when test="${borrow.status == 'OVERDUE'}">
        <div class="flash flash-danger">
            该借用单已逾期，逾期 ${borrow.overdueDays} 天，预计罚金
            ￥<fmt:formatNumber value="${borrow.fine}" pattern="0.00"/>（归还时按实际逾期天数结算）。
        </div>
    </c:when>
    <c:when test="${borrow.status == 'RETURNED'}">
        <div class="flash flash-success">
            已于 <fmt:formatDate value="${borrow.returnDate}" pattern="yyyy-MM-dd HH:mm"/> 完成归还。
            <c:if test="${borrow.overdueDays > 0}">
                本次逾期 ${borrow.overdueDays} 天，罚金 ￥<fmt:formatNumber value="${borrow.fine}" pattern="0.00"/>。
            </c:if>
            <c:if test="${borrow.damaged}">
                归还时有 ${borrow.damageQty} 台损坏/丢失。
            </c:if>
        </div>
    </c:when>
    <c:when test="${borrow.status == 'REJECTED'}">
        <div class="flash flash-danger">
            该申请已被驳回<c:if test="${not empty borrow.approveRemark}">，原因：<c:out value="${borrow.approveRemark}"/></c:if>。
        </div>
    </c:when>
    <c:otherwise>
        <div class="flash flash-warning">该借用申请已取消。</div>
    </c:otherwise>
</c:choose>

<div class="split">
    <div class="card">
        <div class="card-head">
            <div class="card-title">借用信息</div>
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
                <dt>规格型号</dt>
                <dd>${fn:escapeXml(borrow.model)}</dd>
                <dt>设备分类</dt>
                <dd>${fn:escapeXml(borrow.categoryName)}</dd>
                <dt>存放位置</dt>
                <dd>${fn:escapeXml(borrow.location)}</dd>
                <dt>借用数量</dt>
                <dd>${borrow.quantity} 台</dd>
                <dt>借用用途</dt>
                <dd>${fn:escapeXml(borrow.purpose)}</dd>
                <dt>应还时间</dt>
                <dd>
                    <strong class="${borrow.status == 'OVERDUE' ? 'text-danger' : ''}">
                        <fmt:formatDate value="${borrow.dueDate}" pattern="yyyy-MM-dd HH:mm"/>
                    </strong>
                </dd>
                <dt>审批人</dt>
                <dd>${empty borrow.approveName ? '—' : fn:escapeXml(borrow.approveName)}</dd>
                <dt>审批备注</dt>
                <dd>${empty borrow.approveRemark ? '—' : fn:escapeXml(borrow.approveRemark)}</dd>
                <dt>归还备注</dt>
                <dd>${empty borrow.returnRemark ? '—' : fn:escapeXml(borrow.returnRemark)}</dd>
                <dt>逾期 / 罚金</dt>
                <dd>
                    <c:choose>
                        <c:when test="${borrow.overdueDays > 0}">
                            <span class="text-danger">${borrow.overdueDays} 天</span>
                            / ￥<fmt:formatNumber value="${borrow.fine}" pattern="0.00"/>
                        </c:when>
                        <c:otherwise>无</c:otherwise>
                    </c:choose>
                </dd>
            </dl>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">流转记录</div>
        </div>
        <div class="card-body">
            <ul class="timeline">
                <li class="done">
                    <div class="t-title">提交借用申请</div>
                    <div class="t-time"><fmt:formatDate value="${borrow.createTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                </li>
                <c:if test="${not empty borrow.approveTime}">
                    <li class="${borrow.status == 'REJECTED' ? 'danger' : 'done'}">
                        <div class="t-title">
                            ${borrow.status == 'REJECTED' ? '审批驳回' : '审批通过'}
                            <c:if test="${not empty borrow.approveName}">（${fn:escapeXml(borrow.approveName)}）</c:if>
                        </div>
                        <div class="t-time"><fmt:formatDate value="${borrow.approveTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                    </li>
                </c:if>
                <c:if test="${not empty borrow.borrowDate}">
                    <li class="done">
                        <div class="t-title">设备借出</div>
                        <div class="t-time"><fmt:formatDate value="${borrow.borrowDate}" pattern="yyyy-MM-dd HH:mm"/></div>
                    </li>
                </c:if>
                <li class="${borrow.status == 'OVERDUE' ? 'danger' : (borrow.status == 'RETURNED' ? 'done' : '')}">
                    <div class="t-title">应归还时间</div>
                    <div class="t-time"><fmt:formatDate value="${borrow.dueDate}" pattern="yyyy-MM-dd HH:mm"/></div>
                </li>
                <c:if test="${not empty borrow.returnDate}">
                    <li class="done">
                        <div class="t-title">归还完成</div>
                        <div class="t-time"><fmt:formatDate value="${borrow.returnDate}" pattern="yyyy-MM-dd HH:mm"/></div>
                    </li>
                </c:if>
            </ul>
        </div>
    </div>
</div>

<c:if test="${staff and borrow.status == 'PENDING'}">
    <div class="card mt-16">
        <div class="card-head">
            <div class="card-title">审批操作</div>
            <span class="hint">通过申请会自动扣减设备可借库存</span>
        </div>
        <div class="card-body">
            <form method="post" action="${ctx}/manage/borrow/approve" class="form">
                <input type="hidden" name="id" value="${borrow.id}">
                <label class="field">审批备注
                    <textarea name="remark" placeholder="通过时可留空；驳回时请填写原因，便于借用人了解"></textarea>
                </label>
                <div class="form-actions">
                    <button type="submit" name="pass" value="1" class="btn btn-success"
                            onclick="return confirm('确认通过该申请？通过后将扣减设备库存。');">通过并借出</button>
                    <button type="submit" name="pass" value="0" class="btn btn-danger"
                            onclick="return confirm('确认驳回该借用申请？');">驳回申请</button>
                </div>
            </form>
        </div>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
