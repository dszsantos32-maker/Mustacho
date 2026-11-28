package com.example.mustacho

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mustacho.databinding.ItemMonthHeaderBinding
import com.example.mustacho.databinding.ItemWeightEntryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface HistoryRow {
    data class MonthHeader(val title: String) : HistoryRow
    data class EntryItem(val entry: WeightEntry) : HistoryRow
}

class HistoryAdapter(
    private val onEntryLongClick: (WeightEntry) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val rows = mutableListOf<HistoryRow>()
    private val monthFormatter = SimpleDateFormat("yyyy - MMMM", Locale("es", "PE"))
    private val entryFormatter = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

    fun submitEntries(entries: List<WeightEntry>) {
        rows.clear()
        val grouped = entries.groupBy { monthFormatter.format(Date(it.timestampMillis)) }
        for ((monthTitle, monthEntries) in grouped) {
            rows.add(HistoryRow.MonthHeader(monthTitle))
            for (entry in monthEntries) {
                rows.add(HistoryRow.EntryItem(entry))
            }
        }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is HistoryRow.MonthHeader -> TYPE_HEADER
        is HistoryRow.EntryItem -> TYPE_ENTRY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            val binding = ItemMonthHeaderBinding.inflate(inflater, parent, false)
            HeaderViewHolder(binding)
        } else {
            val binding = ItemWeightEntryBinding.inflate(inflater, parent, false)
            EntryViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is HistoryRow.MonthHeader -> (holder as HeaderViewHolder).bind(row.title)
            is HistoryRow.EntryItem -> (holder as EntryViewHolder).bind(row.entry)
        }
    }

    override fun getItemCount(): Int = rows.size

    private class HeaderViewHolder(
        private val binding: ItemMonthHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(title: String) {
            binding.tvMonthHeader.text = title
        }
    }

    private inner class EntryViewHolder(
        private val binding: ItemWeightEntryBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(entry: WeightEntry) {
            binding.tvDateTime.text = entryFormatter.format(Date(entry.timestampMillis))
            binding.tvWeightKg.text = String.format(Locale.US, "%.2f kg", entry.weightKg)
            binding.root.setOnLongClickListener {
                onEntryLongClick(entry)
                true
            }
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ENTRY = 1
    }
}
