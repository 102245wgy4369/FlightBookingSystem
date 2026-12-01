--=========================建数据库和表===============================
CREATE DATABASE FlightBookingSystem;
GO
USE FlightBookingSystem;
GO

--1.旅客表
CREATE TABLE traveler(
    traveler_id INT IDENTITY(1,1) PRIMARY KEY,    -- 旅客编号，主键，自增
    traveler_name VARCHAR(20) NOT NULL,           -- 姓名
    id_card VARCHAR(18) NOT NULL UNIQUE,          -- 身份证号，唯一约束
    phone VARCHAR(11),                            -- 手机号（作为登录账号），唯一约束
    pwd VARCHAR(64) NOT NULL,
    member_level VARCHAR(20) DEFAULT'普通',
    create_time DATETIME DEFAULT GETDATE()
);
GO
--修改phone列为非空，增加唯一约束
ALTER TABLE traveler
ALTER COLUMN phone VARCHAR(11) NOT NULL;
GO
ALTER TABLE traveler
ADD CONSTRAINT UQ_traveler_phone UNIQUE (phone);
GO

--2.航空公司表
CREATE TABLE airline(
    airline_id INT IDENTITY(1,1) PRIMARY KEY,              -- 航司编号，主键
    airline_name VARCHAR(50) NOT NULL,                     -- 航司名称，非空
    account VARCHAR(50) NOT NULL UNIQUE,                   -- 登录账号，非空，唯一
    pwd VARCHAR(64) NOT NULL                               -- 登录密码，非空
);
GO

--3.管理员表
CREATE TABLE admin(
    admin_id INT IDENTITY(1,1) PRIMARY KEY,                -- 管理员编号，主键
    admin_account VARCHAR(50) NOT NULL UNIQUE,             -- 登录账号，非空，唯一
    admin_pwd VARCHAR(64) NOT NULL ,                       -- 登录密码，非空
    admin_name VARCHAR(20)                                 -- 管理员姓名
);
GO

--4.航线表
CREATE TABLE route(
    route_id INT IDENTITY(1,1) PRIMARY KEY,                -- 航线编号，主键
    start_place VARCHAR(50) NOT NULL,                      -- 出发地，非空
    end_place VARCHAR(50) NOT NULL,                        -- 目的地，非空
    distanc INT,                                           -- 距离(公里)
    duration INT                                           -- 飞行时长(分钟)
);
GO

--5.机型表
CREATE TABLE aircraft(
    aircraft_id INT IDENTITY(1,1) PRIMARY KEY,             -- 机型编号，主键
    model_name VARCHAR(50) NOT NULL,                       -- 机型名称，非空
    economy_seats INT NOT NULL DEFAULT 150,                -- 经济舱座位数，非空，默认150
    first_seats INT NOT NULL DEFAULT 10                    -- 头等舱座位数，非空，默认10
);
GO

--6.航班表
CREATE TABLE flight(
    flight_id INT IDENTITY(1,1) PRIMARY KEY,                         -- 航班内部ID，主键
    flight_no VARCHAR(20) NOT NULL,                                  -- 航班号，非空
    route_id INT REFERENCES route(route_id),                         -- 外键：关联航线
    aircraft_id INT REFERENCES aircraft(aircraft_id),                -- 外键：关联机型
    airline_id INT REFERENCES airline(airline_id),                   -- 外键：关联航司
    start_time DATETIME NOT NULL,                                    -- 起飞时间，非空
    arrive_time DATETIME NOT NULL,                                   -- 降落时间，非空
    base_price DECIMAL(10,2) NOT NULL,                               -- 基础票价，非空
    total_seats INT NOT NULL,                                        -- 总座位数，非空
    remaining_seats INT NOT NULL,                                    -- 剩余座位数，非空
    status INT DEFAULT 1                                             -- 状态，默认1(正常)
);
GO

--7.订单表
CREATE TABLE orders (
    order_id VARCHAR(50) PRIMARY KEY,                                -- 订单编号，主键
    traveler_id INT FOREIGN KEY REFERENCES traveler(traveler_id),    -- 外键：关联旅客
    flight_id INT FOREIGN KEY REFERENCES flight(flight_id),          -- 外键：关联航班
    order_time DATETIME DEFAULT GETDATE(),                           -- 下单时间，默认当前时间
    order_status INT NOT NULL DEFAULT 0,                             -- 订单状态，非空，默认0(待支付)
    base_price DECIMAL(10,2) NOT NULL,                               -- 基础票价，非空
    fuel_tax DECIMAL(10,2) NOT NULL DEFAULT 0,                       -- 燃油费+税费，非空，默认0
    total_money DECIMAL(10,2) NOT NULL                               -- 订单总金额，非空
);
GO

--8.系统日志表
CREATE TABLE SystemLogs(
    LogID INT IDENTITY(1,1) PRIMARY KEY,                             -- 日志编号，主键
    OperatorID INT,                                                  -- 操作人ID
    OperatorRole VARCHAR(20),                                        -- 操作人角色
    OperationType VARCHAR(50),                                       -- 操作类型
    OperationDetails VARCHAR(500),                                   -- 操作详情
    LogTime DATETIME DEFAULT GETDATE()                               -- 操作时间，默认当前时间
);
GO


--=========================建立视图，触发器，存储器===============================
--一、视图
-- 1. 航班详细信息视图 (旅客查航班用)
CREATE VIEW v_flight_details AS
SELECT 
    f.flight_id,
    f.flight_no AS '航班号',
    r.start_place AS '出发地',
    r.end_place AS '目的地',
    f.start_time AS '起飞时间',
    a.model_name AS '机型',
    al.airline_name AS '航空公司',
    f.base_price AS '票价',
    f.remaining_seats AS '剩余座位'
FROM flight f
JOIN route r ON f.route_id = r.route_id
JOIN aircraft a ON f.aircraft_id = a.aircraft_id
JOIN airline al ON f.airline_id = al.airline_id;
GO

-- 2. 订单详情视图 (管理员看订单用)
CREATE VIEW v_order_details AS
SELECT 
    o.order_id AS '订单号',
    t.traveler_name AS '旅客姓名',
    t.phone AS '联系电话',
    f.flight_no AS '航班号',
    o.order_time AS '下单时间',
    o.total_money AS '总金额',
    CASE o.order_status 
        WHEN 0 THEN '待支付' 
        WHEN 1 THEN '已出票' 
        WHEN 2 THEN '已退票' 
    END AS '订单状态'
FROM orders o
JOIN traveler t ON o.traveler_id = t.traveler_id
JOIN flight f ON o.flight_id = f.flight_id;
GO


--二、触发器
-- 1. 订票时自动扣减座位，防超卖
CREATE TRIGGER trg_deduct_seats1
ON orders
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    
    -- 声明局部变量获取航班ID
    DECLARE @f_id INT;
    SELECT @f_id = flight_id FROM inserted;

    -- 检查余票是否大于0
    IF (SELECT remaining_seats FROM flight WHERE flight_id = @f_id) > 0
    BEGIN
        -- 扣减余票
        UPDATE flight 
        SET remaining_seats = remaining_seats - 1 
        WHERE flight_id = @f_id;
    END
    ELSE
    BEGIN
        -- 余票为0，抛出异常并回滚事务
        RAISERROR ('该航班座位已售罄，订票失败！', 16, 1);
        ROLLBACK TRANSACTION;
    END
END;
GO
--上面的触发器在遇到多条插入时无法应对，接下来删除上面的触发器并新建一个
IF EXISTS (SELECT * FROM sys.triggers WHERE name = 'trg_deduct_seats')
    DROP TRIGGER trg_deduct_seats;
GO

-- 2. 创建完美版的防超卖触发器
CREATE TRIGGER trg_deduct_seats
ON orders
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;

    -- 第一步：检查是否超卖
    -- 如果一次性买了多张同一个航班的票，需要看该航班剩余座位够不够
    IF EXISTS (
        SELECT 1 
        FROM inserted i
        JOIN flight f ON i.flight_id = f.flight_id
        WHERE f.remaining_seats < (SELECT COUNT(*) FROM inserted i2 WHERE i2.flight_id = i.flight_id)
    )
    BEGIN
        RAISERROR ('该航班座位已售罄，订票失败！', 16, 1);
        ROLLBACK TRANSACTION;
        RETURN;
    END
    -- 第二步：批量扣减座位
    -- 不管 inserted 里有多少行，直接按航班分组扣减
    UPDATE f
    SET f.remaining_seats = f.remaining_seats - (SELECT COUNT(*) FROM inserted i2 WHERE i2.flight_id = f.flight_id)
    FROM flight f
    JOIN (SELECT DISTINCT flight_id FROM inserted) i ON f.flight_id = i.flight_id;
    
END;
GO

-- 2. 退票时恢复座位，并防止重复取消
CREATE TRIGGER trg_refund_seats
ON orders
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    -- 检查是否重复取消
    IF EXISTS (
        SELECT 1 FROM inserted i 
        JOIN deleted d ON i.order_id = d.order_id
        WHERE i.order_status = 2 AND d.order_status = 2
    )
    BEGIN
        RAISERROR ('该订单已经是取消状态，不能重复取消！', 16, 1);
        ROLLBACK TRANSACTION;
        RETURN;
    END

    -- 如果是正常取消（从1变成2），退还座位
    IF EXISTS (SELECT 1 FROM inserted WHERE order_status = 2)
    BEGIN
        UPDATE F
        SET F.remaining_seats = F.remaining_seats + 1
        FROM flight F
        JOIN inserted i ON F.flight_id = i.flight_id
        JOIN deleted d ON i.order_id = d.order_id
        WHERE i.order_status = 2 AND d.order_status = 1;
    END
END;
GO

--三、存储器
-- 1. 订票存储过程
CREATE PROCEDURE sp_book_ticket
    @p_traveler_id INT,
    @p_flight_id INT,
    @p_base_price DECIMAL(10,2),
    @p_fuel_tax DECIMAL(10,2)
AS
BEGIN
    SET NOCOUNT ON;
    -- 自动生成唯一的订单号
    DECLARE @new_order_id VARCHAR(50) = REPLACE(NEWID(), '-', '');
    DECLARE @total DECIMAL(10,2) = @p_base_price + @p_fuel_tax;

    INSERT INTO orders (order_id, traveler_id, flight_id, order_status, base_price, fuel_tax, total_money)
    VALUES (@new_order_id, @p_traveler_id, @p_flight_id, 1, @p_base_price, @p_fuel_tax, @total);
    
    SELECT @new_order_id AS 'NewOrderID';
END;
GO

-- 2. 退票存储过程
CREATE PROCEDURE sp_cancel_order
    @p_order_id VARCHAR(50)
AS
BEGIN
    SET NOCOUNT ON;
    
    IF EXISTS (SELECT 1 FROM orders WHERE order_id = @p_order_id AND order_status != 2)
    BEGIN
        -- 更新状态为2（已退票），这会自动触发上面写好的触发器退座位
        UPDATE orders SET order_status = 2 WHERE order_id = @p_order_id;
    END
    ELSE
    BEGIN
        RAISERROR ('订单不存在或已取消，无法重复操作！', 16, 1);
    END
END;
GO


--===========================插入数据并测试=================================
--1.插入数据
-- 插入管理员
INSERT INTO admin (admin_account,admin_pwd,admin_name)
VALUES ('admin','123456','管理员肥七' );

-- 插入航司
INSERT INTO airline (airline_name,account,pwd)
VALUES ('东方航空','MU_Admin','123456');

-- 插入旅客
INSERT INTO traveler (traveler_name,id_card,phone,pwd,member_level)
VALUES('秦牧','360132200705046245','19388888888','123456','金卡');

-- 插入航线
INSERT INTO route (start_place,end_place,distanc,duration)
VALUES('南昌','北京',1500,150);

-- 插入机型
INSERT INTO aircraft(model_name,economy_seats,first_seats)
VALUES('波音737',150,10);

-- 插入航班
INSERT INTO flight (flight_no,route_id,aircraft_id,airline_id,start_time,arrive_time,base_price,total_seats,remaining_seats,status)
VALUES ('MU1234',1,1,1,'2026-07-01 10:00:00','2026-07-01 14:00:00',800.00,160,160,1);

GO


--二、测试
-- 测试 1：查一下测试航班现在的余票 (应该是 160)
SELECT flight_id, flight_no, remaining_seats FROM flight WHERE flight_id = 1;

-- 测试 2：假装旅客买了一张票 (调用存储过程)
EXEC sp_book_ticket @p_traveler_id = 1, @p_flight_id = 1, @p_base_price = 800, @p_fuel_tax = 50;

-- 测试 3：再查一下余票 (应该变成 159 了，说明触发器生效了)
SELECT flight_id, flight_no, remaining_seats FROM flight WHERE flight_id = 1;

-- 测试 4：查一下刚刚生成的订单，把它的 order_id 记下来
SELECT * FROM v_order_details;

-- 测试 5：退票 (把上面查到的订单号填进去)
EXEC sp_cancel_order @p_order_id = '2B9098FBBF344E71A0654F6727586D65';

-- 测试 6：再查一下余票 (应该变回 160 了，说明退票触发器生效了)
SELECT flight_id, flight_no, remaining_seats FROM flight WHERE flight_id = 1;

UPDATE admin SET admin_pwd = '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92';
UPDATE airline SET pwd = '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92';
UPDATE traveler SET pwd = '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92';
