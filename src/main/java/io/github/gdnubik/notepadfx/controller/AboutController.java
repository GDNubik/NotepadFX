/*
 * Copyright (c) 2026 GDNubik (NubikGames)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.gdnubik.notepadfx.controller;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Контроллер окна «О приложении».
 */
public class AboutController {

    private static final String DEFAULT_VERSION = "1.1.0";

    @FXML
    private Label versionLabel;

    @FXML
    private void initialize() {
        versionLabel.setText("Версия " + loadAppVersion());
    }

    private String loadAppVersion() {
        try (InputStream stream = AboutController.class.getResourceAsStream("/application.properties")) {
            if (stream == null) {
                return DEFAULT_VERSION;
            }
            Properties properties = new Properties();
            properties.load(stream);
            String version = properties.getProperty("app.version");
            return (version == null || version.isBlank()) ? DEFAULT_VERSION : version.trim();
        } catch (IOException e) {
            return DEFAULT_VERSION;
        }
    }
}
