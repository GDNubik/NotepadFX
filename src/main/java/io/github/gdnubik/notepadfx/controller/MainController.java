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

import io.github.gdnubik.notepadfx.model.LoadedDocument;
import io.github.gdnubik.notepadfx.service.KeyboardLayoutConverter;
import io.github.gdnubik.notepadfx.service.TextFileService;
import io.github.gdnubik.notepadfx.ui.DialogHelper;
import io.github.gdnubik.notepadfx.ui.DialogHelper.ExitDecision;
import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

/**
 * Контроллер главного окна текстового редактора.
 */
public class MainController {

    private static final String APP_TITLE = "NotepadFX";
    private static final String INFO_FXML_PATH = "/fxml/Info.fxml";
    private static final String ABOUT_ICON_PATH = "/images/about_icon.png";

    private final TextFileService fileService = new TextFileService();

    @FXML
    private TextArea textArea;

    @FXML
    private Label positionLabel;

    @FXML
    private Label charsetLabel;

    @FXML
    private MenuItem undoMenuItem;

    @FXML
    private MenuItem redoMenuItem;

    @FXML
    private Menu exitMenu;

    @FXML
    private MenuItem saveMenuItem;

    private Path currentPath;
    private Charset currentCharset = StandardCharsets.UTF_8;
    private boolean modified;
    private boolean updatingContent;

    @FXML
    private void initialize() {
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            if (!updatingContent) {
                modified = true;
            }
        });
        textArea.caretPositionProperty().addListener((obs, oldPos, newPos) ->
            updateCursorPosition(newPos.intValue())
        );

        undoMenuItem.disableProperty().bind(textArea.undoableProperty().not());
        redoMenuItem.disableProperty().bind(textArea.redoableProperty().not());
        undoMenuItem.setOnAction(e -> textArea.undo());
        redoMenuItem.setOnAction(e -> textArea.redo());

        saveMenuItem.setDisable(true);

        setupContextMenu();
        bindWindowCloseHandler();
    }

    @FXML
    private void saveFile(ActionEvent event) {
        saveCurrentFile();
    }

    @FXML
    private void saveFileAs(ActionEvent event) {
        chooseAndSaveFile();
    }

    @FXML
    private void openFile(ActionEvent event) {
        try {
            FileChooser fileChooser = createTextFileChooser();
            File selectedFile = fileChooser.showOpenDialog(getWindow());
            if (selectedFile == null) {
                return;
            }

            Path path = selectedFile.toPath();
            if (fileService.isLargeFile(path) && !DialogHelper.confirmLargeFileOpen(getWindow())) {
                return;
            }

            LoadedDocument document = fileService.load(path);
            applyLoadedDocument(document);
        } catch (Exception e) {
            DialogHelper.showError(getWindow(), e);
        }
    }

    @FXML
    private void handleExitMenuShown() {
        exitMenu.hide();
        Platform.runLater(this::handleExitRequest);
    }

    @FXML
    private void openInfoWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(MainController.class.getResource(INFO_FXML_PATH))
            );
            Parent root = loader.load();

            Stage infoStage = new Stage();
            infoStage.setTitle("О приложении");
            infoStage.getIcons().add(new Image(
                Objects.requireNonNull(MainController.class.getResource(ABOUT_ICON_PATH)).toExternalForm()
            ));
            infoStage.initModality(Modality.WINDOW_MODAL);
            infoStage.initOwner(getWindow());
            infoStage.setScene(new Scene(root));
            infoStage.setResizable(false);
            infoStage.show();
        } catch (Exception e) {
            DialogHelper.showError(getWindow(), e);
        }
    }

    private void setupContextMenu() {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem cut = new MenuItem("Вырезать");
        cut.setOnAction(e -> textArea.cut());

        MenuItem copy = new MenuItem("Копировать");
        copy.setOnAction(e -> textArea.copy());

        MenuItem paste = new MenuItem("Вставить");
        paste.setOnAction(e -> textArea.paste());

        MenuItem delete = new MenuItem("Удалить");
        delete.setOnAction(e -> textArea.deleteText(textArea.getSelection()));

        MenuItem selectAll = new MenuItem("Выделить всё");
        selectAll.setOnAction(e -> textArea.selectAll());

        MenuItem changeLayout = new MenuItem("Сменить раскладку");
        changeLayout.setOnAction(e -> changeLayout());

        contextMenu.getItems().addAll(
            cut,
            copy,
            paste,
            delete,
            selectAll,
            new SeparatorMenuItem(),
            changeLayout
        );

        textArea.setContextMenu(null);
        textArea.setOnContextMenuRequested(event -> {
            boolean hasSelection = textArea.getSelection().getLength() > 0;
            boolean hasText = textArea.getLength() > 0;
            boolean canEdit = textArea.isEditable();
            boolean allSelected = textArea.getSelection().getLength() == textArea.getLength();

            cut.setDisable(!hasSelection || !canEdit);
            copy.setDisable(!hasSelection);
            paste.setDisable(!canEdit);
            delete.setDisable(!hasSelection || !canEdit);
            selectAll.setDisable(!hasText || allSelected);
            changeLayout.setDisable(!hasSelection || !canEdit);

            contextMenu.show(textArea, event.getScreenX(), event.getScreenY());
            event.consume();
        });

        textArea.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
                    if (contextMenu.isShowing()) {
                        contextMenu.hide();
                    }
                });
            }
        });
    }

    private void bindWindowCloseHandler() {
        textArea.sceneProperty().addListener((obsScene, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            if (newScene.getWindow() != null) {
                newScene.getWindow().setOnCloseRequest(this::handleWindowClose);
                return;
            }
            newScene.windowProperty().addListener((obsWindow, oldWindow, newWindow) -> {
                if (newWindow != null) {
                    newWindow.setOnCloseRequest(this::handleWindowClose);
                }
            });
        });
    }

    private void handleWindowClose(WindowEvent event) {
        event.consume();
        handleExitRequest();
    }

    private void handleExitRequest() {
        if (!modified) {
            Platform.exit();
            return;
        }

        ExitDecision decision = DialogHelper.confirmExitSave(getWindow());
        if (decision == ExitDecision.CANCEL) {
            return;
        }
        if (decision == ExitDecision.DISCARD) {
            Platform.exit();
            return;
        }

        boolean saved = (currentPath != null) ? saveCurrentFile() : chooseAndSaveFile();
        if (saved) {
            Platform.exit();
        }
    }

    private boolean saveCurrentFile() {
        if (currentPath == null) {
            return false;
        }
        return saveToPath(currentPath);
    }

    private boolean chooseAndSaveFile() {
        try {
            FileChooser fileChooser = createTextFileChooser();
            if (currentPath != null) {
                Path parent = currentPath.getParent();
                if (parent != null && Files.isDirectory(parent)) {
                    fileChooser.setInitialDirectory(parent.toFile());
                }
                fileChooser.setInitialFileName(currentPath.getFileName().toString());
            }

            File selectedFile = fileChooser.showSaveDialog(getWindow());
            if (selectedFile == null) {
                return false;
            }
            return saveToPath(selectedFile.toPath());
        } catch (Exception e) {
            DialogHelper.showError(getWindow(), e);
            return false;
        }
    }

    private boolean saveToPath(Path targetPath) {
        try {
            Charset effectiveCharset = fileService.save(targetPath, textArea.getText(), currentCharset);
            currentPath = targetPath;
            currentCharset = effectiveCharset;
            modified = false;

            charsetLabel.setText(TextFileService.formatCharsetName(effectiveCharset));
            updateWindowTitle(targetPath);
            saveMenuItem.setDisable(false);
            return true;
        } catch (Exception e) {
            DialogHelper.showError(getWindow(), e);
            return false;
        }
    }

    private void applyLoadedDocument(LoadedDocument document) {
        updatingContent = true;
        try {
            textArea.setText(document.content());
        } finally {
            updatingContent = false;
        }

        currentPath = document.path();
        currentCharset = document.charset();
        modified = false;

        charsetLabel.setText(TextFileService.formatCharsetName(document.charset()));
        textArea.positionCaret(0);
        updateWindowTitle(document.path());
        saveMenuItem.setDisable(false);
    }

    private void updateCursorPosition(int caret) {
        ObservableList<CharSequence> paragraphs = textArea.getParagraphs();

        int line = 1;
        int charsCounted = 0;
        int column = 1;

        for (CharSequence paragraph : paragraphs) {
            int pLength = paragraph.length();
            if (caret <= charsCounted + pLength) {
                column = caret - charsCounted + 1;
                break;
            }
            charsCounted += pLength + 1;
            line++;
        }

        positionLabel.setText("Строка " + line + ", столбец " + column);
    }

    private void changeLayout() {
        String selectedText = textArea.getSelectedText();
        if (selectedText == null || selectedText.isEmpty()) {
            return;
        }
        String converted = KeyboardLayoutConverter.convert(selectedText);
        int start = textArea.getSelection().getStart();
        textArea.replaceSelection(converted);
        textArea.selectRange(start, start + converted.length());
    }

    private void updateWindowTitle(Path filePath) {
        if (getWindow() instanceof Stage stage) {
            stage.setTitle(filePath.getFileName() + " - " + APP_TITLE);
        }
    }

    private Window getWindow() {
        Scene scene = textArea.getScene();
        return scene != null ? scene.getWindow() : null;
    }

    private static FileChooser createTextFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt"),
            new FileChooser.ExtensionFilter("Все файлы", "*.*")
        );
        return fileChooser;
    }
}
