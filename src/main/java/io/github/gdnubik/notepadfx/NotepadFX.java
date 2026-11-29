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

package io.github.gdnubik.notepadfx;

import atlantafx.base.theme.CupertinoDark;
import io.github.gdnubik.notepadfx.ui.DialogHelper;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Точка входа JavaFX-приложения NotepadFX.
 */
public class NotepadFX extends Application {

    private static final String MAIN_FXML_PATH = "/fxml/Main.fxml";
    private static final String APP_ICON_PATH = "/images/notepadfx_icon.png";

    @Override
    public void start(Stage primaryStage) {
        try {
            Application.setUserAgentStylesheet(new CupertinoDark().getUserAgentStylesheet());

            Parent root = FXMLLoader.load(
                Objects.requireNonNull(NotepadFX.class.getResource(MAIN_FXML_PATH))
            );
            Scene scene = new Scene(root);

            primaryStage.setTitle("NotepadFX");
            primaryStage.getIcons().add(new Image(
                Objects.requireNonNull(NotepadFX.class.getResource(APP_ICON_PATH)).toExternalForm()
            ));
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            DialogHelper.showError(primaryStage, e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}