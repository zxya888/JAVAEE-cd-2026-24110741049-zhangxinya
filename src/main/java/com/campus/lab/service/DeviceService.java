package com.campus.lab.service;

import com.campus.lab.dao.CategoryDao;
import com.campus.lab.dao.DeviceDao;
import com.campus.lab.entity.Device;
import com.campus.lab.util.BizException;
import com.campus.lab.util.Constants;
import com.campus.lab.util.PageBean;

import java.math.BigDecimal;
import java.util.List;

/**
 * 设备台账业务：库存一致性、状态流转、删除保护。
 */
public class DeviceService {

    private final DeviceDao deviceDao = new DeviceDao();
    private final CategoryDao categoryDao = new CategoryDao();

    public PageBean<Device> page(String keyword, Long categoryId, String status, int pageNum) {
        PageBean<Device> pb = new PageBean<Device>(pageNum, Constants.PAGE_SIZE);
        long total = deviceDao.count(keyword, categoryId, status);
        pb.setTotal(total);
        if (total > 0 && pb.getOffset() >= total) {
            pb.setPageNum((int) pb.getTotalPages());
        }
        pb.setList(deviceDao.page(keyword, categoryId, status, pb.getOffset(), pb.getPageSize()));
        return pb;
    }

    public Device get(Long id) {
        return deviceDao.findById(id);
    }

    public List<Device> listAvailable() {
        return deviceDao.listAvailable();
    }

    public void save(Device form, boolean isNew) {
        if (form.getAssetNo() == null || form.getAssetNo().trim().isEmpty()) {
            throw new BizException("请填写资产编号");
        }
        if (form.getName() == null || form.getName().trim().isEmpty()) {
            throw new BizException("请填写设备名称");
        }
        if (form.getCategoryId() == null || categoryDao.findById(form.getCategoryId()) == null) {
            throw new BizException("请选择有效的设备分类");
        }
        if (form.getTotalQty() == null || form.getTotalQty() < 1) {
            throw new BizException("库存总量至少为 1");
        }
        if (form.getPrice() != null && form.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("单价不能为负数");
        }
        form.setAssetNo(form.getAssetNo().trim());
        form.setName(form.getName().trim());

        Device sameAsset = deviceDao.findByAssetNo(form.getAssetNo());
        if (sameAsset != null && (isNew || !sameAsset.getId().equals(form.getId()))) {
            throw new BizException("资产编号已存在：" + form.getAssetNo());
        }

        if (isNew) {
            form.setAvailableQty(form.getTotalQty());
            form.setStatus(Constants.DEVICE_AVAILABLE);
            deviceDao.insert(form);
            return;
        }

        Device old = deviceDao.findById(form.getId());
        if (old == null) {
            throw new BizException("设备不存在");
        }
        int borrowed = old.getBorrowedQty();
        int newAvailable = form.getTotalQty() - borrowed;
        if (newAvailable < 0) {
            throw new BizException("该设备已借出 " + borrowed + " 台，库存总量不能小于该数量");
        }
        form.setAvailableQty(newAvailable);
        // 编辑时状态由独立的“状态流转”操作维护
        form.setStatus(old.getStatus());
        deviceDao.update(form);
    }

    public void delete(Long id) {
        Device device = deviceDao.findById(id);
        if (device == null) {
            throw new BizException("设备不存在");
        }
        if (deviceDao.countBorrowing(id) > 0) {
            throw new BizException("该设备存在待审批或未归还的借用单，不能删除");
        }
        if (device.getBorrowedQty() > 0) {
            throw new BizException("该设备尚有设备未归还，不能删除");
        }
        deviceDao.delete(id);
    }

    public void changeStatus(Long id, String status) {
        if (!Constants.DEVICE_AVAILABLE.equals(status)
                && !Constants.DEVICE_MAINTENANCE.equals(status)
                && !Constants.DEVICE_SCRAPPED.equals(status)) {
            throw new BizException("无效的设备状态");
        }
        Device device = deviceDao.findById(id);
        if (device == null) {
            throw new BizException("设备不存在");
        }
        if (!Constants.DEVICE_AVAILABLE.equals(status) && device.getBorrowedQty() > 0) {
            throw new BizException("该设备还有 " + device.getBorrowedQty() + " 台在外借出，请先完成归还");
        }
        deviceDao.changeStatus(id, status);
    }
}
