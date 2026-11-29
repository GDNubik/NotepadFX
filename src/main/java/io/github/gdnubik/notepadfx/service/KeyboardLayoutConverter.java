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

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Конвертер текста между русской (ЙЦУКЕН) и английской (QWERTY) раскладками.
 */
public final class KeyboardLayoutConverter {

    private enum Direction {
        ENG_TO_RUS,
        RUS_TO_ENG
    }

    private static final Map<Character, Character> ENG_TO_RUS = new HashMap<>();
    private static final Map<Character, Character> RUS_TO_ENG = new HashMap<>();
    private static final Set<Character> ENG_HINT_SYMBOLS = Set.of(
        '[', ']', '{', '}', '\'', '<', '>', '`', '~', '@', '#', '$', '^', '&', '|'
    );

    static {
        registerPair('q', 'й');
        registerPair('w', 'ц');
        registerPair('e', 'у');
        registerPair('r', 'к');
        registerPair('t', 'е');
        registerPair('y', 'н');
        registerPair('u', 'г');
        registerPair('i', 'ш');
        registerPair('o', 'щ');
        registerPair('p', 'з');
        registerPair('a', 'ф');
        registerPair('s', 'ы');
        registerPair('d', 'в');
        registerPair('f', 'а');
        registerPair('g', 'п');
        registerPair('h', 'р');
        registerPair('j', 'о');
        registerPair('k', 'л');
        registerPair('l', 'д');
        registerPair('z', 'я');
        registerPair('x', 'ч');
        registerPair('c', 'с');
        registerPair('v', 'м');
        registerPair('b', 'и');
        registerPair('n', 'т');
        registerPair('m', 'ь');

        registerDirect('[', 'х');
        registerDirect('{', 'Х');
        registerDirect(']', 'ъ');
        registerDirect('}', 'Ъ');
        registerDirect(';', 'ж');
        registerDirect(':', 'Ж');
        registerDirect('\'', 'э');
        registerDirect('"', 'Э');
        registerDirect(',', 'б');
        registerDirect('<', 'Б');
        registerDirect('.', 'ю');
        registerDirect('>', 'Ю');
        registerDirect('`', 'ё');
        registerDirect('~', 'Ё');

        // Знаки препинания и сдвиговые символы, различающиеся по направлению перевода.
        ENG_TO_RUS.put('/', '.');
        ENG_TO_RUS.put('?', ',');
        ENG_TO_RUS.put('|', '/');
        ENG_TO_RUS.put('@', '"');
        ENG_TO_RUS.put('#', '№');
        ENG_TO_RUS.put('$', ';');
        ENG_TO_RUS.put('^', ':');
        ENG_TO_RUS.put('&', '?');

        RUS_TO_ENG.put('.', '/');
        RUS_TO_ENG.put(',', '?');
        RUS_TO_ENG.put('/', '|');
        RUS_TO_ENG.put('"', '@');
        RUS_TO_ENG.put('№', '#');
        RUS_TO_ENG.put(';', '$');
        RUS_TO_ENG.put(':', '^');
        RUS_TO_ENG.put('?', '&');
    }

    private KeyboardLayoutConverter() {
    }

    private static void registerPair(char engLower, char rusLower) {
        registerDirect(engLower, rusLower);
        registerDirect(Character.toUpperCase(engLower), Character.toUpperCase(rusLower));
    }

    private static void registerDirect(char eng, char rus) {
        ENG_TO_RUS.put(eng, rus);
        RUS_TO_ENG.put(rus, eng);
    }

    /**
     * Преобразует раскладку переданного текста, определяя направление по преобладающему алфавиту.
     */
    public static String convert(String text) {
        if (text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }

        Map<Character, Character> mapping = detectDirection(text) == Direction.RUS_TO_ENG
            ? RUS_TO_ENG
            : ENG_TO_RUS;

        StringBuilder result = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            result.append(mapping.getOrDefault(ch, ch));
        }
        return result.toString();
    }

    private static Direction detectDirection(String text) {
        int cyrillicScore = 0;
        int latinScore = 0;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (isCyrillicLetter(ch) || ch == '№') {
                cyrillicScore++;
            } else if (isLatinLetter(ch) || ENG_HINT_SYMBOLS.contains(ch)) {
                latinScore++;
            }
        }

        return cyrillicScore > latinScore ? Direction.RUS_TO_ENG : Direction.ENG_TO_RUS;
    }

    private static boolean isCyrillicLetter(char ch) {
        return Character.UnicodeBlock.of(ch) == Character.UnicodeBlock.CYRILLIC && Character.isLetter(ch);
    }

    private static boolean isLatinLetter(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }
}
