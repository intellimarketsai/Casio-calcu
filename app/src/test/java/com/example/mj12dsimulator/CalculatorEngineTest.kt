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
 @Test fun memoryKeysUseDisplayedOperandWithoutFinalizingPendingCalculation() {
  val e=CalculatorEngine()
  e.digit("8"); e.operator(Op.MUL); e.digit("9"); e.memoryAdd()
  assertEquals("9",e.display)
  assertEquals("9",e.memory.toPlainString())
  assertEquals(Op.MUL,e.pending)
  assertEquals(1,e.steps.size)
  e.equals()
  assertEquals("72",e.display)
  assertEquals("9",e.memory.toPlainString())
 }
 @Test fun memorySequenceAAddsDisplayedValues() {
  val e=CalculatorEngine()
  e.digit("1"); e.digit("2"); e.digit("5"); e.memoryAdd()
  e.digit("7"); e.digit("5"); e.memoryAdd()
  e.digit("5"); e.digit("0"); e.memoryAdd()
  e.memoryRecallOrClear()
  assertEquals("250",e.display)
  assertEquals("250",e.memory.toPlainString())
 }
 @Test fun memorySequenceBSubtractsDisplayedValue() {
  val e=CalculatorEngine()
  e.digit("2"); e.digit("5"); e.digit("0"); e.memoryAdd()
  e.digit("5"); e.digit("0"); e.memorySubtract()
  e.memoryRecallOrClear()
  assertEquals("200",e.display)
  assertEquals("200",e.memory.toPlainString())
 }
 @Test fun memorySequenceCAcDoesNotClearIndependentMemory() {
  val e=CalculatorEngine()
  e.digit("1"); e.digit("2"); e.digit("5"); e.memoryAdd()
  e.clearAll()
  e.memoryRecallOrClear()
  assertEquals("125",e.display)
  assertEquals("125",e.memory.toPlainString())
 }
 @Test fun memorySequenceDCalculationAndGrandTotalDoNotChangeMemory() {
  val e=CalculatorEngine()
  e.digit("5"); e.digit("0"); e.digit("0"); e.memoryAdd()
  e.clearAll()
  e.digit("1"); e.digit("0"); e.digit("0"); e.operator(Op.ADD)
  e.digit("5"); e.digit("0"); e.equals()
  assertEquals("150",e.display)
  assertEquals("500",e.memory.toPlainString())
  assertEquals("150",e.grandTotal.toPlainString())
  e.memoryRecallOrClear()
  assertEquals("500",e.display)
  assertEquals("500",e.memory.toPlainString())
  assertEquals("150",e.grandTotal.toPlainString())
 }
 @Test fun memoryEntryBoundaryPersistsAcrossRestart() {
  val original=CalculatorEngine()
  original.digit("1"); original.digit("2"); original.digit("5"); original.memoryAdd()
  val restored=CalculatorEngine()
  restored.restorePersistentState(original.memory.toPlainString(), original.grandTotal.toPlainString(), original.serializedSteps(), original.serializedRuntime())
  restored.digit("7")
  assertEquals("7",restored.display)
  assertEquals("125",restored.memory.toPlainString())
 }
 @Test fun memoryOperationPreservesInProgressCalculationAcrossNextEntry() {
  val e=CalculatorEngine()
  e.digit("1"); e.digit("0"); e.operator(Op.ADD); e.digit("5")
  e.memoryAdd()
  assertEquals("5",e.memory.toPlainString())
  assertEquals(Op.ADD,e.pending)
  e.digit("2"); e.digit("0"); e.equals()
  assertEquals("30",e.display)
 }
 @Test fun manualGrandTotalExample() {
  val e=CalculatorEngine()
  e.digit("5"); e.operator(Op.MUL); e.digit("6"); e.equals()
  e.digit("2"); e.operator(Op.MUL); e.digit("8"); e.equals()
  e.gt(); assertEquals("46",e.display)
 }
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
 @Test fun percentageAdditionFinalizes() { assertEquals("110",calc("1","0","0","+","1","0","%").display) }
 @Test fun percentageSubtractionFinalizes() { assertEquals("90",calc("1","0","0","-","1","0","%").display) }
 @Test fun percentageMultiplicationFinalizes() { assertEquals("10",calc("1","0","0","*","1","0","%").display) }
 @Test fun percentageDivisionFinalizes() { assertEquals("1000",calc("1","0","0","/","1","0","%").display) }
 @Test fun manualPercentDivisionExample() { assertEquals("50",calc("3","0","/","6","0","%").display) }
 @Test fun manualPercentMultiplicationExample() { assertEquals("5",calc("1","0","0","*","5","%").display) }
 @Test fun markupPriceAndProfit() {
  val e=CalculatorEngine(); e.digit("8"); e.digit("0"); e.digit("0"); e.markUp()
  e.digit("2"); e.digit("0"); e.percent(); assertEquals("1000",e.display)
  e.equals(); assertEquals("200",e.display)
 }
 @Test fun manualMarkupExample() {
  val e=CalculatorEngine(); e.digit("4"); e.digit("8"); e.digit("0"); e.markUp()
  e.digit("2"); e.digit("5"); e.percent(); assertEquals("640",e.display)
  e.equals(); assertEquals("160",e.display)
 }
 @Test fun squareRoot() { val e=calc("8","1"); e.squareRoot(); assertEquals("9",e.display) }
 @Test fun manualIndependentMemorySequence() {
  val e=CalculatorEngine()
  e.digit("8"); e.operator(Op.MUL); e.digit("9"); e.equals(); e.memoryAdd()
  e.digit("5"); e.operator(Op.MUL); e.digit("6"); e.equals(); e.memorySubtract()
  e.digit("2"); e.operator(Op.MUL); e.digit("3"); e.equals(); e.memoryAdd()
  e.memoryRecallOrClear(); assertEquals("48",e.display)
 }
 @Test fun memoryRecallClearToggle() {
  val e=calc("4","2"); e.memoryAdd(); e.memoryRecallOrClear()
  assertEquals("42",e.display); e.memoryRecallOrClear(); assertEquals("0",e.display)
 }
 @Test fun clearEntryCancelsPendingOperation() { val e=calc("2","+","3"); e.clearEntry(); e.digit("4"); e.equals(); assertEquals("4",e.display); e.gt(); assertEquals("4",e.display) }
 @Test fun consecutiveEqualsClearsGrandTotal() {
  val e=calc("1","+","2","="); e.equals(); e.gt(); assertEquals("0",e.display)
 }
 @Test fun repeatedEqualsWithNewOperand() { assertEquals("-4",calc("7","-","6","=","2","=").display) }
 @Test fun operatorReplacement() { assertEquals("10",calc("5","+","*","2","=").display) }
 @Test fun divisionByZeroShowsError() { val e=calc("5","/","0","="); assertEquals(true,e.error); assertEquals("E",e.display) }
 @Test fun overflowShowsError() { val e=calc("9","9","9","9","9","9","9","9","9","9","9","9","+","1","="); assertEquals(true,e.error); assertEquals("E",e.display) }
 @Test fun historyNeverExceeds150Steps() {
  val e=CalculatorEngine()
  repeat(100) { e.digit("1"); e.operator(Op.ADD); e.digit("1"); e.equals() }
  assertEquals(150,e.steps.size)
 }
 @Test fun checkCorrectCanChangeOperator() {
  val e=calc("2","0","+","1","0","-","5","=")
  e.review(1); e.toggleCorrection(); e.review(1); e.operator(Op.MUL); e.toggleCorrection()
  assertEquals("195",e.display)
 }
 @Test fun correctionRecalculatesOnlySelectedCalculation() {
  val e=CalculatorEngine()
  e.digit("2"); e.digit("0"); e.operator(Op.ADD); e.digit("1"); e.digit("0"); e.equals()
  e.digit("4"); e.operator(Op.ADD); e.digit("5"); e.equals()
  repeat(4) { e.review(1) }; e.toggleCorrection(); e.digit("6"); e.toggleCorrection()
  assertEquals("11",e.display)
 }
 @Test fun memoryGrandTotalAndReviewHistoryRestore() {
  val original=calc("1","+","2","=")
  original.memoryAdd()
  val restored=CalculatorEngine()
  restored.restorePersistentState(original.memory.toPlainString(), original.grandTotal.toPlainString(), original.serializedSteps())
  assertEquals("3",restored.memory.toPlainString())
  assertEquals("3",restored.grandTotal.toPlainString())
  assertEquals(original.steps.size,restored.steps.size)
 }
 @Test fun inProgressCalculationRestoresAfterRestart() {
  val original=CalculatorEngine()
  original.digit("1"); original.digit("0"); original.operator(Op.ADD); original.digit("2")
  val restored=CalculatorEngine()
  restored.restorePersistentState(original.memory.toPlainString(), original.grandTotal.toPlainString(), original.serializedSteps(), original.serializedRuntime())
  restored.digit("0"); restored.equals()
  assertEquals("30",restored.display)
 }
 @Test fun reviewStartsAtFirstAndLastStep() {
  val e=calc("2","+","3","=")
  e.review(1); assertEquals(0,e.reviewIndex)
  e.exitReview(); e.review(-1); assertEquals(e.steps.lastIndex,e.reviewIndex)
 }
 @Test fun sequentialLeftToRightCalculation() { assertEquals("11.4",calc("6","/","3","*","5","+","2",".","4","-","1","=").display) }
 @Test fun leadingZerosAreSuppressed() { val e=calc("0","0","7"); assertEquals("7",e.display) }
 @Test fun duplicateDecimalPointIsIgnored() { assertEquals("1.23",calc("1",".","2",".","3").display) }
 @Test fun signChangeProducesNegativeValue() { val e=calc("5"); e.sign(); assertEquals("-5",e.display) }
 @Test fun shiftBackspaceDeletesLastDigit() { assertEquals("12",calc("1","2","3").apply { backspace() }.display) }
 @Test fun negativeSquareRootShowsError() { val e=calc("9"); e.sign(); e.squareRoot(); assertEquals("E",e.display) }
 @Test fun percentageDivisionByZeroShowsError() { val e=calc("1","0","0","/","0","%"); assertEquals("E",e.display) }
 @Test fun digitEntryRecoversFromError() { val e=calc("5","/","0","="); e.digit("3"); assertEquals("3",e.display); assertEquals(false,e.error) }
 @Test fun twelveDigitEntryLimit() { val e=CalculatorEngine(); repeat(13) { e.digit("9") }; assertEquals(12,e.display.length) }
}
