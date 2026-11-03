<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="操作提示" scope="request"/>
<c:set var="active" value="" scope="request"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="card" style="max-width: 680px; margin: 40px auto;">
    <div class="card-body" style="text-align:center; padding: 44px 30px;">
        <div style="width:54px;height:54px;border-radius:50%;background:#fee2e2;color:#b91c1c;
                    display:grid;place-items:center;font-size:26px;font-weight:800;margin:0 auto;">
            !
        </div>
        <h2 class="mt-16">操作未完成</h2>
        <p class="muted mt-8">
            <c:choose>
                <c:when test="${not empty msg}"><c:out value="${msg}"/></c:when>
                <c:when test="${not empty pageContext.errorData.statusCode}">
                    请求的页面不存在或系统出现异常（错误码 ${pageContext.errorData.statusCode}）
                </c:when>
                <c:otherwise>请求的页面不存在或系统出现异常，请返回后重试。</c:otherwise>
            </c:choose>
        </p>
        <div class="form-actions" style="justify-content:center; margin-top: 20px;">
            <a class="btn btn-primary" href="${ctx}/dashboard">返回数据看板</a>
            <a class="btn btn-ghost" href="javascript:history.back()">返回上一页</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
