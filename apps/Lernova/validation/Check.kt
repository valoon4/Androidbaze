import com.lernova.app.domain.Progress
fun main() {
 val tests = linkedMapOf<String, () -> Boolean>(
 "empty" to { Progress(0,0).percent == null && !Progress(0,0).isComplete },
 "zero" to { Progress(0,4).percent == 0 },
 "full" to { Progress(4,4).percent == 100 && Progress(4,4).isComplete },
 "weighted" to { Progress.aggregate(listOf(Progress(5,5), Progress(1,10), Progress(3,5))).percent == 45 },
 "near full" to { Progress(999,1000).percent == 99 },
 "new step" to { Progress(4,5).percent == 80 },
 "invalid" to { runCatching { Progress(2,1) }.exceptionOrNull() is IllegalArgumentException },
 "negative" to { runCatching { Progress(0,-1) }.exceptionOrNull() is IllegalArgumentException },
 "empty aggregate" to { Progress.aggregate(emptyList()).percent == null },
 "overflow" to { runCatching { Progress.aggregate(listOf(Progress(0,Long.MAX_VALUE),Progress(0,1))) }.exceptionOrNull() is ArithmeticException },
 "half rounding" to { Progress(1,8).percent == 13 }
 )
 var failed=0
 tests.forEach { (name,test) -> val ok=test(); println("${if(ok) "PASS" else "FAIL"} $name"); if(!ok) failed++ }
 println("${tests.size-failed}/${tests.size} passed"); check(failed==0)
}
