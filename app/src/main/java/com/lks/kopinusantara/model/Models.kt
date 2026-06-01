package com.lks.kopinusantara.model

import com.google.gson.annotations.SerializedName

// ── REQUEST MODELS ────────────────────────────────────────────────────────────

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class CheckoutRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("items") val items: List<CheckoutItem>
)

data class CheckoutItem(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("price") val price: Double
)

// ── RESPONSE MODELS ───────────────────────────────────────────────────────────

data class BaseResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

data class LoginResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: UserData?
)

data class UserData(
    @SerializedName("id") val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String
)

data class CategoriesResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<Category>
)

data class Category(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)

data class ProductsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<Product>
)

data class Product(
    @SerializedName("id") val id: Int,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Double,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("description") val description: String = ""
)

data class HistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<OrderHistory>
)

data class OrderHistory(
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("date") val date: String,
    @SerializedName("status") val status: String,
    @SerializedName("total_payment") val totalPayment: Double,
    @SerializedName("payment_method") val paymentMethod: String
)
