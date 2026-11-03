<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%--
    入口页：统一跳转到数据看板；未登录时会被 AuthFilter 拦截到登录页。
--%>
<% response.sendRedirect(request.getContextPath() + "/dashboard"); %>
