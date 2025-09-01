import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.shahdelmaleka.app.Promotion

class PromotionsAdapter(private val promotions: List<Promotion>) : RecyclerView.Adapter<PromotionsAdapter.PromotionViewHolder>() {
    class PromotionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(android.R.id.text1)
        val descriptionTextView: TextView = itemView.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PromotionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return PromotionViewHolder(view)
    }

    override fun onBindViewHolder(holder: PromotionViewHolder, position: Int) {
        val promotion = promotions[position]
        holder.titleTextView.text = promotion.title
        holder.descriptionTextView.text = promotion.description
    }

    override fun getItemCount(): Int = promotions.size
}