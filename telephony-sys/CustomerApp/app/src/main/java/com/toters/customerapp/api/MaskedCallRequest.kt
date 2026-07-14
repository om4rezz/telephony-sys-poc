package com.toters.customerapp.api

import com.google.gson.annotations.SerializedName

data class MaskedCallRequest(
    @SerializedName("customer_endpoint") val customerEndpoint: String,
    @SerializedName("counterpart_endpoint") val counterpartEndpoint: String
)
