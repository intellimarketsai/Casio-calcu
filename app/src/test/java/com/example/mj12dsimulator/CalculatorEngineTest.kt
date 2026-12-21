package com.example.mj12dsimulator
import org.junit.Assert.assertEquals
import org.junit.Test
class CalculatorEngineTest {
 private fun calc(vararg keys:String):CalculatorEngine {
  val e=CalculatorEngine()
  keys.forEach { k -> when(k) {
   in "0".."9" -> e.digit(k); "." -> e.decimal(); "+" -> e.operator(Op.ADD); "-" -> e.operator(Op.SUB)
   "*" -> e.operator(Op.MUL); "/" -> e.operator(Op.DIV); "=" -> e.equals(); "%" -> e.percent()
  } }
  return e
 }
 @Test fun addition() { assertEquals("30",calc("1","0","+","2","0","=").display) }
 @Test fun subtraction() { assertEquals("75",calc("1","0","0","-","2","5","=").display) }
 @Test fun multiplication() { assertEquals("144",calc("1","2","*","1","2","=").display) }
 @Test fun division() { assertEquals("25",calc("1","0","0","/","4","=").display) }
 @Test fun decimalAddition() { assertEquals("13",calc("1","0",".","5","+","2",".","5","=").display) }
 @Test fun decimalMultiplication() { assertEquals("10.5",calc("5",".","2","5","*","2","=").display) }
 @Test fun divisionByThree() { assertEquals("33.3333333333",calc("1","0","0","/","3","=").display) }
 @Test fun memoryAddRecall() { val e=calc("4","2"); e.memoryAdd(); e.clearEntry(); e.memoryRecall(); assertEquals("42",e.display) }
 @Test fun grandTotal() { val e=calc("1","+","2","="); e.clearAll(); e.digit("4"); e.operator(Op.ADD); e.digit("5"); e.equals(); e.gt(); assertEquals("12",e.display) }
 @Test fun clearEntryKeepsGt() { val e=calc("1","+","2","="); e.clearEntry(); e.gt(); assertEquals("3",e.display) }
 @Test fun checkCorrectReplaysFollowingSteps() {
  val e=CalculatorEngine()
  e.digit("2"); e.digit("0"); e.operator(Op.ADD)
  e.digit("1"); e.digit("0"); e.operator(Op.SUB)
  e.digit("5"); e.equals()
  e.review(1); e.review(1); e.toggleCorrection()
  e.digit("1"); e.digit("5"); e.toggleCorrection()
  assertEquals("30",e.display)
 }
 @Test fun twelveDigitEntryLimit() { val e=CalculatorEngine(); repeat(13) { e.digit("9") }; assertEquals(12,e.display.length) }
}
