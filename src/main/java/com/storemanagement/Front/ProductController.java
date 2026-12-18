package com.storemanagement.Front;

import com.storemanagement.End.Bean.Product.Product;
import com.storemanagement.End.DB.DBUtil;
import com.storemanagement.End.Dao.ProductDao;
import com.storemanagement.End.Exception.DoubleException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ProductController {

    @FXML
    private TextField productIdField;
    @FXML
    private TextField productNameField;
    @FXML
    private TextField supplierIdField;
    @FXML
    private ComboBox<String> capacityBox;
    @FXML
    private TextField purchasePriceField;
    @FXML
    private TextField salePriceField;
    @FXML
    private TextField stockField;
    @FXML
    private ComboBox<String> stateBox;
    @FXML
    private Label messageLabel;
    @FXML
    private TextField searchField;

    @FXML
    private TableView<Product> productTable;
    @FXML
    private TableColumn<Product, String> colProductId;
    @FXML
    private TableColumn<Product, String> colProductName;
    @FXML
    private TableColumn<Product, String> colSupplierId;
    @FXML
    private TableColumn<Product, String> colCapacity;
    @FXML
    private TableColumn<Product, String> colPurchasePrice;
    @FXML
    private TableColumn<Product, String> colSalePrice;
    @FXML
    private TableColumn<Product, String> colStock;
    @FXML
    private TableColumn<Product, String> colState;

    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private final ProductDao productDao = new ProductDao();

    @FXML
    private void initialize() {

        try (Connection conn = DBUtil.getConnection()) {
            System.out.println("连接成功：" + conn.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            e.printStackTrace();
        }

        capacityBox.getItems().addAll("食品", "日用", "烟酒", "其他");
        capacityBox.setValue("食品");
        stateBox.getItems().addAll("正常", "偏低", "缺货");
        stateBox.setValue("正常");

        colProductId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductId()));
        colProductName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductName()));
        colSupplierId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSupplierId()));
        colCapacity.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCapacityDescription()));
        colPurchasePrice.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPurchasePrice() == null ? "" : c.getValue().getPurchasePrice().toPlainString()));
        colSalePrice.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSalePrice() == null ? "" : c.getValue().getSalePrice().toPlainString()));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getProductStock())));
        colState.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStateDescription()));

        try {
            products.addAll(productDao.findAll());
        } catch (SQLException e) {
            showMessage("读取商品失败：" + e.getMessage(), true);
        }
        productTable.setItems(products);

        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });

        DataRefresh.addProductListener(this::reloadProducts);
    }

    private void reloadProducts() {
        try {
            productTable.getSelectionModel().clearSelection();
            products.setAll(productDao.findAll());
        } catch (SQLException e) {
            showMessage("刷新商品失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onSaveClick() {
        Product product = readForm();
        if (product == null) {
            return;
        }
        try {
            productDao.insert(product);
            products.add(product);
            showMessage("保存成功：" + product.getProductId() + "（" + product.getCapacityDescription() + "）", false);
            clearFields();
        } catch (SQLException e) {
            showMessage("保存到数据库失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onUpdateClick() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("请先在表格中选择要更新的商品", true);
            return;
        }
        Product updated = readForm();
        if (updated == null) {
            return;
        }
        try {
            productDao.update(updated);
            int index = products.indexOf(selected);
            products.set(index, updated);
            showMessage("更新成功：" + updated.getProductId(), false);
            clearFields();
        } catch (SQLException e) {
            showMessage("更新数据库失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onDeleteClick() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("请先在表格中选择要删除的商品", true);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "确定删除商品 " + selected.getProductId() + " 吗？", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            productDao.deleteById(selected.getProductId());
            products.remove(selected);
            clearFields();
            showMessage("删除成功", false);
        } catch (SQLException e) {
            showMessage("删除失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onClearClick() {
        clearFields();
        messageLabel.setText("");
    }

    @FXML
    protected void onSearchClick() {
        try {
            List<Product> result = productDao.search(textOf(searchField));
            productTable.getSelectionModel().clearSelection();
            products.setAll(result);
            showMessage("查询到 " + result.size() + " 件商品", false);
        } catch (SQLException e) {
            showMessage("查询失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onResetSearchClick() {
        searchField.clear();
        reloadProducts();
        showMessage("已显示全部商品", false);
    }

    private Product readForm() {
        String productId = textOf(productIdField);
        String productName = textOf(productNameField);
        String supplierId = textOf(supplierIdField);

        if (productId.isEmpty() || productName.isEmpty() || supplierId.isEmpty()) {
            showMessage("商品ID、名称、供应商ID不能为空", true);
            return null;
        }

        BigDecimal purchasePrice;
        BigDecimal salePrice;
        double stock;
        try {
            purchasePrice = new BigDecimal(textOf(purchasePriceField));
            salePrice = new BigDecimal(textOf(salePriceField));
            stock = Double.parseDouble(textOf(stockField));
        } catch (NumberFormatException e) {
            showMessage("进价、售价或库存数量不是合法数字", true);
            return null;
        }
        if (purchasePrice.signum() < 0 || salePrice.signum() < 0 || stock < 0) {
            showMessage("进价、售价和库存数量不能为负数", true);
            return null;
        }

        try {
            return new Product(productId, productName, supplierId, purchasePrice, salePrice, stock,
                    capacityBox.getValue(), stateBox.getValue());
        } catch (DoubleException e) {
            showMessage("库存数量不合法：" + e.getMessage(), true);
            return null;
        }
    }

    private void fillForm(Product product) {
        productIdField.setText(product.getProductId());
        productNameField.setText(product.getProductName());
        supplierIdField.setText(product.getSupplierId());
        capacityBox.setValue(product.getCapacityDescription());
        purchasePriceField.setText(product.getPurchasePrice().toPlainString());
        salePriceField.setText(product.getSalePrice().toPlainString());
        stockField.setText(String.valueOf(product.getProductStock()));
        stateBox.setValue(product.getStateDescription());
        productIdField.setDisable(true);
        showMessage("正在编辑 " + product.getProductId() + "，修改后点“更新选中”", false);
    }

    private void clearFields() {
        productIdField.setDisable(false);
        productIdField.clear();
        productNameField.clear();
        supplierIdField.clear();
        purchasePriceField.clear();
        salePriceField.clear();
        stockField.clear();
        capacityBox.setValue("食品");
        stateBox.setValue("正常");
        productTable.getSelectionModel().clearSelection();
    }

    private String textOf(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.setStyle(error ? "-fx-text-fill: #c62828;" : "-fx-text-fill: #2e7d32;");
    }
}
