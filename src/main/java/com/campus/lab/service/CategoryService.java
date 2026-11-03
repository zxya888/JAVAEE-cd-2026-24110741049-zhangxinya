package com.campus.lab.service;

import com.campus.lab.dao.CategoryDao;
import com.campus.lab.entity.Category;
import com.campus.lab.util.BizException;

import java.util.List;

public class CategoryService {

    private final CategoryDao categoryDao = new CategoryDao();

    public List<Category> listAll() {
        return categoryDao.listAll();
    }

    public Category get(Long id) {
        return categoryDao.findById(id);
    }

    public void save(Category form, boolean isNew) {
        if (form.getName() == null || form.getName().trim().isEmpty()) {
            throw new BizException("请填写分类名称");
        }
        form.setName(form.getName().trim());
        Category same = categoryDao.findByName(form.getName());
        if (same != null && (isNew || !same.getId().equals(form.getId()))) {
            throw new BizException("分类名称已存在");
        }
        if (isNew) {
            categoryDao.insert(form);
        } else {
            if (categoryDao.findById(form.getId()) == null) {
                throw new BizException("分类不存在");
            }
            categoryDao.update(form);
        }
    }

    public void delete(Long id) {
        if (categoryDao.findById(id) == null) {
            throw new BizException("分类不存在");
        }
        if (categoryDao.countDevices(id) > 0) {
            throw new BizException("该分类下仍有设备，请先调整设备分类");
        }
        categoryDao.delete(id);
    }
}
