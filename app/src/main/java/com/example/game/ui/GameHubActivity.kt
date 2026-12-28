package com.example.game.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.game.labs.HubDb
import com.example.game.labs.HubWorker
import kotlinx.coroutines.*
import java.io.File

private val cyan = Color(0xFF22D3EE)
private val violet = Color(0xFFB098FF)

private data class Mode(
    val title: String,
    val brief: String,
    val detail: String,
    val players: String,
    val level: String,
    val target: Class<*>
)

private val modes = listOf(

    Mode(
        "SINGLE PLAYER",
        "Испытывай свои тактики и повышай сложность по мере успехов.",
        "Собери пять X подряд. Сначала научись блокировать открытую четвёрку, затем попробуй создать две угрозы за один ход. Уровень меняется в Settings.",
        "Игрок и бот",
        "По настройкам",
        MainActivity::class.java
    ),

    Mode(
        "AI ARENA",
        "Запусти серию матчей между ботами и изучай их тактики.",
        "Следи за счётом серии. Поставь матч на паузу перед ответом бота и попробуй предсказать, будет он атаковать или защищаться.",
        "Два бота",
        "Матчи ботов",
        ArenaActivity::class.java
    ),

    Mode(
        "AI SHOWCASE",
        "Сравни тактику EXPERT и MEDIUM.",
        "Найди момент, когда один бот вынуждает другого защищаться. Следи за координатами ходов и оцени, можно ли было перехватить инициативу.",
        "Два бота",
        "MEDIUM и EXPERT",
        ShowcaseActivity::class.java
    ),

    Mode(
        "MULTIPLAYER",
        "Сыграй вдвоём на одном устройстве.",
        "Передавайте устройство после каждого хода. X начинает. Занятую клетку выбрать нельзя. Для победы соберите пять знаков по прямой.",
        "Два игрока",
        "Без бота",
        MultiplayerActivity::class.java
    )
)

class GameHubActivity : ComponentActivity() {

    // Лабораторная №5 — база данных Room

    private val dao by lazy {
        HubDb.from(applicationContext)
    }

    private var rows by mutableStateOf<List<HubDb.Row>>(
        emptyList()
    )

    private var busy by mutableStateOf(false)

    private var message by mutableStateOf("")

    private var photoMessage by mutableStateOf("")

    private var photoBusy by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        dao.watch().observe(this) {
            rows = it.orEmpty()
        }

        setContent {

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = cyan,
                    secondary = violet,
                    background = Color(0xFF080B16),
                    surface = Color(0xFF111D35)
                )
            ) {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Hub()
                }
            }
        }
    }

    // Главное меню GAME HUB

    @Composable
    private fun Hub() {

        var mode by rememberSaveable {
            mutableIntStateOf(-1)
        }

        var online by rememberSaveable {
            mutableStateOf(false)
        }

        var selected by rememberSaveable {
            mutableLongStateOf(-1L)
        }

        fun back() {

            when {

                selected >= 0 -> selected = -1L

                online -> online = false

                mode >= 0 -> mode = -1

                else -> finish()
            }
        }

        BackHandler {
            back()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(18.dp),

            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = "GOMOKU  /  CYBER EDITION",
                color = violet,
                letterSpacing = 2.sp
            )

            Text(
                text = if (online) "PROJECTS" else "GAME HUB",
                color = cyan,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {

                when {

                    online -> {

                        Projects(selected) {

                            selected = it
                            photoMessage = ""
                        }
                    }

                    mode >= 0 -> {

                        val m = modes[mode]

                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState()),

                            verticalArrangement =
                                Arrangement.spacedBy(14.dp)
                        ) {

                            IconBoard(mode)

                            Text(
                                text = m.title,
                                color = cyan,
                                fontSize = 23.sp
                            )

                            Text(
                                text = m.players +
                                        " • " +
                                        m.level +
                                        " • 0 ₽"
                            )

                            Text(
                                text = m.detail,
                                lineHeight = 24.sp
                            )

                            Button(
                                onClick = {

                                    startActivity(
                                        Intent(
                                            this@GameHubActivity,
                                            m.target
                                        )
                                    )
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("START GAME")
                            }
                        }
                    }

                    else -> {

                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState()),

                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            modes.forEachIndexed { index, m ->

                                Card(
                                    onClick = {
                                        mode = index
                                    },

                                    modifier = Modifier.fillMaxWidth(),

                                    colors = CardDefaults.cardColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.surface
                                    )
                                ) {

                                    Row(
                                        modifier = Modifier.padding(14.dp),

                                        horizontalArrangement =
                                            Arrangement.spacedBy(12.dp)
                                    ) {

                                        IconBoard(index)

                                        Column(
                                            verticalArrangement =
                                                Arrangement.spacedBy(6.dp)
                                        ) {

                                            Text(
                                                text = m.title,
                                                color = cyan,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Text(
                                                text = m.brief
                                            )

                                            Text(
                                                text = m.players + " • 0 ₽",
                                                color = violet
                                            )
                                        }
                                    }
                                }
                            }

                            // Лабораторная №4 — переход к API

                            Button(
                                onClick = {
                                    online = true
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Text("Проекты Gomoku на GitHub")
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    back()
                },

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    if (mode < 0 && !online)
                        "BACK TO MENU"
                    else
                        "НАЗАД"
                )
            }
        }
    }

    // Миниатюры игровых режимов

    @Composable
    private fun IconBoard(index: Int) {

        Canvas(
            modifier = Modifier.size(54.dp)
        ) {

            val u = size.minDimension / 3

            for (i in 1..2) {

                drawLine(
                    Color.Gray,
                    Offset(i * u, 0f),
                    Offset(i * u, 3 * u)
                )

                drawLine(
                    Color.Gray,
                    Offset(0f, i * u),
                    Offset(3 * u, i * u)
                )
            }

            val pattern = listOf(
                "X...O...X",
                "X.O.O.X..",
                "..X.X.O.O",
                "XO..XO..."
            )[index]

            pattern.forEachIndexed { i, ch ->

                val p = Offset(
                    (i % 3 + 0.5f) * u,
                    (i / 3 + 0.5f) * u
                )

                val d = Offset(
                    u * 0.27f,
                    u * 0.27f
                )

                if (ch == 'X') {

                    drawLine(
                        cyan,
                        p - d,
                        p + d,
                        2.dp.toPx()
                    )

                    drawLine(
                        cyan,
                        p - Offset(d.x, -d.y),
                        p + Offset(d.x, -d.y),
                        2.dp.toPx()
                    )
                }

                if (ch == 'O') {

                    drawCircle(
                        violet,
                        u * 0.31f,
                        p,
                        style = Stroke(2.dp.toPx())
                    )
                }
            }
        }
    }

    // Каталог проектов GitHub

    @Composable
    private fun Projects(
        id: Long,
        select: (Long) -> Unit
    ) {

        val prefs = remember {
            getSharedPreferences(
                "hub-options",
                MODE_PRIVATE
            )
        }

        var enabled by remember {
            mutableStateOf(
                prefs.getBoolean("sync", false)
            )
        }

        var only by rememberSaveable {
            mutableStateOf(false)
        }

        var target by rememberSaveable {
            mutableLongStateOf(-1L)
        }

        // Лабораторная №6 — выбор фотографии

        val pick = rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null && target >= 0) {

                attach(target, uri)
            }
        }

        // Подробная информация о проекте

        if (id >= 0) {

            val row = rows.firstOrNull {
                it.project.id == id
            }

            if (row == null) {

                Text("Проект недоступен. Вернись к списку.")

                return
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = row.project.title ?: "Без названия",
                    color = cyan,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = row.project.info ?: "Без описания"
                )

                Text(
                    text = "Звёзды GitHub • " + row.project.stars,
                    color = violet
                )

                // Лабораторная №5 — избранное

                Button(
                    onClick = {

                        lifecycleScope.launch(Dispatchers.IO) {

                            dao.toggle(id)
                        }
                    },

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (row.favorite)
                            "Убрать из избранного"
                        else
                            "В избранное"
                    )
                }

                // Лабораторная №6 — прикрепление фото

                OutlinedButton(
                    enabled = !photoBusy,

                    onClick = {

                        target = id

                        pick.launch("image/*")
                    },

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (photoBusy)
                            "Сохранение…"
                        else
                            "Прикрепить фото позиции"
                    )
                }

                if (photoMessage.isNotEmpty()) {

                    Text(
                        text = photoMessage,
                        color = violet
                    )
                }

                row.photo?.let { path ->

                    key(path) {

                        val photo by produceState<android.graphics.Bitmap?>(
                            initialValue = null,
                            key1 = path
                        ) {

                            value = withContext(Dispatchers.IO) {

                                thumbnail(path)
                            }
                        }

                        photo?.let { bitmap ->

                            Image(
                                bitmap = bitmap.asImageBitmap(),

                                contentDescription = "Фото позиции",

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(205.dp)
                            )
                        }

                        TextButton(
                            onClick = {

                                lifecycleScope.launch(Dispatchers.IO) {

                                    dao.attach(id, null)?.let {

                                        File(it).delete()
                                    }
                                }
                            },

                            enabled = !photoBusy
                        ) {

                            Text("Удалить фото")
                        }
                    }
                }
            }

            return
        }

        // Автоматическая загрузка каталога

        LaunchedEffect(Unit) {

            if (rows.isEmpty() && !busy) {

                refresh()
            }
        }

        val visible = rows.filter {

            !only || it.favorite
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),

            verticalArrangement =
                Arrangement.spacedBy(9.dp)
        ) {

            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Button(
                            enabled = !busy,

                            onClick = {
                                refresh()
                            }
                        ) {

                            Text("Обновить")
                        }

                        TextButton(
                            onClick = {
                                only = !only
                            }
                        ) {

                            Text(
                                if (only)
                                    "Все проекты"
                                else
                                    "Избранное"
                            )
                        }
                    }

                    // Лабораторная №7 — WorkManager

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Фоновое обновление • 60 мин",

                            modifier = Modifier.weight(1f)
                        )

                        Switch(
                            checked = enabled,

                            onCheckedChange = { checked ->

                                HubWorker.schedule(
                                    applicationContext,
                                    checked
                                )

                                prefs.edit()
                                    .putBoolean("sync", checked)
                                    .apply()

                                enabled = checked
                            }
                        )
                    }

                    if (busy) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Загрузка проектов…",
                            color = cyan
                        )
                    }

                    if (message.isNotEmpty()) {

                        Text(
                            text = message,
                            color = violet
                        )
                    }

                    if (!busy && visible.isEmpty()) {

                        Text(
                            text = if (only)
                                "В избранном пока пусто"
                            else
                                "Список пуст"
                        )
                    }
                }
            }

            items(
                items = visible,
                key = { it.project.id }
            ) { row ->

                Card(
                    onClick = {

                        select(row.project.id)
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF111D35)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(14.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = row.project.title ?: "Без названия",

                            color = cyan,

                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "★ " +
                                    row.project.stars +
                                    (if (row.favorite)
                                        "  •  Избранное"
                                    else "") +
                                    (if (row.photo != null)
                                        "  •  Фото"
                                    else ""),

                            color = violet
                        )
                    }
                }
            }
        }
    }

    // Лабораторная №4 — загрузка данных из API

    private fun refresh() {

        if (busy) return

        busy = true

        message = ""

        lifecycleScope.launch {

            try {

                val count = withContext(Dispatchers.IO) {

                    HubWorker.refresh(applicationContext)
                }

                message = if (count == 0) {

                    "API вернул пустой список"

                } else {

                    "Получено проектов: $count"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                message =
                    "Ошибка загрузки. Проверь интернет. " +
                            e.message.orEmpty()

            } finally {

                busy = false
            }
        }
    }

    // Подготовка изображения для отображения

    private fun thumbnail(
        path: String
    ): android.graphics.Bitmap? {

        val options = BitmapFactory.Options().apply {

            inJustDecodeBounds = true

            inSampleSize = 1
        }

        BitmapFactory.decodeFile(path, options)

        if (options.outWidth <= 0 ||
            options.outHeight <= 0
        ) {
            return null
        }

        while (
            maxOf(
                options.outWidth,
                options.outHeight
            ) / options.inSampleSize > 1024
        ) {

            options.inSampleSize *= 2
        }

        options.inJustDecodeBounds = false

        return BitmapFactory.decodeFile(path, options)
    }

    // Лабораторная №6 — сохранение фотографии

    private fun attach(
        id: Long,
        uri: Uri
    ) {

        photoBusy = true

        photoMessage = ""

        lifecycleScope.launch {

            try {

                withContext(Dispatchers.IO) {

                    val file = File.createTempFile(
                        "board_",
                        ".img",
                        filesDir
                    )

                    val old = try {

                        requireNotNull(
                            contentResolver.openInputStream(uri)
                        ).use { input ->

                            file.outputStream().use { output ->

                                val buffer = ByteArray(8192)

                                var total = 0

                                while (true) {

                                    val count = input.read(buffer)

                                    if (count < 0) break

                                    total += count

                                    require(
                                        total <= 20 * 1024 * 1024
                                    )

                                    output.write(
                                        buffer,
                                        0,
                                        count
                                    )
                                }
                            }
                        }

                        requireNotNull(
                            thumbnail(file.path)
                        ).recycle()

                        dao.attach(
                            id,
                            file.path
                        )

                    } catch (e: Exception) {

                        file.delete()

                        throw e
                    }

                    old?.let {

                        File(it).delete()
                    }
                }

                photoMessage = "Фотография сохранена"

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                photoMessage =
                    "Выбери доступное изображение до 20 МБ."

            } finally {

                photoBusy = false
            }
        }
    }
}