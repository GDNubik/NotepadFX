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
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class NotepadFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            Application.setUserAgentStylesheet(new CupertinoDark().getUserAgentStylesheet());

            Parent root = FXMLLoader.load(NotepadFX.class.getResource("/fxml/Main.fxml"));
            Scene scene = new Scene(root);

            primaryStage.setTitle("NotepadFX");
            primaryStage.getIcons().add(new Image(NotepadFX.class.getResource("/images/notepadfx_icon.png").toExternalForm()));
            primaryStage.setScene(scene);

            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Error");
            alert.setContentText(e.toString());

            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}