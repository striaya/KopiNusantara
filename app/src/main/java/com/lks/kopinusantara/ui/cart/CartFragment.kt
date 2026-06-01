package com.lks.kopinusantara.ui.cart

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.lks.kopinusantara.R
import com.lks.kopinusantara.data.local.AppDatabase
import com.lks.kopinusantara.data.local.CartDao
import com.lks.kopinusantara.data.local.CartEntity
import com.lks.kopinusantara.databinding.FragmentCartBinding
import com.lks.kopinusantara.model.CheckoutItem
import com.lks.kopinusantara.model.CheckoutRequest
import com.lks.kopinusantara.network.ApiClient
import com.lks.kopinusantara.utils.SessionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var cartDao: CartDao
    private lateinit var cartAdapter: CartAdapter
    private lateinit var sessionManager: SessionManager

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cartDao        = AppDatabase.getInstance(requireContext()).cartDao()
        sessionManager = SessionManager(requireContext())

        setupPaymentDropdown()
        setupRecyclerView()
        observeCart()
        setupCheckout()
    }

    private fun setupPaymentDropdown() {
        val methods = listOf("Cash", "QRIS")
        val adapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, methods)
        binding.actvPaymentMethod.setAdapter(adapter)
        binding.actvPaymentMethod.setText(methods[0], false)
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onQuantityChanged = { item, delta ->
                updateQuantity(item, delta)
            }
        )
        binding.rvCart.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cartAdapter
        }
    }

    private fun observeCart() {
        lifecycleScope.launch {
            cartDao.getAllCart().collectLatest { cartItems ->
                cartAdapter.submitList(cartItems)

                val isEmpty = cartItems.isEmpty()
                binding.layoutEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
                binding.rvCart.visibility      = if (isEmpty) View.GONE  else View.VISIBLE
                binding.cardSummary.visibility = if (isEmpty) View.GONE  else View.VISIBLE

                // Hitung total
                val total = cartItems.sumOf { it.price * it.quantity }
                binding.tvSubtotal.text   = currencyFormat.format(total)
                binding.tvGrandTotal.text = currencyFormat.format(total)
            }
        }
    }

    private fun updateQuantity(item: CartEntity, delta: Int) {
        lifecycleScope.launch {
            val newQty = item.quantity + delta
            if (newQty <= 0) {
                cartDao.delete(item)
            } else {
                cartDao.insertOrUpdate(item.copy(quantity = newQty))
            }
        }
    }

    private fun setupCheckout() {
        binding.btnCheckout.setOnClickListener {
            val cartItems = cartAdapter.currentList
            if (cartItems.isEmpty()) {
                Toast.makeText(requireContext(), "Keranjang masih kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            performCheckout(cartItems)
        }
    }

    private fun performCheckout(cartItems: List<CartEntity>) {
        binding.btnCheckout.isEnabled = false

        val paymentMethod = binding.actvPaymentMethod.text.toString()
        val checkoutItems = cartItems.map { CheckoutItem(it.productId, it.quantity, it.price) }
        val request = CheckoutRequest(
            userId        = sessionManager.getUserId(),
            paymentMethod = paymentMethod,
            items         = checkoutItems
        )

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.checkout(request)
                binding.btnCheckout.isEnabled = true

                if (response.isSuccessful && response.body()?.success == true) {
                    cartDao.clearCart()
                    showSuccessDialog()
                } else {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Checkout gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                binding.btnCheckout.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    "Error: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showSuccessDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Pesanan Berhasil!")
            .setMessage("Terima kasih! Pesanan Anda sedang diproses. Nikmati kopi terbaik Nusantara!")
            .setPositiveButton("Lihat Riwayat") { _, _ ->
                findNavController().navigate(R.id.historyFragment)
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// ── CART ADAPTER ──────────────────────────────────────────────────────────────

class CartAdapter(
    private val onQuantityChanged: (CartEntity, Int) -> Unit
) : androidx.recyclerview.widget.ListAdapter<CartEntity, CartAdapter.VH>(CartDiffCallback()) {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), currencyFormat, onQuantityChanged)
    }

    class VH(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
        private val ivProduct   = view.findViewById<android.widget.ImageView>(R.id.ivProduct)
        private val tvName      = view.findViewById<android.widget.TextView>(R.id.tvProductName)
        private val tvPrice     = view.findViewById<android.widget.TextView>(R.id.tvProductPrice)
        private val tvQuantity  = view.findViewById<android.widget.TextView>(R.id.tvQuantity)
        private val tvItemTotal = view.findViewById<android.widget.TextView>(R.id.tvItemTotal)
        private val btnMinus    = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnMinus)
        private val btnPlus     = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnPlus)

        fun bind(
            item: CartEntity,
            fmt: NumberFormat,
            onQtyChanged: (CartEntity, Int) -> Unit
        ) {
            tvName.text      = item.name
            tvPrice.text     = fmt.format(item.price)
            tvQuantity.text  = item.quantity.toString()
            tvItemTotal.text = fmt.format(item.price * item.quantity)

            com.bumptech.glide.Glide.with(itemView.context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_coffee_logo)
                .centerCrop()
                .into(ivProduct)

            btnMinus.setOnClickListener { onQtyChanged(item, -1) }
            btnPlus.setOnClickListener  { onQtyChanged(item, +1) }
        }
    }
}

class CartDiffCallback : androidx.recyclerview.widget.DiffUtil.ItemCallback<CartEntity>() {
    override fun areItemsTheSame(old: CartEntity, new: CartEntity) = old.productId == new.productId
    override fun areContentsTheSame(old: CartEntity, new: CartEntity) = old == new
}
