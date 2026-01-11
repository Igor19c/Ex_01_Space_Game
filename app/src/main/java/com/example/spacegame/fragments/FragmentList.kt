package com.example.spacegame.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.spacegame.db.RecordManager
import com.example.spacegame.interfaces.RecordListener
import com.example.spacegame.adapters.RecordAdapter
import com.example.spacegame.databinding.FragmentListBinding

class FragmentList : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!
    private lateinit var listener: RecordListener

    fun setListener(listener: RecordListener) {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val list = binding.mainList
        list.layoutManager = LinearLayoutManager(requireContext())

        val records = RecordManager.getInstance().getTopRecords()
        val recordAdapter = RecordAdapter(records)

        if (::listener.isInitialized) {
            recordAdapter.setListener(listener)
        }
        list.adapter = recordAdapter

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}
