package com.example;

import javafx.fxml.FXML;
import javafx.scene.text.Text;

public class AirlineMainController {
    @FXML
    private Text txtWelcome;

    // 这个方法用于接收从登录界面传过来的用户名
    public void setAirlineName(String name) {
        txtWelcome.setText("欢迎您，航司：" + name);
    }
}