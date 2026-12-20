package com.example.goweskuy.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ResponsePesan(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = ""
)

@Serializable
data class ValidationError(
    @SerialName("msg")
    val msg: String = ""
)

@Serializable
data class ErrorResponse(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String? = null,
    @SerialName("errors")
    val errors: List<ValidationError>? = null
)