package com.campus.lab.web;

import com.campus.lab.entity.Category;
import com.campus.lab.service.CategoryService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 设备分类管理（仅管理员） */
@WebServlet("/admin/category/*")
public class CategoryServlet extends BaseServlet {

    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        if ("save".equals(action)) {
            save(req, resp);
        } else if ("delete".equals(action)) {
            delete(req, resp);
        } else {
            list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        Long editId = longParam(req, "editId");
        req.setAttribute("categories", categoryService.listAll());
        if (editId != null) {
            req.setAttribute("editCategory", categoryService.get(editId));
        }
        forward(req, resp, "category/list.jsp");
    }

    private void save(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        Long id = longParam(req, "id");
        Category category = new Category();
        category.setId(id);
        category.setName(str(req, "name"));
        category.setDescription(str(req, "description"));
        categoryService.save(category, id == null);
        log(req, "分类管理", id == null ? "新增分类" : "编辑分类", category.getName());
        flash(req, "success", id == null ? "分类已新增" : "分类已更新");
        redirect(req, resp, "/admin/category/list");
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        Long id = longParam(req, "id");
        Category category = id == null ? null : categoryService.get(id);
        categoryService.delete(id);
        log(req, "分类管理", "删除分类", category == null ? String.valueOf(id) : category.getName());
        flash(req, "success", "分类已删除");
        redirect(req, resp, "/admin/category/list");
    }
}
