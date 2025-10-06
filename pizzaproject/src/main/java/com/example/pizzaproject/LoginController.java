package com.example.pizzaproject;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    void handleLogin() throws IOException {
        String username = usernameField.getText();
        String password = passwordField.getText();
        User user = UserService.findUser(username, password);

        if (user != null) {
            openPizzaApp(user);
            // เมื่อเปิดแอปหลักสำเร็จ ให้ปิดหน้าต่าง Login
            closeWindow();
        } else {
            errorLabel.setText("ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง");
        }
    }

    @FXML
    void handleRegisterLink() throws IOException {
        FXMLLoader loader = new FXMLLoader(PizzaApplication.class.getResource("register-view.fxml"));
        Scene scene = new Scene(loader.load(), 400, 450);
        RegisterController registerController = loader.getController();

        Stage registerStage = new Stage();
        registerStage.setTitle("สมัครสมาชิก");
        registerStage.setScene(scene);
        registerStage.initModality(Modality.APPLICATION_MODAL);
        registerStage.showAndWait();

        User newUser = registerController.getNewlyRegisteredUser();
        if (newUser != null) {
            // ถ้าสมัครสำเร็จ ให้เปิดแอปหลัก
            openPizzaApp(newUser);
            // แล้วก็ปิดหน้าต่าง Login ด้วย
            closeWindow();
        }
    }

    /**
     * === แก้ไขเมธอดนี้: เอาโค้ดปิดหน้าต่างออกจากเมธอดนี้ ===
     * ทำให้มันมีหน้าที่แค่ "เปิด" หน้าต่างใหม่อย่างเดียว
     */
    private void openPizzaApp(User user) throws IOException {
        FXMLLoader loader = new FXMLLoader(PizzaApplication.class.getResource("pizza-view.fxml"));
        Scene scene = new Scene(loader.load(), 800, 550);

        PizzaController controller = loader.getController();
        controller.initData(user);

        Stage pizzaStage = new Stage();
        pizzaStage.setTitle("Pizza Order App");
        pizzaStage.setScene(scene);
        pizzaStage.show();

        // -- ลบโค้ดปิดหน้าต่างจากตรงนี้ --
        // Stage currentStage = (Stage) usernameField.getScene().getWindow();
        // currentStage.close();
    }

    /**
     * === เมธอดใหม่: สำหรับปิดหน้าต่าง Login ===
     */
    private void closeWindow() {
        // ดึง Stage (หน้าต่าง) ของ LoginController แล้วสั่งปิด
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }
}