<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="设备分类" scope="request"/>
<c:set var="active" value="category" scope="request"/>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head">
    <div>
        <h2>设备分类</h2>
        <div class="sub">分类用于设备台账归类、筛选与借用热度统计；删除前需先清空该分类下的设备</div>
    </div>
</div>

<div class="split">
    <div class="card">
        <div class="card-head">
            <div class="card-title">分类列表</div>
            <span class="badge badge-muted">${fn:length(categories)} 个分类</span>
        </div>
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr>
                    <th>分类名称</th>
                    <th>说明</th>
                    <th>设备种类</th>
                    <th class="text-right">操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${categories}" var="cat">
                    <tr>
                        <td><strong>${fn:escapeXml(cat.name)}</strong></td>
                        <td class="muted">${empty cat.description ? '—' : fn:escapeXml(cat.description)}</td>
                        <td><span class="badge badge-info">${cat.deviceCount}</span></td>
                        <td class="text-right">
                            <div class="btn-group">
                                <a class="btn btn-ghost btn-sm"
                                   href="${ctx}/admin/category/list?editId=${cat.id}">编辑</a>
                                <form method="post" action="${ctx}/admin/category/delete"
                                      onsubmit="return confirm('确定删除该分类吗？');">
                                    <input type="hidden" name="id" value="${cat.id}">
                                    <button type="submit" class="btn btn-danger btn-sm">删除</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty categories}">
                    <tr>
                        <td colspan="4">
                            <div class="empty">暂无分类，请先新增设备分类</div>
                        </td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <div class="card-title">${not empty editCategory ? '编辑分类' : '新增分类'}</div>
            <c:if test="${not empty editCategory}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/category/list">切换到新增</a>
            </c:if>
        </div>
        <div class="card-body">
            <form method="post" action="${ctx}/admin/category/save" class="form">
                <c:if test="${not empty editCategory}">
                    <input type="hidden" name="id" value="${editCategory.id}">
                </c:if>
                <label class="field">分类名称 <span class="req">*</span>
                    <input type="text" name="name" value="${fn:escapeXml(editCategory.name)}"
                           placeholder="如 电子测量" required>
                </label>
                <label class="field">分类说明
                    <textarea name="description"
                              placeholder="分类包含的设备范围"><c:out value="${editCategory.description}"/></textarea>
                </label>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${not empty editCategory ? '保存修改' : '新增分类'}
                    </button>
                    <c:if test="${not empty editCategory}">
                        <a class="btn btn-ghost" href="${ctx}/admin/category/list">取消</a>
                    </c:if>
                </div>
            </form>
            <div class="note-box mt-16">
                <strong>提示：</strong>分类名称不可重复。若分类下仍关联设备，系统会阻止删除，
                请先在设备台账中调整设备分类。
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_footer.jsp" %>
