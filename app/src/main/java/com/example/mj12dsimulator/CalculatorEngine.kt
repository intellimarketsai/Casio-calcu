package com.example.mj12dsimulator
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class Op(val symbol: String) { ADD("+"), SUB("-"), MUL("×"), DIV("÷") }
data class CalcStep(val value: BigDecimal, val op: Op? = null, val isResult: Boolean = false)

class CalculatorEngine {
 private val mc = MathContext(24, RoundingMode.HALF_UP)
 var display = "0"; private set
 var error = false; private set
 var memory = BigDecimal.ZERO; private set
 var grandTotal = BigDecimal.ZERO; private set
 var pending: Op? = null; private set
 private var accumulator = BigDecimal.ZERO
 private var entering = false
 private var lastOperand: BigDecimal? = null
 private var lastOperator: Op? = null
 private var expression = mutableListOf<CalcStep>()
 val steps: List<CalcStep> get() = expression.toList()
 var reviewIndex = -1; private set
 var correcting = false; private set
 private var editStarted = false
 private var editField = 0
 private var justFinalized = false
 private var mrcArmed = false
 // A memory key stores the current display without committing the active expression.
 // The next digit starts a new entry while the pending operator remains intact.
 private var freshEntryAfterMemory = false
 private var markupBase: BigDecimal? = null
 private var markupProfit: BigDecimal? = null

 private fun shown(v: BigDecimal): String {
  if (v.compareTo(BigDecimal.ZERO) == 0) return "0"
  val rounded = v.round(MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()
  val s = rounded.toPlainString()
  if (s.count { it.isDigit() } > 12 || s.length > 16) { error = true; expression.clear(); return "E" }
  return s
 }
 private fun value() = try { BigDecimal(display) } catch (_: Exception) { BigDecimal.ZERO }

 fun digit(d: String) {
  justFinalized=false; mrcArmed=false
  if (freshEntryAfterMemory) { display="0"; entering=false; freshEntryAfterMemory=false }
  if (error) clearAll()
  if (!d.all { it.isDigit() } || d.length !in 1..2) return
  if (correcting) { if (editField==0) { display=if (!editStarted) d else (display+d).take(12); editStarted=true; entering=true }; return }
  if (!entering || display == "0") { display = d.trimStart('0').ifEmpty { "0" }; entering = true }
  else if (display.filter { it.isDigit() }.length < 12) display += d
 }
 fun decimal() { justFinalized=false; mrcArmed=false; if (error) clearAll(); if (freshEntryAfterMemory) { display="0"; entering=false; freshEntryAfterMemory=false }; if (correcting && editField!=0) return; if (correcting && !editStarted) { display="0."; editStarted=true; entering=true } else if (!entering) { display="0."; entering=true } else if (!display.contains('.')) display+="." }
 fun backspace() { freshEntryAfterMemory=false; mrcArmed=false; if (correcting && editField!=0) return; if (error) { clearEntry(); return }; if (entering) { display=display.dropLast(1).ifEmpty { "0" }; if (display=="-") display="0"; if (correcting) editStarted=true } }
 fun sign() { freshEntryAfterMemory=false; justFinalized=false; mrcArmed=false; if (correcting && editField!=0) return; if (!error && value().compareTo(BigDecimal.ZERO)!=0) { display=shown(value().negate()); if (correcting) editStarted=true } }
 fun clearEntry() {
  display="0"; entering=false; error=false; freshEntryAfterMemory=false; pending=null; accumulator=BigDecimal.ZERO; mrcArmed=false
  lastOperand=null; lastOperator=null; markupBase=null; markupProfit=null; justFinalized=false
  val lastCompleted=expression.indexOfLast { it.isResult }
  expression=expression.take(lastCompleted+1).toMutableList()
  reviewIndex=-1
  if (correcting) { correcting=false; editStarted=false; editField=0 }
 }
 fun clearAll() { display="0"; freshEntryAfterMemory=false; error=false; pending=null; accumulator=BigDecimal.ZERO; entering=false; lastOperand=null; lastOperator=null; markupBase=null; markupProfit=null; expression.clear(); reviewIndex=-1; correcting=false; editStarted=false; editField=0; justFinalized=false; mrcArmed=false }
 fun operator(op: Op) {
  freshEntryAfterMemory=false
  justFinalized=false; mrcArmed=false
  if (correcting) {
   if (reviewIndex in expression.indices && !expression[reviewIndex].isResult) { expression[reviewIndex]=expression[reviewIndex].copy(op=op); editStarted=true }
   return
  }
  if (error) return
  if (pending!=null && !entering) { pending=op; val last=expression.lastOrNull(); if(last!=null && !last.isResult) expression[expression.lastIndex]=last.copy(op=op); return }
  val v=value()
  if (pending!=null) accumulator=calculate(accumulator,v,pending!!) ?: return else accumulator=v
  pending=op
  display=shown(accumulator)
  entering=false
  lastOperand=null
  lastOperator=null
  addStep(CalcStep(v,op))
 }
 private fun calculate(a:BigDecimal,b:BigDecimal,op:Op):BigDecimal? = try {
  when(op) {
   Op.ADD -> a.add(b,mc)
   Op.SUB -> a.subtract(b,mc)
   Op.MUL -> a.multiply(b,mc)
   Op.DIV -> if(b.compareTo(BigDecimal.ZERO)==0) { error=true; display="E"; expression.clear(); null } else a.divide(b,mc)
  }
 } catch(_:ArithmeticException) { error=true; display="E"; expression.clear(); null }
 fun percent() {
  if (error || correcting) return
  freshEntryAfterMemory=false
  mrcArmed=false
  val x=value()
  val result=if (markupBase!=null) {
   val rate=x.divide(BigDecimal(100),mc)
   val denominator=BigDecimal.ONE.subtract(rate,mc)
   if (denominator.compareTo(BigDecimal.ZERO)==0) { error=true; display="E"; expression.clear(); correcting=false; return } else markupBase!!.divide(denominator,mc)
  } else when(pending) {
   Op.ADD -> accumulator.add(accumulator.multiply(x,mc).divide(BigDecimal(100),mc),mc)
   Op.SUB -> accumulator.subtract(accumulator.multiply(x,mc).divide(BigDecimal(100),mc),mc)
   Op.MUL -> accumulator.multiply(x,mc).divide(BigDecimal(100),mc)
   Op.DIV -> if (x.compareTo(BigDecimal.ZERO)==0) { error=true; display="E"; expression.clear(); return } else accumulator.multiply(BigDecimal(100),mc).divide(x,mc)
   null -> x.divide(BigDecimal(100),mc)
  }
  if (markupBase!=null) markupProfit=result.subtract(markupBase,mc)
  if (pending!=null) {
   lastOperand=x
   lastOperator=pending
  }
  display=shown(result)
  grandTotal=grandTotal.add(result,mc)
  addStep(CalcStep(result,isResult=true))
  pending=null
  accumulator=BigDecimal.ZERO
  entering=false
  justFinalized=true
 }
 fun equals() {
  freshEntryAfterMemory=false
  mrcArmed=false
  if (markupProfit!=null) { display=shown(markupProfit!!); grandTotal=grandTotal.add(markupProfit!!,mc); addStep(CalcStep(markupProfit!!,isResult=true)); markupProfit=null; markupBase=null; justFinalized=true; return }
  if (correcting) { finishCorrection(); return }
  if (error) return
  if (pending!=null) {
   val op=pending!!
   val rhs=if(entering) value() else accumulator
   val result=calculate(accumulator,rhs,op) ?: return
   lastOperand=rhs
   lastOperator=op
   display=shown(result)
   grandTotal=grandTotal.add(result,mc)
   if (entering) addStep(CalcStep(rhs))
   addStep(CalcStep(result,isResult=true))
   pending=null
   accumulator=BigDecimal.ZERO
   entering=false
   justFinalized=true
  } else if (justFinalized) {
   // On the physical model, a second consecutive equals clears GT memory.
   grandTotal=BigDecimal.ZERO
   justFinalized=false
  } else if(lastOperator!=null && lastOperand!=null) {
   val result=calculate(value(),lastOperand!!,lastOperator!!) ?: return
   display=shown(result)
   grandTotal=grandTotal.add(result,mc)
   addStep(CalcStep(result,isResult=true))
   justFinalized=true
  } else if (entering) {
   val result=value()
   display=shown(result)
   grandTotal=grandTotal.add(result,mc)
   addStep(CalcStep(result,isResult=true))
   entering=false
   justFinalized=true
  }
 }
 fun memoryClear() { memory=BigDecimal.ZERO; mrcArmed=false }
 fun memoryRecall() { display=shown(memory); entering=true; freshEntryAfterMemory=false; justFinalized=false; mrcArmed=false }
 fun memoryRecallOrClear() {
  freshEntryAfterMemory=false
  justFinalized=false
  if (mrcArmed) { memory=BigDecimal.ZERO; mrcArmed=false; display="0"; entering=false }
  else { display=shown(memory); entering=true; mrcArmed=true }
 }
 // M+ and M− operate on the number currently shown, not on an implicit
 // evaluation of the pending expression. They leave pending/accumulator,
 // display and calculation history untouched.
 private fun memoryOperand():BigDecimal? {
  if (error) return null
  freshEntryAfterMemory=true
  justFinalized=false
  return value()
 }
 fun memoryAdd() { val v=memoryOperand(); if(v!=null) memory=memory.add(v,mc); mrcArmed=false }
 fun memorySubtract() { val v=memoryOperand(); if(v!=null) memory=memory.subtract(v,mc); mrcArmed=false }
 fun gt() { freshEntryAfterMemory=false; display=shown(grandTotal); entering=false; justFinalized=false; mrcArmed=false }
 private fun sqrtDecimal(v:BigDecimal):BigDecimal {
  if (v.compareTo(BigDecimal.ZERO)==0) return BigDecimal.ZERO
  var guess=BigDecimal(Math.sqrt(v.toDouble()),mc)
  repeat(32) { guess=guess.add(v.divide(guess,mc),mc).divide(BigDecimal(2),mc) }
  return guess
 }
 fun squareRoot() { if (error || correcting) return; freshEntryAfterMemory=false; val v=value(); if(v.signum()<0) { error=true; display="E"; expression.clear(); return }; display=shown(sqrtDecimal(v)); entering=false; addStep(CalcStep(value(),isResult=true)); justFinalized=false; mrcArmed=false }
 fun markUp() { if(error || correcting) return; freshEntryAfterMemory=false; markupBase=value(); entering=false; mrcArmed=false; justFinalized=false }
 fun clearGrandTotal() { grandTotal=BigDecimal.ZERO }
 fun startAutoReview() { if (expression.lastOrNull()?.isResult == true) { reviewIndex=-1; review(1) } }
 fun review(direction:Int) {
  freshEntryAfterMemory=false
  mrcArmed=false
  if (correcting) { editField=1-editField; return }
  if (expression.isEmpty() || expression.lastOrNull()?.isResult != true) return
  reviewIndex=if(reviewIndex<0) { if(direction<0) expression.lastIndex else 0 } else (reviewIndex+direction).coerceIn(0,expression.lastIndex)
  display=shown(expression[reviewIndex].value)
 }
 fun exitReview() { if(correcting) finishCorrection(); reviewIndex=-1; expression.lastOrNull { it.isResult }?.let { display=shown(it.value) } }
 fun toggleCorrection() {
  mrcArmed=false
  if (!correcting) {
   if (reviewIndex !in expression.indices || expression[reviewIndex].isResult) return
   correcting=true; editStarted=false; editField=0; display=shown(expression[reviewIndex].value); entering=true
  } else finishCorrection()
 }
 private fun finishCorrection() {
  if (reviewIndex in expression.indices && !expression[reviewIndex].isResult) {
   if (editStarted && editField==0) {
    val edited=try { BigDecimal(display) } catch (_: Exception) { expression[reviewIndex].value }
    expression[reviewIndex]=expression[reviewIndex].copy(value=edited)
   }
   val start=(expression.subList(0,reviewIndex).indexOfLast { it.isResult }+1).coerceAtLeast(0)
   val end=(reviewIndex+1 until expression.size).firstOrNull { expression[it].isResult } ?: -1
   if (end>=0 && start<=reviewIndex) {
    var result=expression[start].value
    for (i in start until end) {
     val operation=expression[i].op ?: break
     if (i+1>=expression.size) break
     result=calculate(result,expression[i+1].value,operation) ?: run { expression.clear(); correcting=false; return }
    }
    expression[end]=expression[end].copy(value=result)
    display=shown(result)
   } else if (editStarted) display=shown(expression[reviewIndex].value)
  }
  correcting=false; editStarted=false; editField=0; entering=false
 }
 fun serializedRuntime():String = listOf(
  display, pending?.name ?: "", accumulator.toPlainString(), entering.toString(),
  lastOperand?.toPlainString() ?: "", lastOperator?.name ?: "", justFinalized.toString(),
  markupBase?.toPlainString() ?: "", markupProfit?.toPlainString() ?: "", error.toString(),
  freshEntryAfterMemory.toString()
 ).joinToString("|")
 fun serializedSteps():String = expression.joinToString(";") { "${it.value.toPlainString()},${it.op?.name ?: ""},${it.isResult}" }
 fun restorePersistentState(memoryValue:String, gtValue:String, historyValue:String, runtimeValue:String = "") {
  memory=try { BigDecimal(memoryValue) } catch (_:Exception) { BigDecimal.ZERO }
  grandTotal=try { BigDecimal(gtValue) } catch (_:Exception) { BigDecimal.ZERO }
  expression=historyValue.split(";").mapNotNull { line ->
   val parts=line.split(",")
   if(parts.size!=3) null else try {
    CalcStep(BigDecimal(parts[0]), parts[1].takeIf { it.isNotEmpty() }?.let { Op.valueOf(it) }, parts[2].toBoolean())
   } catch (_:Exception) { null }
  }.take(150).toMutableList()
  val state=runtimeValue.split("|")
  if (state.size==10 || state.size==11) {
   display=state[0]
   pending=state[1].takeIf { it.isNotEmpty() }?.let { try { Op.valueOf(it) } catch (_:Exception) { null } }
   accumulator=try { BigDecimal(state[2]) } catch (_:Exception) { BigDecimal.ZERO }
   entering=state[3].toBoolean()
   lastOperand=state[4].takeIf { it.isNotEmpty() }?.let { try { BigDecimal(it) } catch (_:Exception) { null } }
   lastOperator=state[5].takeIf { it.isNotEmpty() }?.let { try { Op.valueOf(it) } catch (_:Exception) { null } }
   justFinalized=state[6].toBoolean()
   markupBase=state[7].takeIf { it.isNotEmpty() }?.let { try { BigDecimal(it) } catch (_:Exception) { null } }
   markupProfit=state[8].takeIf { it.isNotEmpty() }?.let { try { BigDecimal(it) } catch (_:Exception) { null } }
   error=state[9].toBoolean()
   freshEntryAfterMemory=state.getOrNull(10)?.toBoolean() ?: false
  }
 }
 private fun addStep(step:CalcStep) { if(expression.size<150) expression.add(step) }
}
