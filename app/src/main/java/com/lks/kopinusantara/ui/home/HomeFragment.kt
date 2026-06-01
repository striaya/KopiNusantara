package com.lks.kopinusantara.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.lks.kopinusantara.R
import com.lks.kopinusantara.data.local.AppDatabase
import com.lks.kopinusantara.data.local.CartEntity
import com.lks.kopinusantara.databinding.FragmentHomeBinding
import com.lks.kopinusantara.model.Category
import com.lks.kopinusantara.model.Product
import com.lks.kopinusantara.network.ApiClient
import com.lks.kopinusantara.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var productAdapter: ProductAdapter
    private lateinit var cartDao: com.lks.kopinusantara.data.local.CartDao

    private var allProducts: List<Product> = emptyList()
    private var selectedCategoryId: Int = -1 // -1 = All

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        cartDao = AppDatabase.getInstance(requireContext()).cartDao()

        setupGreeting()
        setupRecyclerViews()
        loadData()
    }

    private fun setupGreeting() {
        binding.tvUserName.text = sessionManager.getFullName().ifEmpty { "Pelanggan" }
    }

    private fun setupRecyclerViews() {
        // Category RecyclerView (Horizontal)
        categoryAdapter = CategoryAdapter { category ->
            selectedCategoryId = category?.id ?: -1
            filterProducts()
        }
        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }

        // Product RecyclerView (Grid 2 kolom)
        productAdapter = ProductAdapter { product ->
            addToCart(product)
        }
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
    }

    private fun loadData() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                // Load categories
                val catResponse = ApiClient.apiService.getCategories()
                if (catResponse.isSuccessful) {
                    val categories = catResponse.body()?.data ?: emptyList()
                    // Tambahkan "Semua" di posisi pertama
                    val allCategory = Category(id = -1, name = "Semua")
                    categoryAdapter.submitList(listOf(allCategory) + categories)
                }

                // Load products
                val prodResponse = ApiClient.apiService.getProducts()
                if (prodResponse.isSuccessful) {
                    allProducts = prodResponse.body()?.data ?: emptyList()
                    filterProducts()
                }

                showLoading(false)
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(requireContext(), "Gagal memuat data: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun filterProducts() {
        val filtered = if (selectedCategoryId == -1) {
            allProducts
        } else {
            allProducts.filter { it.categoryId == selectedCategoryId }
        }
        productAdapter.submitList(filtered)

        binding.layoutEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun addToCart(product: Product) {
        lifecycleScope.launch {
            val existing = cartDao.getCartItemByProductId(product.id)
            if (existing != null) {
                // Update quantity
                cartDao.insertOrUpdate(existing.copy(quantity = existing.quantity + 1))
            } else {
                // Insert baru
                cartDao.insertOrUpdate(
                    CartEntity(
                        productId = product.id,
                        name      = product.name,
                        price     = product.price,
                        quantity  = 1,
                        imageUrl  = product.imageUrl
                    )
                )
            }
            val formatted = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                .format(product.price)
            Toast.makeText(requireContext(), "${product.name} ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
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

// ── CATEGORY ADAPTER ─────────────────────────────────────────────────────────

class CategoryAdapter(
    private val onCategorySelected: (Category?) -> Unit
) : androidx.recyclerview.widget.RecyclerView.Adapter<CategoryAdapter.VH>() {

    private val items = mutableListOf<Category>()
    private var selectedPos = 0

    fun submitList(list: List<Category>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val chip = com.google.android.material.chip.Chip(parent.context).apply {
            isCheckable = true
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(8, 8, 8, 8) }
        }
        return VH(chip)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.chip.text = item.name
        holder.chip.isChecked = position == selectedPos
        holder.chip.setOnClickListener {
            val prev = selectedPos
            selectedPos = position
            notifyItemChanged(prev)
            notifyItemChanged(selectedPos)
            onCategorySelected(if (item.id == -1) null else item)
        }
    }

    override fun getItemCount() = items.size

    class VH(val chip: com.google.android.material.chip.Chip) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(chip)
}

// ── PRODUCT ADAPTER ───────────────────────────────────────────────────────────

class ProductAdapter(
    private val onAddToCart: (Product) -> Unit
) : androidx.recyclerview.widget.ListAdapter<Product,
        ProductAdapter.VH>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), onAddToCart)
    }

    class VH(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
        private val ivProduct   = view.findViewById<android.widget.ImageView>(R.id.ivProduct)
        private val tvName      = view.findViewById<android.widget.TextView>(R.id.tvProductName)
        private val tvPrice     = view.findViewById<android.widget.TextView>(R.id.tvProductPrice)
        private val btnAdd      = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddToCart)

        fun bind(product: Product, onAddToCart: (Product) -> Unit) {
            tvName.text  = product.name
            tvPrice.text = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(product.price)

            com.bumptech.glide.Glide.with(itemView.context)
                .load(product.imageUrl)
                .placeholder(R.drawable.ic_coffee_logo)
                .centerCrop()
                .into(ivProduct)

            btnAdd.setOnClickListener { onAddToCart(product) }
        }
    }
}

class ProductDiffCallback : androidx.recyclerview.widget.DiffUtil.ItemCallback<Product>() {
    override fun areItemsTheSame(old: Product, new: Product) = old.id == new.id
    override fun areContentsTheSame(old: Product, new: Product) = old == new
}
