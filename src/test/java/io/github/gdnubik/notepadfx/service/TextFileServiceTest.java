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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gdnubik.notepadfx.model.LoadedDocument;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TextFileServiceTest {

    private final TextFileService service = new TextFileService();

    @TempDir
    Path tempDir;

    @Test
    void loadsAndSavesUtf8File() throws IOException {
        Path file = tempDir.resolve("utf8.txt");
        String text = "Привет, NotepadFX!\nВторая строка.";
        Files.writeString(file, text, StandardCharsets.UTF_8);

        LoadedDocument loaded = service.load(file);
        assertEquals(StandardCharsets.UTF_8, loaded.charset());
        assertEquals(text, loaded.content());

        Charset savedCharset = service.save(file, text + "\nТретья", loaded.charset());
        assertEquals(StandardCharsets.UTF_8, savedCharset);
        assertEquals(text + "\nТретья", Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void detectsAndPreservesWindows1251Charset() throws IOException {
        Charset cp1251 = Charset.forName("windows-1251");
        Path file = tempDir.resolve("cp1251.txt");
        String text = """
            Этот текстовый документ сохранён в кодировке Windows-1251 для проверки работы детектора.
            Определение кодировки должно корректно распознавать кириллицу в обычном тексте и
            сохранять изменения обратно в ту же кодировку без потери русских букв и знаков препинания.
            Дополнительная строка текста увеличивает объём статистики для надёжного распознавания
            кодировки библиотекой juniversalchardet на любых платформах и конфигурациях.
            """;
        Files.writeString(file, text, cp1251);

        LoadedDocument loaded = service.load(file);
        assertEquals(cp1251, loaded.charset());
        assertEquals(text, loaded.content());

        String updated = text + "Сохранено без смены кодировки.\n";
        Charset savedCharset = service.save(file, updated, loaded.charset());
        assertEquals(cp1251, savedCharset);
        assertEquals(updated, Files.readString(file, cp1251));
    }

    @Test
    void fallsBackToUtf8WhenPreferredCharsetCannotEncodeContent() throws IOException {
        Charset cp1251 = Charset.forName("windows-1251");
        Path file = tempDir.resolve("fallback.txt");
        String contentWithUnsupportedChars = "Текст и символ ✓";

        Charset savedCharset = service.save(file, contentWithUnsupportedChars, cp1251);
        assertEquals(StandardCharsets.UTF_8, savedCharset);
        assertEquals(contentWithUnsupportedChars, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void defaultsEmptyBytesToUtf8() {
        assertEquals(StandardCharsets.UTF_8, service.detectCharset(new byte[0]));
        assertEquals(StandardCharsets.UTF_8, service.detectCharset(null));
    }

    @Test
    void formatsCharsetNameConsistently() {
        assertEquals("Windows-1251", TextFileService.formatCharsetName(Charset.forName("windows-1251")));
        assertEquals("UTF-8", TextFileService.formatCharsetName(StandardCharsets.UTF_8));
    }

    @Test
    void checksLargeFileThreshold() throws IOException {
        long customLimit = 16L;
        Path atLimit = tempDir.resolve("limit.txt");
        Files.write(atLimit, new byte[16]);
        assertFalse(service.isLargeFile(atLimit, customLimit));

        Path overLimit = tempDir.resolve("over.txt");
        Files.write(overLimit, new byte[17]);
        assertTrue(service.isLargeFile(overLimit, customLimit));
        assertFalse(service.isLargeFile(overLimit));
    }
}
