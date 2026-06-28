import com.example.fyp.model.PenaltyModel


data class PendingPenaltyResponse(
    val total_pending_penalties: Int,
    val pending_penalties: List<PenaltyModel>
)