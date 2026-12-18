package com.storemanagement.Front;

import com.storemanagement.End.Bean.StockRecord.StockRecord;
import com.storemanagement.End.Bean.StockRecord.StockRecord_In;
import com.storemanagement.End.Bean.StockRecord.StockRecord_Out;
import com.storemanagement.End.Exception.DoubleException;
import com.storemanagement.End.Service.StockRecordService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StockRecordController {

    @FXML
    private TextField recordIdField;
    @FXML
    private TextField supplierIdField;
    @FXML
    private TextField productIdField;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField priceField;
    @FXML
    private TextField amountField;
    @FXML
    private ComboBox<String> capacityBox;
    @FXML
    private ComboBox<String> stateBox;
    @FXML
    private Label messageLabel;
    @FXML
    private TextField searchField;

    @FXML
    private TableView<StockRecord> recordTable;
    @FXML
    private TableColumn<StockRecord, String> colRecordId;
    @FXML
    private TableColumn<StockRecord, String> colSupplierId;
    @FXML
    private TableColumn<StockRecord, String> colProductId;
    @FXML
    private TableColumn<StockRecord, String> colDate;
    @FXML
    private TableColumn<StockRecord, String> colCapacity;
    @FXML
    private TableColumn<StockRecord, String> colPrice;
    @FXML
    private TableColumn<StockRecord, String> colAmount;
    @FXML
    private TableColumn<StockRecord, String> colState;

    private final ObservableList<StockRecord> records = FXCollections.observableArrayList();
    private final StockRecordService stockRecordService = new StockRecordService();

    @FXML
    private void initialize() {
        capacityBox.getItems().addAll("进货", "销售");
        capacityBox.setValue("进货");
        stateBox.getItems().addAll("未完成", "已完成");
        stateBox.setValue("未完成");
        datePicker.setValue(LocalDate.now());

        colRecordId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecordId()));
        colSupplierId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSupplierId()));
        colProductId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductId()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDate())));
        colCapacity.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecordCapacityDescription()));
        colPrice.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSinglePrice() == null ? "" : c.getValue().getSinglePrice().toPlainString()));
        colAmount.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAmount())));
        colState.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStateDescription()));

        try {
            records.addAll(stockRecordService.findAll());
        } catch (SQLException e) {
            showMessage("读取记录失败：" + e.getMessage(), true);
        }
        recordTable.setItems(records);

        recordTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
    }

    @FXML
    protected void onSaveClick() {
        StockRecord record = readForm();
        if (record == null) {
            return;
        }
        try {
            stockRecordService.create(record);
            records.add(record);
            DataRefresh.fireProductsChanged();
            showMessage("保存成功：" + record.getRecordId() + "（" + record.getRecordCapacityDescription() + "）", false);
            clearFields();
        } catch (IllegalStateException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            showMessage("保存到数据库失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onUpdateClick() {
        StockRecord selected = recordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("请先在表格中选择要更新的记录", true);
            return;
        }
        StockRecord updated = readForm();
        if (updated == null) {
            return;
        }
        try {
            stockRecordService.update(selected, updated);
            int index = records.indexOf(selected);
            records.set(index, updated);
            DataRefresh.fireProductsChanged();
            showMessage("更新成功：" + updated.getRecordId(), false);
            clearFields();
        } catch (IllegalStateException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            showMessage("更新数据库失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onDeleteClick() {
        StockRecord selected = recordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("请先在表格中选择要删除的记录", true);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "确定删除记录 " + selected.getRecordId() + " 吗？", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            stockRecordService.delete(selected);
            records.remove(selected);
            DataRefresh.fireProductsChanged();
            clearFields();
            showMessage("删除成功", false);
        } catch (IllegalStateException e) {
            showMessage(e.getMessage(), true);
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
            List<StockRecord> result = stockRecordService.search(textOf(searchField));
            recordTable.getSelectionModel().clearSelection();
            records.setAll(result);
            showMessage("查询到 " + result.size() + " 条记录", false);
        } catch (SQLException e) {
            showMessage("查询失败：" + e.getMessage(), true);
        }
    }

    @FXML
    protected void onResetSearchClick() {
        searchField.clear();
        try {
            recordTable.getSelectionModel().clearSelection();
            records.setAll(stockRecordService.findAll());
            showMessage("已显示全部记录", false);
        } catch (SQLException e) {
            showMessage("刷新记录失败：" + e.getMessage(), true);
        }
    }

    private StockRecord readForm() {
        String recordId = textOf(recordIdField);
        String supplierId = textOf(supplierIdField);
        String productId = textOf(productIdField);

        if (recordId.isEmpty() || supplierId.isEmpty() || productId.isEmpty()) {
            showMessage("记录ID、供应商ID、商品ID不能为空", true);
            return null;
        }
        if (datePicker.getValue() == null) {
            showMessage("请选择日期", true);
            return null;
        }

        BigDecimal singlePrice;
        double amount;
        try {
            singlePrice = new BigDecimal(textOf(priceField));
            amount = Double.parseDouble(textOf(amountField));
        } catch (NumberFormatException e) {
            showMessage("单价或数量不是合法数字", true);
            return null;
        }
        if (singlePrice.signum() <= 0 || amount <= 0) {
            showMessage("单价和数量必须大于 0", true);
            return null;
        }

        Date date = Date.valueOf(datePicker.getValue());
        try {
            return "进货".equals(capacityBox.getValue())
                    ? new StockRecord_In(supplierId, recordId, productId, date, singlePrice, amount, stateBox.getValue())
                    : new StockRecord_Out(supplierId, recordId, productId, date, singlePrice, amount, stateBox.getValue());
        } catch (DoubleException e) {
            showMessage("数量不合法：" + e.getMessage(), true);
            return null;
        }
    }

    private void fillForm(StockRecord record) {
        recordIdField.setText(record.getRecordId());
        supplierIdField.setText(record.getSupplierId());
        productIdField.setText(record.getProductId());
        datePicker.setValue(record.getDate().toLocalDate());
        priceField.setText(record.getSinglePrice().toPlainString());
        amountField.setText(String.valueOf(record.getAmount()));
        capacityBox.setValue(record.getRecordCapacityDescription());
        stateBox.setValue(record.getStateDescription());
        recordIdField.setDisable(true);
        showMessage("正在编辑 " + record.getRecordId() + "，修改后点“更新选中”", false);
    }

    private void clearFields() {
        recordIdField.setDisable(false);
        recordIdField.clear();
        supplierIdField.clear();
        productIdField.clear();
        priceField.clear();
        amountField.clear();
        datePicker.setValue(LocalDate.now());
        capacityBox.setValue("进货");
        stateBox.setValue("未完成");
        recordTable.getSelectionModel().clearSelection();
    }

    private String textOf(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.setStyle(error ? "-fx-text-fill: #c62828;" : "-fx-text-fill: #2e7d32;");
    }
}
