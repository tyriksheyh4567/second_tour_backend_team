package ru.nto.team
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.*
@Service class RequestService(private val sr:StaffRepository,private val rr:PassRequestRepository,private val clock:Clock){
 private fun staff(c:String):Staff{validateCode(c);return sr.findByCode(c)?:throw ApiException(401,"Unauthorized")}
 private fun dto(r:PassRequest)=RequestDetailsDto(r.id,r.fullName,r.phone,r.organization,r.purpose,r.validFrom,r.validTo,r.status,r.comment,r.createdAt,r.updatedAt)
 fun list(c:String,status:String?):List<RequestListDto>{val s=staff(c);val q=if(status==null)rr.findAllByHostOrderByValidFromAscIdAsc(s)else{val x=try{RequestStatus.valueOf(status)}catch(_:Exception){throw ApiException(400,"Invalid status")};rr.findAllByHostAndStatusOrderByValidFromAscIdAsc(s,x)};return q.map{RequestListDto(it.id,it.fullName,it.validFrom,it.validTo,it.status)}}
 fun details(c:String,id:Long)=dto(rr.findByIdAndHost(id,staff(c))?:throw ApiException(404,"Request not found"))
 @Transactional fun create(c:String,b:CreateRequestBody):RequestDetailsDto{val s=staff(c);val now=LocalDateTime.now(clock);val v=RequestValidation.create(b,now);if(rr.findAllByHostAndPhoneAndStatusIn(s,v.phone,listOf(RequestStatus.PENDING,RequestStatus.APPROVED)).any{v.validFrom<it.validTo&&it.validFrom<v.validTo})throw ApiException(409,"Duplicate request");val t=now.withNano(0);return dto(rr.save(PassRequest(host=s,fullName=v.fullName,phone=v.phone,organization=v.organization,purpose=v.purpose,validFrom=v.validFrom,validTo=v.validTo,createdAt=t,updatedAt=t)))}
 @Transactional fun cancel(c:String,id:Long):RequestDetailsDto{val r=rr.findByIdAndHost(id,staff(c))?:throw ApiException(404,"Request not found");if(r.status!=RequestStatus.PENDING)throw ApiException(409,"Invalid status transition");r.status=RequestStatus.CANCELLED;r.updatedAt=LocalDateTime.now(clock).withNano(0);return dto(rr.save(r))}
 @Transactional fun decide(id:Long,b:DecisionBody):RequestDetailsDto{val r=rr.findById(id).orElseThrow{ApiException(404,"Request not found")};val s=b.status?.trim();if(s!="APPROVED"&&s!="REJECTED")throw ValidationException(mapOf("status" to "Invalid"));val c=b.comment?.trim();if(s=="REJECTED"&&(c==null||c.length !in 1..500))throw ValidationException(mapOf("comment" to "Invalid"));if(r.status!=RequestStatus.PENDING)throw ApiException(409,"Invalid status transition");r.status=RequestStatus.valueOf(s);r.comment=if(s=="REJECTED")c else null;r.updatedAt=LocalDateTime.now(clock).withNano(0);return dto(rr.save(r))}
}
