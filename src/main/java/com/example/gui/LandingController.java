package com.example.gui;

import javafx.fxml.FXML;

public class LandingController {

    @FXML
    private void onSearch() {
        SceneManager.showSearch();
    }

    @FXML
    private void onCharts() {
        SceneManager.showCharts();
    }
}
