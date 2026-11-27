package ru.nto.team
import org.springframework.stereotype.Service
@Service class StaffService(private val repo:StaffRepository){
 fun profile(code:String):ProfileDto { validateCode(code); return ProfileDto(repo.findByCode(code)?.fullName ?: throw ApiException(401,"Unauthorized")) }
}
fun validateCode(code:String){if(!Regex("^[A-Za-z0-9]{4}$").matches(code))throw ApiException(400,"Invalid code format")}
