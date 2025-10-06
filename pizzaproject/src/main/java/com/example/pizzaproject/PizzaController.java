package com.example.pizzaproject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PizzaController {

    @FXML private ListView<Pizza> pizzaListView;
    @FXML private Label pizzaNameLabel;
    @FXML private Label pizzaDescriptionLabel;
    @FXML private Label pizzaPriceLabel;
    @FXML private ListView<CartItem> cartListView;
    @FXML private Label totalPriceLabel;
    @FXML private Label currentUserLabel;
    @FXML private CheckBox dineInCheckBox;
    @FXML private ToggleGroup sizeToggleGroup;
    @FXML private RadioButton sizeSRadio;
    @FXML private CheckBox extraCheeseCheck;
    @FXML private CheckBox pepperoniCheck;
    @FXML private CheckBox mushroomsCheck;
    @FXML private CheckBox baconCheck;
    @FXML private Label promotionLabel;
    @FXML private Button manageMembershipButton;
    @FXML private DatePicker datePickerForTest;

    private ObservableList<Pizza> pizzaMenu = FXCollections.observableArrayList();
    private ObservableList<CartItem> shoppingCart = FXCollections.observableArrayList();
    private User currentUser;
    private Pizza selectedPizza;
    private LocalDate currentDate;

    public void initData(User user) {
        currentUser = user;
        currentUserLabel.setText("ผู้ใช้: " + currentUser.getUsername());
        displayCurrentPromotions();
    }

    @FXML
    public void initialize() {
        this.currentDate = LocalDate.now();
        datePickerForTest.setValue(this.currentDate);
        setupPizzaMenu();
        setupListViews();
        setupSelectionListener();

        sizeToggleGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> updatePriceDisplay());
        extraCheeseCheck.selectedProperty().addListener((obs, oldVal, newVal) -> updatePriceDisplay());
        pepperoniCheck.selectedProperty().addListener((obs, oldVal, newVal) -> updatePriceDisplay());
        mushroomsCheck.selectedProperty().addListener((obs, oldVal, newVal) -> updatePriceDisplay());
        baconCheck.selectedProperty().addListener((obs, oldVal, newVal) -> updatePriceDisplay());

    }

    /**
     * นี่คือเวอร์ชันที่ถูกต้องสำหรับ setupListViews
     * ซึ่งจะสร้าง Cell (แถว) แบบกำหนดเองที่มีปุ่มบวกลบอยู่ในนั้น
     */
    private void setupListViews() {
        // --- ตั้งค่า ListView ของเมนูพิซซ่า (เหมือนเดิม) ---
        pizzaListView.setItems(pizzaMenu);
        pizzaListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Pizza item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item.getName());
            }
        });

        // --- ตั้งค่า ListView ของตะกร้าสินค้า (สร้างใหม่ทั้งหมด) ---
        cartListView.setItems(shoppingCart);
        cartListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(CartItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null); // ไม่มีข้อมูล ให้แสดงเป็นช่องว่าง
                } else {
                    // สร้าง Layout สำหรับ 1 แถวในตะกร้า
                    HBox hbox = new HBox(5);
                    hbox.setAlignment(Pos.CENTER_LEFT);

                    // 1. Label สำหรับแสดงชื่อสินค้า
                    String optionsString = item.getOptions().isEmpty() ? "" : " (" + String.join(", ", item.getOptions()) + ")";
                    Label itemLabel = new Label(String.format("%s (%s)%s", item.getPizza().getName(), item.getSize(), optionsString));
                    HBox.setHgrow(itemLabel, Priority.ALWAYS); // ทำให้ Label ยืดขยายตัวเองให้เต็มพื้นที่
                    itemLabel.setMaxWidth(Double.MAX_VALUE);

                    // 2. ปุ่มลบ (-)
                    Button minusButton = new Button("-");
                    minusButton.setOnAction(event -> {
                        item.decrementQuantity();
                        if (item.getQuantity() <= 0) {
                            shoppingCart.remove(item); // ถ้าจำนวนเป็น 0 หรือน้อยกว่า ให้ลบออกจากตะกร้า
                        }
                        updateCart();
                    });

                    // 3. Label สำหรับแสดงจำนวน
                    Label quantityLabel = new Label(String.valueOf(item.getQuantity()));
                    quantityLabel.setPadding(new Insets(0, 5, 0, 5));

                    // 4. ปุ่มบวก (+)
                    Button plusButton = new Button("+");
                    plusButton.setOnAction(event -> {
                        item.incrementQuantity();
                        updateCart();
                    });

                    // นำชิ้นส่วนทั้งหมดมาประกอบกันใน HBox
                    hbox.getChildren().addAll(itemLabel, minusButton, quantityLabel, plusButton);

                    // ตั้งค่าให้ Cell นี้แสดงผลด้วย HBox ที่เราสร้างขึ้น
                    setGraphic(hbox);
                    setText(null); // ไม่ต้องแสดงข้อความธรรมดาแล้ว
                }
            }
        });
    }

    @FXML
    void handleDateChange() {
        this.currentDate = datePickerForTest.getValue();
        displayCurrentPromotions();
        showAlert(AlertType.INFORMATION, "เปลี่ยนวันที่", "เปลี่ยนวันที่สำหรับทดสอบเป็น: " + this.currentDate);
    }

    private void displayCurrentPromotions() {
        LocalDate today = this.currentDate;
        List<String> promoMessages = new ArrayList<>();
        if (isBirthday(today)) {
            promoMessages.add("🎉 สุขสันต์วันเกิด! (ลด 15%)");
        }
        if (isWeeklyPromotionDay(today)) {
            promoMessages.add("🍕 โปรประจำวัน! (ลด 15%)");
        }
        if (promoMessages.isEmpty()) {
            promotionLabel.setText("");
        } else {
            promotionLabel.setText(String.join(" | ", promoMessages));
        }
    }

    @FXML
    void handleConfirmOrder() {
        if (shoppingCart.isEmpty()) {
            showAlert(AlertType.WARNING, "ตะกร้าว่าง", "กรุณาเพิ่มสินค้าลงในตะกร้าก่อนครับ");
            return;
        }
        double subtotal = calculateSubtotal();
        LocalDate today = this.currentDate;
        double totalDiscountValue = 0;
        List<String> discountReasons = new ArrayList<>();
        boolean isDineIn = dineInCheckBox.isSelected();
        if (isBirthday(today)) {
            totalDiscountValue += subtotal * 0.15;
            discountReasons.add("สุขสันต์วันเกิด! ลด 15%");
        }
        if (isWeeklyPromotionDay(today)) {
            totalDiscountValue += subtotal * 0.15;
            discountReasons.add("โปรโมชันประจำวัน ลด 15%");
        }
        double finalTotal = subtotal - totalDiscountValue;
        String billDetails = createBillDetails(subtotal, totalDiscountValue, discountReasons, finalTotal, isDineIn);
        Alert confirmationAlert = new Alert(AlertType.CONFIRMATION);
        confirmationAlert.setTitle("ยืนยันการสั่งซื้อ");
        confirmationAlert.setHeaderText("กรุณาตรวจสอบรายการสั่งซื้อของคุณ");
        confirmationAlert.setContentText(billDetails);
        Optional<ButtonType> result = confirmationAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            showAlert(AlertType.INFORMATION, "สั่งซื้อสำเร็จ", "ขอบคุณที่ใช้บริการครับ!");
            clearCart();
        }
    }

    @FXML
    void handleManageMembership() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("membership-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("สถานะสมาชิก");
            stage.setScene(new Scene(loader.load()));
            MembershipController controller = loader.getController();
            controller.initData(currentUser);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "เกิดข้อผิดพลาด", "ไม่สามารถเปิดหน้าจัดการสมาชิกได้");
        }
    }

    private void showPizzaDetails(Pizza pizza) {
        selectedPizza = pizza;
        pizzaNameLabel.setText(pizza.getName());
        pizzaDescriptionLabel.setText(pizza.getDescription());
        sizeSRadio.setSelected(true);
        extraCheeseCheck.setSelected(false);
        pepperoniCheck.setSelected(false);
        mushroomsCheck.setSelected(false);
        baconCheck.setSelected(false);
        updatePriceDisplay();
    }

    private void updatePriceDisplay() {
        if (selectedPizza == null) {
            pizzaPriceLabel.setText("ราคา: -");
            return;
        }
        CartItem tempItem = createCartItemFromSelection(1);
        pizzaPriceLabel.setText(String.format("ราคา: %.2f บาท", tempItem.getSingleItemPrice()));
    }

    @FXML
    void handleAddToCart() {
        if (selectedPizza == null) {
            showAlert(AlertType.WARNING, "ผิดพลาด", "กรุณาเลือกพิซซ่าจากรายการก่อนครับ");
            return;
        }
        CartItem newItem = createCartItemFromSelection(1);
        Optional<CartItem> existingItem = shoppingCart.stream()
                .filter(item -> item.equals(newItem))
                .findFirst();
        if (existingItem.isPresent()) {
            existingItem.get().incrementQuantity();
        } else {
            shoppingCart.add(newItem);
        }
        updateCart();
    }

    private CartItem createCartItemFromSelection(int quantity) {
        RadioButton selectedRadio = (RadioButton) sizeToggleGroup.getSelectedToggle();
        String size = selectedRadio.getText();
        List<String> options = new ArrayList<>();
        if (extraCheeseCheck.isSelected()) options.add("เพิ่มชีส");
        if (pepperoniCheck.isSelected()) options.add("เพิ่มเปปเปอโรนี");
        if (mushroomsCheck.isSelected()) options.add("เพิ่มเห็ด");
        if (baconCheck.isSelected()) options.add("เพิ่มเบคอน");
        return new CartItem(selectedPizza, size, options, quantity);
    }

    private void updateCart() {
        cartListView.refresh();
        totalPriceLabel.setText(String.format("ราคารวม: %.2f บาท", calculateSubtotal()));
    }

    private double calculateSubtotal() {
        return shoppingCart.stream().mapToDouble(CartItem::getTotalPrice).sum();
    }

    private void clearCart() {
        shoppingCart.clear();
        dineInCheckBox.setSelected(false);
        updateCart();
    }

    private boolean isBirthday(LocalDate date) {
        return date.getMonth() == currentUser.getBirthDate().getMonth() &&
                date.getDayOfMonth() == currentUser.getBirthDate().getDayOfMonth();
    }

    private boolean isWeeklyPromotionDay(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.WEDNESDAY;
    }

    private String createBillDetails(double subtotal, double discountValue, List<String> reasons, double finalTotal, boolean isDineIn) {
        StringBuilder bill = new StringBuilder();
        for (CartItem item : shoppingCart) {
            String optionsString = item.getOptions().isEmpty() ? "" : " (" + String.join(", ", item.getOptions()) + ")";
            bill.append(String.format("- %s (ขนาด %s)%s x%d\n",
                    item.getPizza().getName(),
                    item.getSize(),
                    optionsString,
                    item.getQuantity()));
        }
        bill.append("----------------------------------\n");
        bill.append(String.format("ยอดรวม: %.2f บาท\n", subtotal));
        if (discountValue > 0) {
            bill.append(String.format("ส่วนลด (%s): -%.2f บาท\n", String.join(" + ", reasons), discountValue));
        }
        if (isDineIn) {
            bill.append("ของแถม (ทานที่ร้าน): พิซซ่า 1 ถาด\n");
        }
        bill.append("----------------------------------\n");
        bill.append(String.format("ยอดที่ต้องชำระ: %.2f บาท", finalTotal));
        return bill.toString();
    }

    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setupPizzaMenu() {
        pizzaMenu.addAll(
                new Pizza("ฮาวายเอี้ยน", "พิซซ่าหน้าแฮมและสับปะรดสุดคลาสสิก", 250.0),
                new Pizza("ซีฟู้ดเดอลุกซ์", "จัดเต็มด้วยกุ้ง หอย ปลาหมึก และซอสซีฟู้ด", 350.0),
                new Pizza("ชีสเต็มคำ", "สำหรับคนรักชีส ด้วยมอสซาเรลล่าชีสเน้นๆ", 220.0),
                new Pizza("เปปเปอโรนีร็อค", "พิซซ่าเปปเปอโรนีรสจัดเต็ม สำหรับคนรักเนื้อ", 280.0),
                new Pizza("ผักสดฟอร์เรสต์", "พิซซ่าหน้าเห็ด พริกหยวก มะเขือเทศ และผักโขม", 230.0),
                new Pizza("บาร์บีคิวชิคเก้น", "ไก่ย่างราดซอสบาร์บีคิว มอสซาเรลล่าชีสเต็มหน้า", 270.0),
                new Pizza("ซุปเปอร์มิ๊กซ์", "รวมทุกอย่าง ทั้งเนื้อสัตว์ ผัก และชีส สำหรับสายจัดเต็ม", 320.0)
        );
    }

    private void setupSelectionListener() {
        pizzaListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showPizzaDetails(newVal);
            }
        });
    }
}