package io.github.raafiabir.acc.ui

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.raafiabir.acc.UiState

@Composable
fun UpdatesScreen(
    ui: UiState,
    onCheck: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
) {
    val c = Acc.colors
    val ctx = LocalContext.current
    SubScreen("Обновления", onBack) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Panel {
                ListRow("Версия", ui.version)
                Hairline()
                ListRow("Статус", statusText(ctx, ui)) {
                    SmallButton(
                        if (ui.checkingUpdate) "Проверка…" else "Проверить",
                        { if (!ui.checkingUpdate) onCheck() },
                        ghost = true,
                    )
                }
            }

            if (ui.updateVersion != null) {
                val download = ui.updateApk ?: ui.updatePage
                Panel(Modifier.padding(top = 12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("ACC ${ui.updateVersion}", style = AccType.title, color = c.ink)
                        if (ui.updateNotes.isNotBlank()) {
                            Text(
                                ui.updateNotes,
                                style = AccType.desc,
                                color = c.mute,
                                maxLines = 8,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (download != null) SmallButton("Скачать", { onOpen(download) })
                            if (ui.updatePage != null) SmallButton("Страница релиза", { onOpen(ui.updatePage) }, ghost = true)
                        }
                    }
                }
            }

            Panel(Modifier.padding(top = 12.dp)) {
                SwitchRow(
                    "Проверять автоматически",
                    "Примерно раз в сутки при наличии сети. Придёт уведомление.",
                    ui.updateCheck,
                    onToggle,
                )
            }
            Text(
                "Обращение идёт только к api.github.com. Сервер видит ваш IP-адрес и версию приложения, ничего больше. " +
                    "Обновления никогда не ставятся сами: кнопка «Скачать» открывает файл в браузере.",
                style = AccType.small,
                color = c.mute,
                modifier = Modifier.padding(top = 12.dp, start = 4.dp),
            )
        }
    }
}

private fun statusText(ctx: Context, ui: UiState): String {
    val ago = if (ui.lastUpdateCheck > 0) {
        DateUtils.getRelativeTimeSpanString(
            ui.lastUpdateCheck, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
        ).toString().lowercase()
    } else null
    return when {
        ui.checkingUpdate -> "Проверка…"
        ui.updateVersion != null -> "Доступна версия ${ui.updateVersion}"
        ui.updateError != null -> "Не удалось проверить: ${ui.updateError}"
        ago == null -> "Ещё не проверялось"
        else -> "Актуальная версия, проверка $ago"
    }
}
