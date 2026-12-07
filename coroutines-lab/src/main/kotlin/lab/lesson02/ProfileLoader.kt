package lab.lesson02

data class ProfilePreview(val nickname: String, val style: String)

/** Сначала получи имя, затем стиль. Объедини результаты в профиль. */
suspend fun loadSequentially(
    loadNickname: suspend () -> String,
    loadStyle: suspend () -> String
): ProfilePreview = TODO("Урок 2. Последовательные вызовы")

/** Запусти оба независимых запроса в области текущей операции и дождись обоих результатов. */
suspend fun loadConcurrently(
    loadNickname: suspend () -> String,
    loadStyle: suspend () -> String
): ProfilePreview = TODO("Урок 2. Конкурентные вызовы")
