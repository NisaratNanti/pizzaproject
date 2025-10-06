package com.example.pizzaproject;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.time.LocalDate;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private DatePicker birthDatePicker;
    @FXML private Label messageLabel;

    // --- ส่วนที่เพิ่มเข้ามา ---
    // ตัวแปรสำหรับเก็บ "ผลลัพธ์" ของการสมัคร
    // ถ้าสมัครสำเร็จ จะเก็บ User ใหม่ไว้ที่นี่, ถ้าไม่สำเร็จ จะเป็น null
    private User newlyRegisteredUser = null;

    /**
     * เมธอดใหม่: Getter สำหรับให้ LoginController มาดึงผลลัพธ์กลับไป
     */
    public User getNewlyRegisteredUser() {
        return newlyRegisteredUser;
    }
    // =======================

    @FXML
    void handleRegister() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        LocalDate birthDate = birthDatePicker.getValue();

        // --- Validation ---
        if (username.isEmpty() || password.isEmpty() || birthDate == null) {
            messageLabel.setText("กรุณากรอกข้อมูลให้ครบทุกช่อง");
            return;
        }
        if (!password.equals(confirmPassword)) {
            messageLabel.setText("รหัสผ่านไม่ตรงกัน");
            return;
        }

        // --- Add User to Service ---
        User newUser = new User(username, password, birthDate);
        newUser.setMembershipExpiryDate(LocalDate.now().plusYears(1));
        newUser.setConsecutiveYearsPaid(1);

        boolean isSuccess = UserService.addUser(newUser);

        if (isSuccess) {
            // --- ส่วนที่แก้ไข ---
            // 1. ถ้าสำเร็จ ให้เก็บ User ใหม่ไว้เป็น "ผลลัพธ์"
            this.newlyRegisteredUser = newUser;

            // 2. ปิดหน้าต่างสมัครสมาชิก
            // ดึง Stage (หน้าต่าง) ปัจจุบันมาจาก UI element ใดก็ได้ แล้วสั่งปิด
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.close();
            // =======================
        } else {
            messageLabel.setTextFill(Color.RED);
            messageLabel.setText("Username นี้มีผู้ใช้อื่นแล้ว");
        }
    }
}