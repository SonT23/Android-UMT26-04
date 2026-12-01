package vn.edu.umt.tour.model

import com.google.firebase.firestore.DocumentId

data class DiemDen(
    @DocumentId val id: String = "",
    val ten: String = "",
    val tinhThanh: String = "",
    val moTa: String = "",
    val viDo: Double = 0.0,
    val kinhDo: Double = 0.0,
    val anh: String = ""
)