package com.picrout.app.ui.routines

import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

private val displayFormat=DateTimeFormatter.ofPattern("h:mm a",Locale.US)
private val bogota=ZoneId.of("America/Bogota")
fun displayTime(value:String):String=LocalTime.parse(value).format(displayFormat)
fun time24(text:String,period:String):String? {
 val match=Regex("(1[0-2]|0?[1-9]):([0-5][0-9])").matchEntire(text)?:return null
 if(period !in listOf("AM","PM"))return null
 val h=match.groupValues[1].toInt()%12+if(period=="PM")12 else 0
 return LocalTime.of(h,match.groupValues[2].toInt()).format(DateTimeFormatter.ofPattern("HH:mm",Locale.US))
}
fun nextStart(days:List<Int>,time:String,now:Instant):ZonedDateTime? {
 val local=now.atZone(bogota)
 return (0L..7L).map{local.toLocalDate().plusDays(it)}.filter{it.dayOfWeek.value in days}
  .map{it.atTime(LocalTime.parse(time)).atZone(bogota)}.firstOrNull{!it.toInstant().isBefore(now)}
}
fun nextLabel(days:List<Int>,time:String,now:Instant):String?=nextStart(days,time,now)?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' h:mm a",Locale.US))
