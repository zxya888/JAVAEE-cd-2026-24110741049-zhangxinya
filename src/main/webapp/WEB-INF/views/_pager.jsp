<%@ page pageEncoding="UTF-8" %>
<c:if test="${pageBean.totalPages > 1}">
    <c:set var="sep" value="${fn:contains(pagerUrl, '?') ? '&' : '?'}"/>
    <div class="pager">
        <div class="pager-info">
            共 ${pageBean.total} 条记录，第 ${pageBean.pageNum} / ${pageBean.totalPages} 页
        </div>
        <div class="pager-links">
            <c:if test="${pageBean.hasPrev}">
                <a href="${pagerUrl}${sep}page=${pageBean.pageNum - 1}">上一页</a>
            </c:if>
            <c:forEach begin="1" end="${pageBean.totalPages}" var="p">
                <a class="${p == pageBean.pageNum ? 'active' : ''}"
                   href="${pagerUrl}${sep}page=${p}">${p}</a>
            </c:forEach>
            <c:if test="${pageBean.hasNext}">
                <a href="${pagerUrl}${sep}page=${pageBean.pageNum + 1}">下一页</a>
            </c:if>
        </div>
    </div>
</c:if>
