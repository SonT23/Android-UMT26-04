package vn.edu.umt.tour.ui.auth

import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.umt.tour.data.Collections

internal fun hoSoTaiKhoan(uid: String) =
    FirebaseFirestore.getInstance().collection(Collections.NGUOI_DUNG).document(uid)
