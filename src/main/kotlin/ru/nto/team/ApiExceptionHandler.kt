package ru.nto.team
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
class ApiException(val status:Int,message:String):RuntimeException(message)
@RestControllerAdvice class ApiExceptionHandler{
 @ExceptionHandler(ApiException::class) fun api(e:ApiException)=ResponseEntity.status(e.status).body(mapOf("error" to e.message!!))
 @ExceptionHandler(ValidationException::class) fun validation(e:ValidationException)=ResponseEntity.badRequest().body(mapOf("errors" to e.errors))
}
