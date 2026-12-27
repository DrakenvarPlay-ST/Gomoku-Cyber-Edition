package com.example.game.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val cyan = Color(0xFF22D3EE)
private val violet = Color(0xFFB098FF)
private data class Mode(val title:String, val brief:String, val detail:String,
                        val players:String, val level:String, val target:Class<*>)

private val modes = listOf(
    Mode("SINGLE PLAYER","Испытывай свои тактики и повышай сложность по мере успехов.",
        "Собери пять X подряд. Сначала научись блокировать открытую четвёрку, затем попробуй создать две угрозы за один ход. Уровень меняется в Settings.",
        "Игрок и бот","По настройкам",MainActivity::class.java),
    Mode("AI ARENA","Запусти серию матчей между ботами и изучай их тактики.",
        "Следи за счётом серии. Поставь матч на паузу перед ответом бота и попробуй предсказать, будет он атаковать или защищаться.",
        "Два бота","Матчи ботов",ArenaActivity::class.java),
    Mode("AI SHOWCASE","Сравни тактику EXPERT и MEDIUM.",
        "Найди момент, когда один бот вынуждает другого защищаться. Следи за координатами ходов и оцени, можно ли было перехватить инициативу.",
        "Два бота","MEDIUM и EXPERT",ShowcaseActivity::class.java),
    Mode("MULTIPLAYER","Сыграй вдвоём на одном устройстве.",
        "Передавайте устройство после каждого хода. X начинает. Занятую клетку выбрать нельзя. Для победы соберите пять знаков по прямой.",
        "Два игрока","Без бота",MultiplayerActivity::class.java)
)

class GameHubActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme=darkColorScheme(primary=cyan, secondary=violet,
                background=Color(0xFF080B16),surface=Color(0xFF111D35))) {
                Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) { Hub() }
            }
        }
    }

    @Composable private fun Hub() {
        var mode by rememberSaveable { mutableIntStateOf(-1) }
        fun back() {
            when {
                mode>=0 -> mode=-1
                else -> finish()
            }
        }
        BackHandler { back() }
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(18.dp),
            verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("GOMOKU  /  CYBER EDITION",color=violet,letterSpacing=2.sp)
            Text("GAME HUB",color=cyan,fontWeight=FontWeight.Bold,fontSize=30.sp)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    mode>=0 -> {
                        val m=modes[mode]
                        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                            IconBoard(mode)
                            Text(m.title,color=cyan,fontSize=23.sp)
                            Text(m.players+" • "+m.level+" • 0 ₽")
                            Text(m.detail,lineHeight=24.sp)
                            Button(onClick={ startActivity(Intent(this@GameHubActivity,m.target)) },
                                modifier=Modifier.fillMaxWidth()) { Text("START GAME") }
                        }
                    }
                    else -> Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        modes.forEachIndexed { index,m ->
                            Card(onClick={mode=index},modifier=Modifier.fillMaxWidth(),
                                colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
                                Row(Modifier.padding(14.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                    IconBoard(index)
                                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                        Text(m.title,color=cyan,fontWeight=FontWeight.Bold)
                                        Text(m.brief)
                                        Text(m.players+" • 0 ₽",color=violet)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            OutlinedButton(onClick={back()},modifier=Modifier.fillMaxWidth()) {
                Text(if(mode<0) "BACK TO MENU" else "НАЗАД")
            }
        }
    }

    @Composable private fun IconBoard(index:Int) {
        Canvas(Modifier.size(54.dp)) {
            val u=size.minDimension/3
            for(i in 1..2) {
                drawLine(Color.Gray,Offset(i*u,0f),Offset(i*u,3*u))
                drawLine(Color.Gray,Offset(0f,i*u),Offset(3*u,i*u))
            }
            val pattern=listOf("X...O...X","X.O.O.X..","..X.X.O.O","XO..XO...")[index]
            pattern.forEachIndexed { i,ch ->
                val p=Offset((i%3+0.5f)*u,(i/3+0.5f)*u)
                val d=Offset(u*.27f,u*.27f)
                if(ch=='X') {
                    drawLine(cyan,p-d,p+d,2.dp.toPx())
                    drawLine(cyan,p-Offset(d.x,-d.y),p+Offset(d.x,-d.y),2.dp.toPx())
                }
                if(ch=='O') drawCircle(violet,u*.31f,p,style=Stroke(2.dp.toPx()))
            }
        }
    }

}
