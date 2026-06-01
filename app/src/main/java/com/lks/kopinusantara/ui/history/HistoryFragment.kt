package com.lks.kopinusantara.ui.history

import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lks.kopinusantara.R
import com.lks.kopinusantara.databinding.FragmentHistoryBinding
import com.lks.kopinusantara.model.OrderHistory
import com.lks.kopinusantara.network.ApiClient
import com.lks.kopinusantara.utils.SessionManager
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var sessionManager: SessionManager
    private var historyList: List<OrderHistory> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        loadHistory()

        binding.btnExportCsv.setOnClickListener {
            if (historyList.isEmpty()) {
                Toast.makeText(requireContext(), "Tidak ada data untuk diekspor", Toast.LENGTH_SHORT).show()
            } else {
                exportToCsv()
            }
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter()
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun loadHistory() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val userId   = sessionManager.getUserId()
                val response = ApiClient.apiService.getHistory(userId)
                showLoading(false)

                if (response.isSuccessful && response.body()?.success == true) {
                    historyList = response.body()?.data ?: emptyList()
                    historyAdapter.submitList(historyList)

                    val isEmpty = historyList.isEmpty()
                    binding.layoutEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    binding.rvHistory.visibility   = if (isEmpty) View.GONE  else View.VISIBLE
                }
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(requireContext(), "Gagal memuat riwayat: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun exportToCsv() {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName  = "riwayat_kopi_nusantara_$timestamp.csv"

            val csvContent = buildString {
                appendLine("No,Order Number,Tanggal,Status,Metode Pembayaran,Total Pembayaran")
                historyList.forEachIndexed { index, order ->
                    appendLine(
                        "${index + 1}," +
                        "\"${order.orderNumber}\"," +
                        "\"${order.date}\"," +
                        "\"${order.status}\"," +
                        "\"${order.paymentMethod}\"," +
                        "\"${order.totalPayment}\""
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ — gunakan MediaStore API
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = requireContext().contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    resolver.openOutputStream(it)?.use { stream ->
                        stream.write(csvContent.toByteArray())
                    }
                    Toast.makeText(
                        requireContext(),
                        "File berhasil disimpan di Downloads/$fileName",
                        Toast.LENGTH_LONG
                    ).show()
                } ?: throw Exception("Gagal membuat file")
            } else {
                // Android < 10 — tulis langsung ke external storage
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val file = File(downloadsDir, fileName)
                FileWriter(file).use { it.write(csvContent) }
                Toast.makeText(
                    requireContext(),
                    "File berhasil disimpan di Downloads/$fileName",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Gagal export CSV: ${e.localizedMessage}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// ── HISTORY ADAPTER ───────────────────────────────────────────────────────────

class HistoryAdapter : androidx.recyclerview.widget.ListAdapter<OrderHistory, HistoryAdapter.VH>(
    HistoryDiffCallback()
) {
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), currencyFormat)
    }

    class VH(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
        private val tvOrderNumber = view.findViewById<android.widget.TextView>(R.id.tvOrderNumber)
        private val tvDate = view.findViewById<android.widget.TextView>(R.id.tvDate)
        private val chipStatus =
            view.findViewById<com.google.android.material.chip.Chip>(R.id.tvStatus)
        private val tvPaymentMethod =
            view.findViewById<android.widget.TextView>(R.id.tvPaymentMethod)
        private val tvTotalPayment = view.findViewById<android.widget.TextView>(R.id.tvTotalPayment)

        fun bind(order: OrderHistory, fmt: NumberFormat) {
            tvOrderNumber.text = "# ${order.orderNumber}"
            tvDate.text = "📅 ${order.date}"
            tvPaymentMethod.text = "💳 ${order.paymentMethod}"
            tvTotalPayment.text = fmt.format(order.totalPayment)

            chipStatus.text = order.status
            when (order.status.lowercase()) {
                "completed", "selesai" -> {
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light)
                    chipStatus.setTextColor(android.graphics.Color.WHITE)
                }

                "pending" -> {
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light)
                    chipStatus.setTextColor(android.graphics.Color.BLACK)
                }

                else -> {
                    chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray)
                    chipStatus.setTextColor(android.graphics.Color.BLACK)
                }
            }
        }
    }

    class HistoryDiffCallback : androidx.recyclerview.widget.DiffUtil.ItemCallback<OrderHistory>() {
        override fun areItemsTheSame(old: OrderHistory, new: OrderHistory) =
            old.orderNumber == new.orderNumber

        override fun areContentsTheSame(old: OrderHistory, new: OrderHistory) = old == new
    }
}
