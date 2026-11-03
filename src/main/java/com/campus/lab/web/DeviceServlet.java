package com.campus.lab.web;

import com.campus.lab.entity.Device;
import com.campus.lab.service.CategoryService;
import com.campus.lab.service.DeviceService;
import com.campus.lab.util.BizException;
import com.campus.lab.util.DateUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;

/** 设备台账：浏览、检索、新增、编辑、状态流转、删除 */
@WebServlet("/device/*")
public class DeviceServlet extends BaseServlet {

    private final DeviceService deviceService = new DeviceService();
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        if ("detail".equals(action)) {
            detail(req, resp);
        } else if ("form".equals(action)) {
            form(req, resp);
        } else if ("save".equals(action)) {
            save(req, resp);
        } else if ("delete".equals(action)) {
            delete(req, resp);
        } else if ("status".equals(action)) {
            status(req, resp);
        } else {
            list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = str(req, "keyword");
        Long categoryId = longParam(req, "categoryId");
        String status = str(req, "status");
        int page = intParam(req, "page", 1);
        req.setAttribute("pageBean", deviceService.page(keyword, categoryId, status, page));
        req.setAttribute("categories", categoryService.listAll());
        req.setAttribute("keyword", keyword);
        req.setAttribute("categoryId", categoryId);
        req.setAttribute("status", status);
        forward(req, resp, "device/list.jsp");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Long id = longParam(req, "id");
        Device device = id == null ? null : deviceService.get(id);
        if (device == null) {
            throw new BizException("设备不存在或已被删除");
        }
        req.setAttribute("device", device);
        forward(req, resp, "device/detail.jsp");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireStaff(req);
        Long id = longParam(req, "id");
        if (id != null) {
            Device device = deviceService.get(id);
            if (device == null) {
                throw new BizException("设备不存在");
            }
            req.setAttribute("device", device);
        }
        req.setAttribute("categories", categoryService.listAll());
        forward(req, resp, "device/form.jsp");
    }

    private void save(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireStaff(req);
        Long id = longParam(req, "id");
        Device device = new Device();
        device.setId(id);
        device.setAssetNo(str(req, "assetNo"));
        device.setName(str(req, "name"));
        device.setCategoryId(longParam(req, "categoryId"));
        device.setModel(str(req, "model"));
        device.setLocation(str(req, "location"));
        device.setTotalQty(intParam(req, "totalQty", 1));
        device.setDescription(str(req, "description"));
        String priceText = str(req, "price");
        if (!priceText.isEmpty()) {
            try {
                device.setPrice(new BigDecimal(priceText));
            } catch (NumberFormatException e) {
                throw new BizException("单价请填写数字");
            }
        }
        device.setPurchaseDate(DateUtil.parse(str(req, "purchaseDate")));

        deviceService.save(device, id == null);
        log(req, "设备管理", id == null ? "新增设备" : "编辑设备",
                device.getAssetNo() + " " + device.getName());
        flash(req, "success", id == null ? "设备已新增" : "设备信息已更新");
        redirect(req, resp, "/device/list");
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        Long id = longParam(req, "id");
        Device device = id == null ? null : deviceService.get(id);
        deviceService.delete(id);
        log(req, "设备管理", "删除设备", device == null ? String.valueOf(id) : device.getAssetNo() + " " + device.getName());
        flash(req, "success", "设备已删除");
        redirect(req, resp, "/device/list");
    }

    private void status(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireStaff(req);
        Long id = longParam(req, "id");
        String status = str(req, "status");
        Device device = id == null ? null : deviceService.get(id);
        deviceService.changeStatus(id, status);
        log(req, "设备管理", "变更设备状态",
                (device == null ? String.valueOf(id) : device.getName()) + " -> " + status);
        flash(req, "success", "设备状态已更新");
        redirect(req, resp, "/device/list");
    }
}
