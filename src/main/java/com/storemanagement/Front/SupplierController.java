package com.storemanagement.Front;

import com.storemanagement.End.Bean.Supplier.Supplier;
import com.storemanagement.End.Bean.Supplier.Supplier_Dealer;
import com.storemanagement.End.Bean.Supplier.Supplier_Produce;
import com.storemanagement.End.Bean.Supplier.Supplier_Wholesale;
import com.storemanagement.End.Dao.SupplierDao;
import com.storemanagement.End.Exception.IntException;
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
import java.sql.SQLException;
import java.util.List;

public class SupplierController {

    @FXML
    private TextField supplierIdField;
    @FXML
    private TextField supplierNameField;
    @FXML
    private ComboBox<String> capacityBox;
    @FXML
    private TextField quantityField;
    @FXML
    private TextField maxAmountField;
    @FXML
    private Label messageLabel;
    @FXML
    private TextField searchField;

    @FXML
    private TableView<Supplier> supplierTable;
    @FXML
    private TableColumn<Supplier, String> colSupplierId;
    @FXML
    private TableColumn<Supplier, String> colSupplierName;
    @FXML
    private TableColumn<Supplier, String> colCapacity;
    @FXML
    private TableColumn<Supplier, String> colQuantity;
    @FXML
    private TableColumn<Supplier, String> colMaxAmount;

    private final ObservableList<Supplier> suppliers = FXCollections.observableArrayList();
    private final SupplierDao supplierDao = new SupplierDao();

    @FXML
    private void initialize() {
        capacityBox.getItems().addAll("生产商", "批发商", "零售商");
        capacityBox.setValue("生产商");

        colSupplierId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSupplierId()));
        colSupplierName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSupplierName()));
        colCapacity.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSupplierCapacityDescription()));
        colQuantity.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));
        colMaxAmount.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMaxAmount() == null ? "" : c.getValue().getMaxAmount().toPlainString()));

        try {
            suppliers.addAll(supplierDao.findAll());
        } catch (SQLException e) {
            showMessage("读取供应商失败：" + e.getMessage(), true);
        }
        supplierTable.setItems(suppliers);

        supplierTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
    }

    @FXML
    protected void onSaveClick() {
        Supplier supplier = readForm();
        if (supplier == null) {
            return;
        }
        try {
            supplierDao.insert(supplier);
            suppliers.add(supplier);
            showMessage("保存成功：" + supplier.getSupplierId() + "（" + supplier.getSupplierCapacityDescription() + "）", false);
            clearFields();
        } catch (SQLException e) {
            showMessage("保存到数据库失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onUpdateClick() {
        Supplier selected = supplierTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("请先在表格中选择要更新的供应商", true);
            return;
        }
        Supplier updated = readForm();
        if (updated == null) {
            return;
        }
        try {
            supplierDao.update(updated);
            int index = suppliers.indexOf(selected);
            suppliers.set(index, updated);
            showMessage("更新成功：" + updated.getSupplierId(), false);
            clearFields();
        } catch (SQLException e) {
            showMessage("更新数据库失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onDeleteClick() {
        Supplier selected = supplierTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("请先在表格中选择要删除的供应商", true);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "确定删除供应商 " + selected.getSupplierId() + " 吗？", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            supplierDao.deleteById(selected.getSupplierId());
            suppliers.remove(selected);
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
            List<Supplier> result = supplierDao.search(textOf(searchField));
            supplierTable.getSelectionModel().clearSelection();
            suppliers.setAll(result);
            showMessage("查询到 " + result.size() + " 个供应商", false);
        } catch (SQLException e) {
            showMessage("查询失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onResetSearchClick() {
        searchField.clear();
        try {
            supplierTable.getSelectionModel().clearSelection();
            suppliers.setAll(supplierDao.findAll());
            showMessage("已显示全部供应商", false);
        } catch (SQLException e) {
            showMessage("刷新供应商失败：" + e.getMessage(), true);
        }
    }

    private Supplier readForm() {
        String supplierId = textOf(supplierIdField);
        String supplierName = textOf(supplierNameField);

        if (supplierId.isEmpty() || supplierName.isEmpty()) {
            showMessage("供应商ID和名称不能为空", true);
            return null;
        }

        int quantity;
        BigDecimal maxAmount;
        try {
            quantity = Integer.parseInt(textOf(quantityField));
            maxAmount = new BigDecimal(textOf(maxAmountField));
        } catch (NumberFormatException e) {
            showMessage("供货品类数或最大供货额度不是合法数字", true);
            return null;
        }
        if (quantity < 0 || maxAmount.signum() < 0) {
            showMessage("供货品类数和最大供货额度不能为负数", true);
            return null;
        }

        try {
            return switch (capacityBox.getValue()) {
                case "批发商" -> new Supplier_Wholesale(supplierId, supplierName, quantity, maxAmount);
                case "零售商" -> new Supplier_Dealer(supplierId, supplierName, quantity, maxAmount);
                default -> new Supplier_Produce(supplierId, supplierName, quantity, maxAmount);
            };
        } catch (IntException e) {
            showMessage("供货品类数不合法：" + e.getMessage(), true);
            return null;
        }
    }

    private void fillForm(Supplier supplier) {
        supplierIdField.setText(supplier.getSupplierId());
        supplierNameField.setText(supplier.getSupplierName());
        capacityBox.setValue(supplier.getSupplierCapacityDescription());
        quantityField.setText(String.valueOf(supplier.getQuantity()));
        maxAmountField.setText(supplier.getMaxAmount().toPlainString());
        supplierIdField.setDisable(true);
        showMessage("正在编辑 " + supplier.getSupplierId() + "，修改后点“更新选中”", false);
    }

    private void clearFields() {
        supplierIdField.setDisable(false);
        supplierIdField.clear();
        supplierNameField.clear();
        quantityField.clear();
        maxAmountField.clear();
        capacityBox.setValue("生产商");
        supplierTable.getSelectionModel().clearSelection();
    }

    private String textOf(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.setStyle(error ? "-fx-text-fill: #c62828;" : "-fx-text-fill: #2e7d32;");
    }
}
