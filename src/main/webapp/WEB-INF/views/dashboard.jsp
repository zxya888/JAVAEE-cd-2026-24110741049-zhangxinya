<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="数据看板" scope="request"/>
<c:set var="active" value="dashboard" scope="request"/>
<jsp:useBean id="now" class="java.util.Date" scope="page"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>你好，${fn:escapeXml(loginUser.realName)}</h2>
        <div class="sub">
            今天是 <fmt:formatDate value="${now}" pattern="yyyy 年 MM 月 dd 日"/>，
            全馆共 ${stats.deviceKinds} 种设备、${stats.deviceTotal} 台库存
        </div>
    </div>
    <div class="btn-group">
        <a class="btn btn-primary" href="${ctx}/borrow/apply">＋ 申请借用</a>
        <a class="btn btn-ghost" href="${ctx}/device/list">浏览设备</a>
    </div>
</div>

<div class="grid grid-4">
    <div class="stat">
        <div class="label">设备总量</div>
        <div class="value">${stats.deviceTotal}<span class="small muted"> 台</span></div>
        <div class="sub">${stats.deviceKinds} 种设备台账</div>
    </div>
    <div class="stat ok">
        <div class="label">当前可借</div>
        <div class="value">${stats.deviceAvailable}<span class="small muted"> 台</span></div>
        <div class="sub">实时可用库存</div>
    </div>
    <div class="stat">
        <div class="label">借出中</div>
        <div class="value">${stats.borrowingCount}<span class="small muted"> 单</span></div>
        <div class="sub">今日新申请 ${stats.todayApply} 单</div>
    </div>
    <div class="stat warn">
        <div class="label">逾期未还</div>
        <div class="value">${stats.overdueCount}<span class="small muted"> 单</span></div>
        <div class="sub">累计罚金 ￥<fmt:formatNumber value="${stats.totalFine}" pattern="0.00"/></div>
    </div>
</div>

<div class="split mt-16">
    <div class="card">
        <div class="card-head">
            <div class="card-title">我的借用概览</div>
            <div class="btn-group">
                <a class="btn btn-ghost btn-sm" href="${ctx}/borrow/my">我的借用</a>
                <a class="btn btn-ghost btn-sm" href="${ctx}/notice/list">消息通知</a>
            </div>
        </div>
        <div class="card-body">
            <div class="mini-metrics">
                <div class="mini-metric">
                    <div class="k">借出中</div>
                    <div class="v">${my.myBorrowing}</div>
                </div>
                <div class="mini-metric">
                    <div class="k">待审批</div>
                    <div class="v">${my.myPending}</div>
                </div>
                <div class="mini-metric">
                    <div class="k">逾期未还</div>
                    <div class="v ${my.myOverdue > 0 ? 'text-danger' : ''}">${my.myOverdue}</div>
                </div>
                <div class="mini-metric">
                    <div class="k">累计借用</div>
                    <div class="v">${my.myTotal}</div>
                </div>
            </div>
            <c:if test="${my.myOverdue > 0}">
                <div class="flash flash-danger mt-16">
                    您有 ${my.myOverdue} 条借用单已逾期，请尽快归还；逾期期间不能提交新的借用申请。
                </div>
            </c:if>
            <c:if test="${my.myFine > 0}">
                <div class="hint mt-8">
                    当前累计逾期罚金：<strong class="text-danger">￥<fmt:formatNumber value="${my.myFine}" pattern="0.00"/></strong>
                </div>
            </c:if>
            <div class="note-box mt-16">
                <strong>借用规则：</strong>单次最多 3 台、最长 30 天；同时未结清不超过 3 单；
                逾期每天每台 1 元罚金，逾期未还将暂停新的借用申请。
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">分类借用热度</div>
            <span class="hint">含历史归还记录</span>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty rank}">
                    <div class="empty">暂无借用数据</div>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${rank}" var="row">
                        <div class="bar-row">
                            <span class="name" title="${fn:escapeXml(row.name)}">${fn:escapeXml(row.name)}</span>
                            <span class="bar"><i style="width:${row.percent}%"></i></span>
                            <span class="cnt">${row.cnt}</span>
                        </div>
                    </c:forEach>
                    <div class="hint mt-8">柱状长度按借用单量最高的分类等比换算。</div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<c:if test="${loginUser.role == 'ADMIN' or loginUser.role == 'TEACHER'}">
    <div class="grid grid-2 mt-16">
        <div class="card">
            <div class="card-head">
                <div class="card-title">待审批申请</div>
                <a class="btn btn-ghost btn-sm" href="${ctx}/manage/borrow/list?tab=pending">全部待审批</a>
            </div>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>借用单号</th>
                        <th>借用人</th>
                        <th>设备</th>
                        <th>应还时间</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${pendingPage.list}" var="b" end="4">
                        <tr>
                            <td class="num">${b.borrowNo}</td>
                            <td>${fn:escapeXml(b.realName)}</td>
                            <td>${fn:escapeXml(b.deviceName)} × ${b.quantity}</td>
                            <td class="nowrap"><fmt:formatDate value="${b.dueDate}" pattern="MM-dd HH:mm"/></td>
                            <td class="text-right">
                                <a class="btn btn-ghost btn-sm" href="${ctx}/borrow/detail?id=${b.id}">审批</a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty pendingPage.list}">
                        <tr>
                            <td colspan="5">
                                <div class="empty">暂无待审批申请</div>
                            </td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <div class="card-head">
                <div class="card-title">逾期未还</div>
                <a class="btn btn-ghost btn-sm" href="${ctx}/manage/borrow/list?tab=overdue">逾期清单</a>
            </div>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>借用单号</th>
                        <th>借用人</th>
                        <th>设备</th>
                        <th>应还时间</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${overduePage.list}" var="b" end="4">
                        <tr>
                            <td class="num">${b.borrowNo}</td>
                            <td>${fn:escapeXml(b.realName)}</td>
                            <td>${fn:escapeXml(b.deviceName)} × ${b.quantity}</td>
                            <td class="nowrap text-danger">
                                <fmt:formatDate value="${b.dueDate}" pattern="MM-dd HH:mm"/>
                            </td>
                            <td class="text-right">
                                <a class="btn btn-warn btn-sm" href="${ctx}/manage/borrow/return?id=${b.id}">归还</a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty overduePage.list}">
                        <tr>
                            <td colspan="5">
                                <div class="empty">当前没有逾期设备</div>
                            </td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</c:if>

<div class="split mt-16">
    <div class="card">
        <div class="card-head">
            <div class="card-title">最近借用动态</div>
            <a class="btn btn-ghost btn-sm" href="${ctx}/borrow/my">我的记录</a>
        </div>
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th>借用单号</th>
                    <th>设备</th>
                    <th>借用人</th>
                    <th>数量</th>
                    <th>应还时间</th>
                    <th>状态</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${recentBorrows}" var="b">
                    <tr>
                        <td class="num">${b.borrowNo}</td>
                        <td>
                            <div class="title-cell">
                                <strong>${fn:escapeXml(b.deviceName)}</strong>
                                <span>${fn:escapeXml(b.categoryName)}</span>
                            </div>
                        </td>
                        <td>${fn:escapeXml(b.realName)}</td>
                        <td class="num">${b.quantity}</td>
                        <td class="nowrap"><fmt:formatDate value="${b.dueDate}" pattern="MM-dd HH:mm"/></td>
                        <td><span class="badge ${b.statusCss}">${b.statusText}</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty recentBorrows}">
                    <tr>
                        <td colspan="6">
                            <div class="empty">还没有借用记录，去<a href="${ctx}/device/list">设备台账</a>看看吧</div>
                        </td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">${loginUser.role == 'ADMIN' or loginUser.role == 'TEACHER' ? '最近操作日志' : '使用指引'}</div>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${loginUser.role == 'ADMIN' or loginUser.role == 'TEACHER'}">
                    <c:forEach items="${recentLogs}" var="log">
                        <div class="notice-item" style="padding:10px 0;">
                            <div class="notice-main">
                                <div class="notice-title">
                                    ${fn:escapeXml(log.realName)}
                                    <span class="badge badge-muted">${fn:escapeXml(log.module)}</span>
                                    ${fn:escapeXml(log.action)}
                                </div>
                                <div class="notice-content">${fn:escapeXml(log.detail)}</div>
                            </div>
                            <div class="notice-time">
                                <fmt:formatDate value="${log.createTime}" pattern="MM-dd HH:mm"/>
                            </div>
                        </div>
                    </c:forEach>
                    <c:if test="${empty recentLogs}">
                        <div class="empty">暂无操作日志</div>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <ul class="auth-points" style="color:var(--muted)">
                        <li>在「设备台账」中查看库存与存放位置</li>
                        <li>在「申请借用」中选择设备与归还时间</li>
                        <li>等待教师或管理员审批，通过后到实验室领取</li>
                        <li>使用完毕后在「我的借用」中查看状态并按时归还</li>
                        <li>逾期会收到站内提醒并产生罚金</li>
                    </ul>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
