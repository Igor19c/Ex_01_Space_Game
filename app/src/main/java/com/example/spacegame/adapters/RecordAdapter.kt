package com.example.spacegame.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.spacegame.db.Record
import com.example.spacegame.databinding.RecordBinding
import com.example.spacegame.interfaces.RecordListener

class RecordAdapter(private val records: List<Record>) :
    RecyclerView.Adapter<RecordAdapter.RecordViewHolder>() {
    var recordListener: RecordListener? = null

    fun setListener(listener: RecordListener) {
        this.recordListener = listener
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val binding = RecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecordViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: RecordViewHolder,
        position: Int
    ) {
        val record = records[position]
        holder.binding.recordRank.text = (position + 1).toString()
        holder.binding.recordName.text = record.name
        holder.binding.recordScore.text = record.score.toString()
        holder.binding.recordDistance.text = record.odometer
    }

    override fun getItemCount(): Int = records.size

    private fun getItem(position: Int) = records[position]

    inner class RecordViewHolder(val binding: RecordBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    recordListener?.onRecordClick(getItem(position), position)
                }
            }
        }
    }
}