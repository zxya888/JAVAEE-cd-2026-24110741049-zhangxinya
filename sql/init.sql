-- 初始化演示数据（先执行 schema.sql）
USE lab_equipment;

-- 账号：admin/admin123、teacher/teacher123、student/student123
INSERT INTO lab_user (username, password, real_name, role, student_no, phone, email, status) VALUES
('admin',   MD5('admin123'),   '系统管理员', 'ADMIN',   'T0001', '13800000001', 'admin@campus.edu.cn',   1),
('teacher', MD5('teacher123'), '张明老师',   'TEACHER', 'T1001', '13800000002', 'teacher@campus.edu.cn', 1),
('student', MD5('student123'), '李华同学',   'STUDENT', '2023010101', '13800000003', 'student@campus.edu.cn', 1),
('wangwu',  MD5('student123'), '王五同学',   'STUDENT', '2023010102', '13800000004', 'wangwu@campus.edu.cn',  1);

INSERT INTO device_category (name, description) VALUES
('电子测量', '示波器、万用表、信号发生器等'),
('光学仪器', '显微镜、分光光度计等'),
('计算机设备', '笔记本、开发板、投影仪等'),
('机械工具', '电钻、台钳、3D打印机等'),
('生物实验', '离心机、培养箱、移液枪等');

INSERT INTO device (asset_no, name, category_id, model, location, total_qty, available_qty, status, purchase_date, price, description) VALUES
('DZ-001', '数字示波器',     1, 'DS1054Z',    '实验楼A301', 8,  7,  'AVAILABLE',   '2023-09-01', 3200.00, '四通道 50MHz，借用需登记探头数量'),
('DZ-002', '数字万用表',     1, 'UT61E',      '实验楼A302', 20, 20, 'AVAILABLE',   '2023-09-01', 480.00,  '高精度台式万用表'),
('DZ-003', '函数信号发生器', 1, 'DG1022Z',    '实验楼A301', 6,  6,  'AVAILABLE',   '2023-10-12', 2600.00, '25MHz 双通道'),
('GX-001', '生物显微镜',     2, 'CX23',       '实验楼B205', 12, 12, 'AVAILABLE',   '2022-05-20', 2100.00, '请轻拿轻放，归还时检查物镜'),
('GX-002', '紫外分光光度计', 2, 'UV-1800',    '实验楼B206', 2,  2,  'AVAILABLE',   '2022-06-01', 38000.00,'精密仪器，须经教师审批'),
('JS-001', '嵌入式开发板',   3, 'STM32F407',  '实验楼C102', 30, 30, 'AVAILABLE',   '2024-01-15', 260.00,  '含电源线、下载器一套'),
('JS-002', '便携式投影仪',   3, 'PT-X387C',   '实验楼C103', 4,  3,  'AVAILABLE',   '2023-03-08', 4500.00, '借用前请确认灯泡状态'),
('JX-001', '桌面级3D打印机', 4, 'Ender-3 S1', '工程楼D105', 3,  3,  'MAINTENANCE','2023-07-22', 1900.00, '喷嘴维修中，暂停外借'),
('SW-001', '高速离心机',     5, 'TG16-WS',    '实验楼B301', 4,  4,  'AVAILABLE',   '2022-11-11', 8800.00, '需培训后方可使用'),
('SW-002', '微量移液枪',     5, 'Eppendorf',  '实验楼B302', 25, 25, 'AVAILABLE',   '2024-02-28', 1200.00, '整套借用，归还清点');

-- 演示借用单：一条已逾期（Listener 启动后会自动标记 OVERDUE 并推送提醒）、一条待审批、一条即将到期、一条已归还
INSERT INTO borrow_record (borrow_no, user_id, device_id, quantity, purpose, borrow_date, due_date, status, approve_user_id, approve_time, approve_remark, create_time) VALUES
('JY202611010001', 3, 1, 1, '电子线路课程设计测量波形', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 'APPROVED', 1, DATE_SUB(NOW(), INTERVAL 10 DAY), '同意借用', DATE_SUB(NOW(), INTERVAL 10 DAY)),
('JY202611020001', 4, 2, 2, '模拟电路实验测量', NULL, DATE_ADD(NOW(), INTERVAL 7 DAY), 'PENDING', NULL, NULL, NULL, NOW()),
('JY202611020002', 2, 7, 1, '课堂教学演示', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 12 HOUR), 'APPROVED', 1, DATE_SUB(NOW(), INTERVAL 2 DAY), '同意借用', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('JY202610200001', 3, 6, 1, '单片机课程作业', DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), 'RETURNED', 1, DATE_SUB(NOW(), INTERVAL 14 DAY), '同意借用', DATE_SUB(NOW(), INTERVAL 14 DAY));

UPDATE borrow_record SET return_date = DATE_SUB(NOW(), INTERVAL 7 DAY), return_remark = '设备完好', overdue_days = 0, fine = 0 WHERE borrow_no = 'JY202610200001';

INSERT INTO notice (user_id, title, content, type, read_status, create_time) VALUES
(3, '欢迎使用设备借用系统', '请先完善个人信息；借用设备后请按时归还，逾期将产生罚金并影响后续借用。', 'SYSTEM', 0, NOW()),
(1, '待审批提醒', '当前有借用申请等待审批，请及时前往「待审批申请」处理。', 'SYSTEM', 0, NOW());
