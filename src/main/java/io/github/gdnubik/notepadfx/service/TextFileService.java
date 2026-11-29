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

package io.github.gdnubik.notepadfx.service;

import io.github.gdnubik.notepadfx.model.LoadedDocument;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.mozilla.universalchardet.UniversalDetector;

/**
 * Сервис чтения, записи и определения кодировки текстовых файлов.
 */
public final class TextFileService {

    public static final long LARGE_FILE_THRESHOLD_BYTES = 1024L * 1024L;

    /**
     * Загружает текстовый файл, определяя его кодировку по содержимому.
     */
    public LoadedDocument load(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        Charset charset = detectCharset(bytes);
        String content = new String(bytes, charset);
        return new LoadedDocument(path, content, charset);
    }

    /**
     * Сохраняет текст в указанный файл, сохраняя исходную кодировку при возможности.
     * Если символы нельзя закодировать в предпочтительной кодировке, используется UTF-8.
     */
    public Charset save(Path path, String content, Charset preferredCharset) throws IOException {
        Charset effectiveCharset = resolveSaveCharset(content, preferredCharset);
        Files.writeString(path, content, effectiveCharset);
        return effectiveCharset;
    }

    /**
     * Определяет кодировку массива байтов с помощью UniversalDetector (по умолчанию UTF-8).
     */
    public Charset detectCharset(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return StandardCharsets.UTF_8;
        }

        UniversalDetector detector = new UniversalDetector(null);
        try {
            detector.handleData(bytes, 0, bytes.length);
            detector.dataEnd();
            return resolveCharset(detector.getDetectedCharset());
        } finally {
            detector.reset();
        }
    }

    /**
     * Выбирает итоговую кодировку для записи с проверкой кодируемости текста.
     */
    public Charset resolveSaveCharset(String content, Charset preferredCharset) {
        if (preferredCharset == null || StandardCharsets.UTF_8.equals(preferredCharset)) {
            return StandardCharsets.UTF_8;
        }
        if (preferredCharset.canEncode() && preferredCharset.newEncoder().canEncode(content)) {
            return preferredCharset;
        }
        return StandardCharsets.UTF_8;
    }

    /**
     * Проверяет, превышает ли файл порог предупреждения о размере.
     */
    public boolean isLargeFile(Path path) throws IOException {
        return isLargeFile(path, LARGE_FILE_THRESHOLD_BYTES);
    }

    /**
     * Проверяет, превышает ли файл указанный порог размера в байтах.
     */
    public boolean isLargeFile(Path path, long thresholdBytes) throws IOException {
        return Files.size(path) > thresholdBytes;
    }

    /**
     * Возвращает читаемое название кодировки для статусной строки.
     */
    public static String formatCharsetName(Charset charset) {
        if (charset == null) {
            return StandardCharsets.UTF_8.name();
        }
        String name = charset.name();
        if ("windows-1251".equalsIgnoreCase(name)) {
            return "Windows-1251";
        }
        return name;
    }

    private static Charset resolveCharset(String detectedName) {
        if (detectedName == null || detectedName.isBlank()) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(detectedName);
        } catch (IllegalCharsetNameException | UnsupportedCharsetException e) {
            return StandardCharsets.UTF_8;
        }
    }
}
