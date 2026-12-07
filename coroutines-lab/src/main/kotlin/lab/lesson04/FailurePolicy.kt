package lab.lesson04

import lab.lesson02.ProfilePreview
import java.io.IOException

/** Оба поля обязательны. Начни запросы конкурентно и останови соседний при сбое. */
suspend fun loadStrictProfile(
    loadNickname: suspend () -> String,
    loadStyle: suspend () -> String
): ProfilePreview = TODO("Урок 4. Ошибка обязательного запроса")

/**
 * Запросы независимы. Если источник стиля выбрасывает [IOException], подставь defaultStyle.
 * Ошибки запроса имени, остальные ошибки стиля и отмена должны выйти из функции.
 */
suspend fun loadWithDefaultStyle(
    defaultStyle: String,
    loadNickname: suspend () -> String,
    loadStyle: suspend () -> String
): ProfilePreview = TODO("Урок 4. Отказ необязательного источника")
