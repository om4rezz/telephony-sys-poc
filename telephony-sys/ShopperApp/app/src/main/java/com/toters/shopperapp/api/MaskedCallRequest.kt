package com.toters.shopperapp.api

import com.google.gson.annotations.SerializedName

data class MaskedCallRequest(
    @SerializedName("customer_endpoint") val customerEndpoint: String,   // was shopper_endpoint
    @SerializedName("counterpart_endpoint") val counterpartEndpoint: String
)
