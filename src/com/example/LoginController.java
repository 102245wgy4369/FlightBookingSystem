package com.example;



import com.example.util.DBUtil;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPwd;
    @FXML
    private ComboBox<String> cbRole;

    @FXML
    public void initialize() {
        cbRole.setItems(FXCollections.observableArrayList("旅客", "航空公司", "管理员"));
        cbRole.getSelectionModel().selectFirst();
    }

    @FXML
    void doLogin(ActionEvent event) {
        String account = txtUsername.getText();
        String pwd = txtPwd.getText();
        String role = cbRole.getValue();

        if (account == null || account.trim().isEmpty() || pwd == null || pwd.trim().isEmpty()) {
            showAlert("提示", "账号和密码不能为空！");
            return;
        }

        // 把明文密码变成密文 
        pwd = com.example.util.SecurityUtil.sha256(pwd);

        // 根据角色决定查哪张表 
        String sql = "";
        if ("管理员".equals(role)) {
            sql = "SELECT * FROM admin WHERE admin_account = ? AND admin_pwd = ?";
        } else if ("航空公司".equals(role)) {
            sql = "SELECT * FROM airline WHERE account = ? AND pwd = ?";
        } else if ("旅客".equals(role)) {
            sql = "SELECT * FROM traveler WHERE phone = ? AND pwd = ?";
        }

        // 连接数据库进行查询
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // 填入参数
            pstmt.setString(1, account);
            pstmt.setString(2, pwd);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // 获取到了真实姓名 realName
                String realName = "";
                if ("管理员".equals(role)) realName = rs.getString("admin_name");
                else if ("航空公司".equals(role)) realName = rs.getString("airline_name");
                else if ("旅客".equals(role)) realName = rs.getString("traveler_name");

                // ================= 核心跳转逻辑 =================
                try {
                    // 1. 关闭当前登录窗口
                    javafx.stage.Stage currentStage = (javafx.stage.Stage) txtUsername.getScene().getWindow();
                    currentStage.close(); 

                    javafx.fxml.FXMLLoader loader = null;
                    
                    // 2. 根据角色决定加载哪个 FXML，并设置数据
                    if ("管理员".equals(role)) {
                        loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/example/AdminMain.fxml"));
                        javafx.scene.Parent root = loader.load();
                        AdminMainController controller = loader.getController();
                        controller.setAdminName(realName);
                        openNewWindow(root, "管理员端");
                        
                    } else if ("航空公司".equals(role)) {
                        loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/example/AirlineMain.fxml"));
                        javafx.scene.Parent root = loader.load();
                        AirlineMainController controller = loader.getController();
                        controller.setAirlineName(realName); 
                        openNewWindow(root, "航司端");
                        
                    } else if ("旅客".equals(role)) {
                        loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/example/PassengerMain.fxml"));
                        javafx.scene.Parent root = loader.load();
                        PassengerMainController controller = loader.getController();
                        // 获取旅客ID
                        int travelerId = rs.getInt("traveler_id");
                        controller.setTravelerInfo(travelerId, realName); // 传两个参数
                        openNewWindow(root, "旅客端");
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert("错误", "界面跳转失败！请检查终端日志。");
                }
            } else {
                showAlert("失败", "账号或密码错误，或者角色选择不对！");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("数据库错误", "连接失败！请检查数据库是否开启，账号密码是否正确。\n错误信息：" + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // 提取出来的公共打开窗口方法
    private void openNewWindow(javafx.scene.Parent root, String roleName) {
        javafx.stage.Stage newStage = new javafx.stage.Stage();
        newStage.setTitle("机票预订系统 - " + roleName);
        newStage.setScene(new javafx.scene.Scene(root, 800, 600));
        newStage.show();
    }
}