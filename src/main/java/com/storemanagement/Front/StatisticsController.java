package com.storemanagement.Front;

import com.storemanagement.End.Dao.StatisticsDao;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatisticsController {

    @FXML
    private ComboBox<String> dimensionBox;
    @FXML
    private ComboBox<String> capacityBox;
    @FXML
    private PieChart pieChart;
    @FXML
    private Label messageLabel;

    private final StatisticsDao statisticsDao = new StatisticsDao();

    @FXML
    private void initialize() {
        dimensionBox.getItems().addAll("按商品品类", "按供应商");
        dimensionBox.setValue("按商品品类");
        capacityBox.getItems().addAll("全部", "进货", "销售");
        capacityBox.setValue("全部");
        refreshChart();
    }

    @FXML
    protected void onRefreshClick() {
        refreshChart();
    }

    private void refreshChart() {
        String capacity = "全部".equals(capacityBox.getValue()) ? null : capacityBox.getValue();
        boolean bySupplier = "按供应商".equals(dimensionBox.getValue());
        try {
            Map<String, BigDecimal> data = bySupplier
                    ? statisticsDao.sumBySupplier(capacity)
                    : statisticsDao.sumByCategory(capacity);

            List<PieChart.Data> chartData = new ArrayList<>();
            for (Map.Entry<String, BigDecimal> entry : data.entrySet()) {
                BigDecimal total = entry.getValue();
                if (total != null && total.signum() > 0) {
                    chartData.add(new PieChart.Data(
                            entry.getKey() + " ¥" + total.toPlainString(),
                            total.doubleValue()));
                }
            }
            pieChart.getData().setAll(chartData);
            pieChart.setTitle((bySupplier ? "各供应商" : "各品类")
                    + ("全部".equals(capacityBox.getValue()) ? "进销" : capacityBox.getValue())
                    + "金额占比");

            if (chartData.isEmpty()) {
                showMessage("暂无进销数据，先到“进销存记录”页面添加记录", true);
            } else {
                showMessage("共统计 " + chartData.size() + " 项", false);
            }
        } catch (SQLException e) {
            showMessage("统计失败：" + e.getMessage(), true);
        }
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.setStyle(error ? "-fx-text-fill: #c62828;" : "-fx-text-fill: #2e7d32;");
    }
}
