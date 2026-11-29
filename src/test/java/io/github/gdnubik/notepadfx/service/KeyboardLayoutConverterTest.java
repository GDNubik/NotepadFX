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

import org.junit.jupiter.api.Test;

class KeyboardLayoutConverterTest {

    @Test
    void convertsEnglishInputToRussianPreservingCase() {
        assertEquals("Привет, мир!", KeyboardLayoutConverter.convert("Ghbdtn? vbh!"));
        assertEquals("Привет, как дела?", KeyboardLayoutConverter.convert("Ghbdtn? rfr ltkf&"));
        assertEquals("Ёжик и Хлеб", KeyboardLayoutConverter.convert("~;br b {kt,"));
    }

    @Test
    void convertsRussianInputToEnglishPreservingPunctuationAndCase() {
        assertEquals("Ghbdtn/", KeyboardLayoutConverter.convert("Привет."));
        assertEquals("Ghbdtn? vbh!", KeyboardLayoutConverter.convert("Привет, мир!"));
        assertEquals("@Ntrcn@ #1$ ntrcn^ jr&", KeyboardLayoutConverter.convert("\"Текст\" №1; текст: ок?"));
        assertEquals("Ntcn|ghjdthrf", KeyboardLayoutConverter.convert("Тест/проверка"));
    }

    @Test
    void preservesForeignAlphabetInMixedSelection() {
        assertEquals("Ghbdtn? Java!", KeyboardLayoutConverter.convert("Привет, Java!"));
    }

    @Test
    void handlesEmptyAndNullStrings() {
        assertEquals("", KeyboardLayoutConverter.convert(""));
        assertEquals("", KeyboardLayoutConverter.convert(null));
    }

    @Test
    void handlesDigitsAndSpacesWithoutChanges() {
        assertEquals("12345 67890", KeyboardLayoutConverter.convert("12345 67890"));
    }
}
