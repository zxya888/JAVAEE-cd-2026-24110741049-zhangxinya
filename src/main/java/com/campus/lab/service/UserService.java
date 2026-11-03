package com.campus.lab.service;

import com.campus.lab.dao.UserDao;
import com.campus.lab.entity.User;
import com.campus.lab.util.BizException;
import com.campus.lab.util.Constants;
import com.campus.lab.util.Md5Util;
import com.campus.lab.util.PageBean;

/**
 * 用户与权限相关业务。
 */
public class UserService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            throw new BizException("请输入账号和密码");
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !Md5Util.md5(password).equals(user.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("账号已被禁用，请联系实验室管理员");
        }
        userDao.updateLastLogin(user.getId());
        user.setPassword(null);
        return user;
    }

    public void register(String username, String password, String confirm, String realName,
                         String studentNo, String phone, String email) {
        if (isBlank(username) || username.trim().length() < 3 || username.trim().length() > 20) {
            throw new BizException("账号长度需为 3~20 个字符");
        }
        if (isBlank(password) || password.length() < 6 || password.length() > 20) {
            throw new BizException("密码长度需为 6~20 个字符");
        }
        if (!password.equals(confirm)) {
            throw new BizException("两次输入的密码不一致");
        }
        if (isBlank(realName)) {
            throw new BizException("请填写真实姓名");
        }
        if (userDao.findByUsername(username.trim()) != null) {
            throw new BizException("该账号已被注册，请更换账号名");
        }
        User u = new User();
        u.setUsername(username.trim());
        u.setPassword(Md5Util.md5(password));
        u.setRealName(realName.trim());
        u.setRole(Constants.ROLE_STUDENT);
        u.setStudentNo(trimOrNull(studentNo));
        u.setPhone(trimOrNull(phone));
        u.setEmail(trimOrNull(email));
        u.setStatus(1);
        userDao.insert(u);
    }

    public PageBean<User> page(String keyword, String role, int pageNum) {
        PageBean<User> pb = new PageBean<User>(pageNum, Constants.PAGE_SIZE);
        long total = userDao.count(keyword, role);
        pb.setTotal(total);
        if (total > 0 && pb.getOffset() >= total) {
            pb.setPageNum((int) pb.getTotalPages());
        }
        pb.setList(userDao.page(keyword, role, pb.getOffset(), pb.getPageSize()));
        return pb;
    }

    public User get(Long id) {
        return userDao.findById(id);
    }

    /** 管理员新增或编辑用户，编辑时账号不可修改且不处理密码 */
    public void save(User form, boolean isNew, String rawPassword) {
        if (isBlank(form.getRealName())) {
            throw new BizException("请填写姓名");
        }
        if (isBlank(form.getRole()) || (!Constants.ROLE_ADMIN.equals(form.getRole())
                && !Constants.ROLE_TEACHER.equals(form.getRole())
                && !Constants.ROLE_STUDENT.equals(form.getRole()))) {
            throw new BizException("请选择正确的角色");
        }
        if (isNew) {
            if (isBlank(form.getUsername()) || form.getUsername().trim().length() < 3) {
                throw new BizException("账号至少 3 个字符");
            }
            if (isBlank(rawPassword) || rawPassword.length() < 6) {
                throw new BizException("初始密码至少 6 个字符");
            }
            if (userDao.findByUsername(form.getUsername().trim()) != null) {
                throw new BizException("该账号已存在");
            }
            form.setUsername(form.getUsername().trim());
            form.setPassword(Md5Util.md5(rawPassword));
            form.setStatus(1);
            userDao.insert(form);
            return;
        }
        User old = userDao.findById(form.getId());
        if (old == null) {
            throw new BizException("用户不存在");
        }
        if (Constants.ROLE_ADMIN.equals(old.getRole()) && !Constants.ROLE_ADMIN.equals(form.getRole())
                && userDao.count(null, Constants.ROLE_ADMIN) <= 1) {
            throw new BizException("系统至少需要保留一名管理员");
        }
        form.setUsername(old.getUsername());
        userDao.update(form);
    }

    public void updateStatus(Long id, int status, Long operatorId) {
        User user = userDao.findById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (operatorId != null && operatorId.equals(id) && status != 1) {
            throw new BizException("不能禁用当前登录账号");
        }
        if (Constants.ROLE_ADMIN.equals(user.getRole()) && status != 1
                && userDao.count(null, Constants.ROLE_ADMIN) <= 1) {
            throw new BizException("系统至少需要保留一名启用的管理员");
        }
        userDao.updateStatus(id, status == 1 ? 1 : 0);
    }

    public void resetPassword(Long id, String newPassword) {
        if (isBlank(newPassword) || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BizException("新密码长度需为 6~20 个字符");
        }
        if (userDao.findById(id) == null) {
            throw new BizException("用户不存在");
        }
        userDao.updatePassword(id, Md5Util.md5(newPassword));
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String trimOrNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
