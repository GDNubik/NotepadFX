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

package io.github.gdnubik.notepadfx.ui;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/**
 * Фабрика диалоговых окон приложения.
 */
public final class DialogHelper {

    public enum ExitDecision {
        SAVE,
        DISCARD,
        CANCEL
    }

    private DialogHelper() {
    }

    /**
     * Показывает модальное окно с информацией об исключении.
     */
    public static void showError(Window owner, Throwable error) {
        error.printStackTrace();

        Alert alert = createAlert(owner, AlertType.ERROR, "Error", "Error");
        alert.setContentText(error.toString());
        alert.showAndWait();
    }

    /**
     * Запрашивает подтверждение на открытие файла, превышающего порог размера.
     */
    public static boolean confirmLargeFileOpen(Window owner) {
        Alert alert = createAlert(
            owner,
            AlertType.WARNING,
            "Файл слишком большой",
            "Файл слишком большой,\nвы точно хотите его открыть?"
        );
        alert.setContentText("Если вы откроете этот файл, программа может зависнуть");

        ButtonType yesButton = new ButtonType("Да", ButtonData.YES);
        ButtonType noButton = new ButtonType("Нет", ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.filter(button -> button == yesButton).isPresent();
    }

    /**
     * Запрашивает действие пользователя при выходе с несохранёнными изменениями.
     */
    public static ExitDecision confirmExitSave(Window owner) {
        Alert alert = createAlert(
            owner,
            AlertType.CONFIRMATION,
            "Сохранить файл?",
            "Сохранить файл перед выходом?"
        );

        ButtonType yesButton = new ButtonType("Да", ButtonData.YES);
        ButtonType noButton = new ButtonType("Нет", ButtonData.NO);
        ButtonType cancelButton = new ButtonType("Отмена", ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(yesButton, noButton, cancelButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty() || result.get() == cancelButton) {
            return ExitDecision.CANCEL;
        }
        return result.get() == yesButton ? ExitDecision.SAVE : ExitDecision.DISCARD;
    }

    private static Alert createAlert(Window owner, AlertType type, String title, String header) {
        Alert alert = new Alert(type);
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.setTitle(title);
        alert.setHeaderText(header);
        return alert;
    }
}
