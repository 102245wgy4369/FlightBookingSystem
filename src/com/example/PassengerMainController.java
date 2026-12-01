package com.example;

import com.example.model.FlightView;
import com.example.model.OrderView;
import com.example.util.DBUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PassengerMainController {

    @FXML private Text txtWelcome;
    @FXML private TextField txtSearchStart;
    @FXML private TextField txtSearchEnd;
    @FXML private TableView<FlightView> flightTable;
    @FXML private TableColumn<FlightView, String> colFlightNo, colStart, colEnd, colTime, colAirline;
    @FXML private TableColumn<FlightView, Double> colPrice;
    @FXML private TableColumn<FlightView, Integer> colRemaining;
    // ======== 新增部分：我的订单 ========
    @FXML private TableView<OrderView> orderTable;
    @FXML private TableColumn<OrderView, String> colOrderId, colOrderFlightNo, colOrderTime, colOrderStatus;
    @FXML private TableColumn<OrderView, Double> colOrderMoney;

    private int currentTravelerId; // 保存当前登录的旅客ID

    // 登录跳转时调用的方法
    public void setTravelerInfo(int id, String name) {
        this.currentTravelerId = id;
        if (txtWelcome != null) {
            txtWelcome.setText("欢迎您，旅客：" + name + " (ID:" + id + ")");
        }
    }

    // 界面初始化方法（JavaFX 自动调用）
    @FXML
    public void initialize() {
        // 1. 绑定表格列到 Model 的属性
        colFlightNo.setCellValueFactory(new PropertyValueFactory<>("flightNo"));
        colStart.setCellValueFactory(new PropertyValueFactory<>("startPlace"));
        colEnd.setCellValueFactory(new PropertyValueFactory<>("endPlace"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("startTime"));
        colAirline.setCellValueFactory(new PropertyValueFactory<>("airlineName"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("basePrice"));
        colRemaining.setCellValueFactory(new PropertyValueFactory<>("remainingSeats"));
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colOrderFlightNo.setCellValueFactory(new PropertyValueFactory<>("flightNo"));
        colOrderTime.setCellValueFactory(new PropertyValueFactory<>("orderTime"));
        colOrderMoney.setCellValueFactory(new PropertyValueFactory<>("totalMoney"));
        colOrderStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // 2. 启动时自动加载全部航班
        loadAllFlights();
    }

    // 加载全部航班
    @FXML
    public void loadAllFlights() {
        String sql = "SELECT * FROM v_flight_details";
        executeQueryAndPopulate(sql, null, null);
    }

    // 搜索指定航班
    @FXML
    public void searchFlights() {
        String start = txtSearchStart.getText().trim();
        String end = txtSearchEnd.getText().trim();
        
        if (start.isEmpty() && end.isEmpty()) {
            loadAllFlights();
            return;
        }

        // 使用 LIKE 模糊查询
        String sql = "SELECT * FROM v_flight_details WHERE 出发地 LIKE ? AND 目的地 LIKE ?";
        executeQueryAndPopulate(sql, "%" + start + "%", "%" + end + "%");
    }

    // 执行查询并填充表格的公共方法
    private void executeQueryAndPopulate(String sql, String param1, String param2) {
        ObservableList<FlightView> data = FXCollections.observableArrayList();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (param1 != null && param2 != null) {
                pstmt.setString(1, param1);
                pstmt.setString(2, param2);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                // 注意这里的 getString("中文列名")，必须在数据库视图里别名为中文才能这样写
                data.add(new FlightView(
                        rs.getInt("flight_id"),
                        rs.getString("航班号"),
                        rs.getString("出发地"),
                        rs.getString("目的地"),
                        rs.getString("起飞时间"),
                        rs.getString("机型"),
                        rs.getString("航空公司"),
                        rs.getDouble("票价"),
                        rs.getInt("剩余座位")
                ));
            }
            flightTable.setItems(data);
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("错误", "查询航班失败：" + e.getMessage());
        }
    }

    // 订票逻辑
    @FXML
    public void bookTicket() {
        // 1. 获取用户选中的行
        FlightView selectedFlight = flightTable.getSelectionModel().getSelectedItem();
        if (selectedFlight == null) {
            showAlert("提示", "请先在表格中选择要预订的航班！");
            return;
        }

        if (selectedFlight.getRemainingSeats() <= 0) {
            showAlert("提示", "该航班已售罄，请选择其他航班！");
            return;
        }

        // 2. 调用数据库的存储过程 sp_book_ticket
        // 参数: @p_traveler_id, @p_flight_id, @p_base_price, @p_fuel_tax
        String sql = "{call sp_book_ticket(?, ?, ?, ?)}"; 
        
        try (Connection conn = DBUtil.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, currentTravelerId);
            cstmt.setInt(2, selectedFlight.getFlightId());
            cstmt.setDouble(3, selectedFlight.getBasePrice());
            cstmt.setDouble(4, 50.0); // 燃油费暂时固定为 50 元
            
            // 执行存储过程
            // 我们的存储过程最后有一句 SELECT @new_order_id AS 'NewOrderID'
            boolean hasResult = cstmt.execute();
            if (hasResult) {
                ResultSet rs = cstmt.getResultSet();
                if (rs.next()) {
                    String newOrderId = rs.getString("NewOrderID");
                    showAlert("预订成功", "订票成功！\n您的订单号为：" + newOrderId + "\n总金额：" + (selectedFlight.getBasePrice() + 50) + "元");
                }
            }
            
            // 3. 刷新表格，让剩余座位减 1
            loadAllFlights();

        } catch (Exception e) {
            e.printStackTrace();
            // 如果触发器拦截了（比如超卖），这里会捕获到异常
            showAlert("预订失败", "订票失败，可能座位已售罄。\n" + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    public void loadMyOrders() {
        ObservableList<OrderView> data = FXCollections.observableArrayList();
        // 查我们之前建的订单详情视图（加上当前旅客ID过滤）
        // 注意：视图中没有 traveler_id，这里用 SQL 连原表查
        String sql = "SELECT o.order_id, f.flight_no, o.order_time, o.total_money, o.order_status " +
                     "FROM orders o JOIN flight f ON o.flight_id = f.flight_id " +
                     "WHERE o.traveler_id = ? ORDER BY o.order_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentTravelerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int statusInt = rs.getInt("order_status");
                String statusStr = (statusInt == 0) ? "待支付" : (statusInt == 1) ? "已出票" : "已取消";
                data.add(new OrderView(
                    rs.getString("order_id"),
                    rs.getString("flight_no"),
                    rs.getString("order_time"),
                    rs.getDouble("total_money"),
                    statusStr
                ));
            }
            orderTable.setItems(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void cancelOrder() {
        OrderView selectedOrder = orderTable.getSelectionModel().getSelectedItem();
        if (selectedOrder == null) {
            showAlert("提示", "请先选择要退票的订单！");
            return;
        }
        if ("已取消".equals(selectedOrder.getStatus())) {
            showAlert("提示", "该订单已经取消，无需重复操作！");
            return;
        }

        // 调用退票存储过程
        String sql = "{call sp_cancel_order(?)}";
        try (Connection conn = DBUtil.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setString(1, selectedOrder.getOrderId());
            cstmt.execute();
            showAlert("成功", "退票成功！座位已恢复。");
            loadMyOrders(); // 刷新订单列表
            loadAllFlights(); // 刷新航班列表（余票加回去了）
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("失败", "退票失败：" + e.getMessage());
        }
    }
}