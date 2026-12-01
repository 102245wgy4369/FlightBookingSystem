package com.example;

import com.example.util.DBUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AdminMainController {
    @FXML private Text txtWelcome;
    
    @FXML private TextField txtFlightNo;
    @FXML private TextField txtRouteId;
    @FXML private TextField txtAircraftId;
    @FXML private TextField txtAirlineId;
    @FXML private DatePicker dpStartDate;
    @FXML private TextField txtStartTime;
    @FXML private TextField txtBasePrice;
    @FXML private TextField txtTotalSeats;

    public void setAdminName(String name) {
        if (txtWelcome != null) {
            txtWelcome.setText("欢迎您，管理员：" + name);
        }
    }

    @FXML
    public void addFlight() {
        try {
            // 简单的获取数据
            String flightNo = txtFlightNo.getText();
            int routeId = Integer.parseInt(txtRouteId.getText());
            int aircraftId = Integer.parseInt(txtAircraftId.getText());
            int airlineId = Integer.parseInt(txtAirlineId.getText());
            String date = dpStartDate.getValue().toString();
            String time = txtStartTime.getText();
            double price = Double.parseDouble(txtBasePrice.getText());
            int seats = Integer.parseInt(txtTotalSeats.getText());

            // 拼接起飞时间 (例如 2026-07-01 10:00:00)
            String startTimeStr = date + " " + time + ":00";
            // 简化处理，降落时间设为起飞时间 + 2 小时
            String arriveTimeStr = date + " " + time + ":00"; 

            String sql = "INSERT INTO flight (flight_no, route_id, aircraft_id, airline_id, start_time, arrive_time, base_price, total_seats, remaining_seats, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";
            
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, flightNo);
                pstmt.setInt(2, routeId);
                pstmt.setInt(3, aircraftId);
                pstmt.setInt(4, airlineId);
                pstmt.setString(5, startTimeStr);
                pstmt.setString(6, arriveTimeStr);
                pstmt.setDouble(7, price);
                pstmt.setInt(8, seats);
                pstmt.setInt(9, seats); // 初始剩余座位等于总座位
                
                pstmt.executeUpdate();
                showAlert("成功", "航班添加成功！");
                
                // 清空输入框
                txtFlightNo.clear();
                
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("错误", "添加失败，请检查输入格式或外键ID是否存在。\n" + e.getMessage());
        }
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
