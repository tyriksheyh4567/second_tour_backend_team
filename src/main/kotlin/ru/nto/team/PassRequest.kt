package ru.nto.team
import jakarta.persistence.*
import java.time.LocalDateTime
@Entity @Table(name = "pass_request")
class PassRequest(
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long = 0,
 @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "host_id", nullable = false) var host: Staff = Staff(),
 var fullName: String = "", var phone: String = "", var organization: String? = null, var purpose: String = "",
 var validFrom: LocalDateTime = LocalDateTime.MIN, var validTo: LocalDateTime = LocalDateTime.MIN,
 @Enumerated(EnumType.STRING) var status: RequestStatus = RequestStatus.PENDING, var comment: String? = null,
 var createdAt: LocalDateTime = LocalDateTime.MIN, var updatedAt: LocalDateTime = LocalDateTime.MIN
)
