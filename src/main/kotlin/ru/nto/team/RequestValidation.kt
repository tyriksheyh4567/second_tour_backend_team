package ru.nto.team
import java.time.LocalDateTime
import java.time.format.*
data class ValidatedCreate(val fullName:String,val phone:String,val organization:String?,val purpose:String,val validFrom:LocalDateTime,val validTo:LocalDateTime)
object RequestValidation{
 private val f=DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss").withResolverStyle(ResolverStyle.STRICT)
 fun create(b:CreateRequestBody,now:LocalDateTime):ValidatedCreate{val e=linkedMapOf<String,String>();val n=b.fullName?.trim();val p=b.phone?.trim();val o=b.organization?.trim()?.takeUnless{it.isEmpty()};val u=b.purpose?.trim();val x=parse(b.validFrom);val y=parse(b.validTo);if(n==null||n.length !in 5..150)e["fullName"]="Invalid";if(p==null||!Regex("^\\+7[0-9]{10}$").matches(p))e["phone"]="Invalid";if(o!=null&&o.length>150)e["organization"]="Invalid";if(u==null||u.length !in 5..200)e["purpose"]="Invalid";if(x==null)e["validFrom"]="Invalid" else if(x.isBefore(now))e["validFrom"]="Invalid";if(y==null)e["validTo"]="Invalid" else if(x!=null&&(y<=x||y.toLocalDate()!=x.toLocalDate()))e["validTo"]="Invalid";if(e.isNotEmpty())throw ValidationException(e);return ValidatedCreate(n!!,p!!,o,u!!,x!!,y!!)}
 fun parse(v:String?):LocalDateTime?=try{v?.let{LocalDateTime.parse(it.trim(),f)}}catch(_:Exception){null}
}
class ValidationException(val errors:Map<String,String>):RuntimeException()
