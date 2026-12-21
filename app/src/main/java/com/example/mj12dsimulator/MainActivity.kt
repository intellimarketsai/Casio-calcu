package com.example.mj12dsimulator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity:ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); setContent { CalculatorScreen() } }
}
private val keyGrey=Color(0xFF454B4D)
private val keyBlue=Color(0xFF315D78)
private val keyOrange=Color(0xFFB65B32)

@Composable fun CalculatorScreen() {
 val engine=remember { CalculatorEngine() }
 var display by remember { mutableStateOf("0") }
 var op by remember { mutableStateOf("") }
 var about by remember { mutableStateOf(false) }
 fun refresh() { display=if(engine.error) "E" else engine.display; op=engine.pending?.symbol ?: "" }
 fun tap(k:String) {
  when(k) {
   in "0".."9" -> engine.digit(k)
   "00" -> engine.digit("00")
   "." -> engine.decimal()
   "+","−","×","÷" -> engine.operator(when(k) { "+"->Op.ADD; "−"->Op.SUB; "×"->Op.MUL; else->Op.DIV })
   "=" -> engine.equals()
   "%" -> engine.percent()
   "AC" -> engine.clearAll()
   "C" -> if (engine.reviewIndex >= 0) engine.exitReview() else engine.clearEntry()
   "▶" -> engine.backspace()
   "+/−" -> engine.sign()
   "MC" -> engine.memoryClear()
   "MR" -> engine.memoryRecall()
   "M+" -> engine.memoryAdd()
   "M−" -> engine.memorySubtract()
   "GT" -> engine.gt()
   "▲" -> engine.review(-1)
   "▼" -> engine.review(1)
   "CORRECT" -> engine.toggleCorrection()
  }
  refresh()
 }
 MaterialTheme {
  Column(Modifier.fillMaxSize().background(Color(0xFFBFC2BC)).padding(horizontal=14.dp,vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
    Text("MJ-12D",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Color(0xFF343B3C))
    TextButton(onClick={about=true}) { Text("ABOUT") }
   }
   Spacer(Modifier.height(8.dp))
   Column(Modifier.fillMaxWidth().background(Color(0xFF343B36),RoundedCornerShape(10.dp)).border(4.dp,Color(0xFF777D72),RoundedCornerShape(10.dp)).padding(14.dp)) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
     Text(if (engine.correcting) "CRT" else if (engine.reviewIndex >= 0) "REV" else "12 DIGITS",color=Color(0xFFB5C5A0),fontSize=11.sp)
     Text(op,color=Color(0xFFB5C5A0),fontSize=13.sp)
    }
    Text(display,Modifier.fillMaxWidth().padding(top=12.dp),textAlign=TextAlign.End,color=Color(0xFFD8E3C7),fontSize=42.sp,fontFamily=FontFamily.Monospace,fontWeight=FontWeight.Medium,maxLines=1)
   }
   Spacer(Modifier.height(14.dp))
   val rows=listOf(
    listOf("MC","MR","M−","M+","GT"),
    listOf("AC","C","▶","+/−","÷"),
    listOf("7","8","9","CORRECT","×"),
    listOf("4","5","6","%","−"),
    listOf("1","2","3","▲","+"),
    listOf("0","00",".","▼","=")
   )
   rows.forEach { row ->
    Row(Modifier.fillMaxWidth().weight(1f),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
     row.forEach { k ->
      val color=when(k) { "AC","C","▶"->keyOrange; "÷","×","−","+","="->keyBlue; else->Color(0xFF777E7D) }
      Button(onClick={tap(k)},modifier=Modifier.weight(1f).fillMaxHeight().padding(vertical=3.dp),shape=RoundedCornerShape(8.dp),colors=ButtonDefaults.buttonColors(containerColor=color,contentColor=Color.White),contentPadding=PaddingValues(0.dp)) {
       Text(k,fontSize=if(k.length>2) 12.sp else 20.sp,fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center)
      }
     }
    }
   }
   Spacer(Modifier.height(6.dp))
   Text("UNOFFICIAL SIMULATOR • 12-DIGIT DISPLAY",fontSize=9.sp,color=Color.DarkGray)
  }
  if(about) AlertDialog(onDismissRequest={about=false},confirmButton={TextButton(onClick={about=false}) { Text("CLOSE") }},title={Text("About MJ-12D Simulator")},text={Text("Unofficial educational calculator simulator. Not affiliated with or endorsed by Casio.")})
 }
}
