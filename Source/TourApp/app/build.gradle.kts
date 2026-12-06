plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    // Đọc app/google-services.json (cấu hình project Firebase, không phải mật khẩu)
    alias(libs.plugins.google.services)
}

android {
    namespace = "vn.edu.umt.tour"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "vn.edu.umt.tour"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // Giao diện: Fragment, danh sách, kéo để làm mới
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.swiperefreshlayout)

    // ViewModel và coroutine gắn với vòng đời
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.kotlinx.coroutines.android)

    // Firebase: đăng nhập (Authentication) và dữ liệu (Firestore). BoM chọn phiên bản cho từng thư viện.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

    // Cơ sở dữ liệu trên máy
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Chạy nền (nhắc lịch, theo dõi đơn)
    implementation(libs.androidx.work.runtime.ktx)

    // Tải ảnh từ URL
    implementation(libs.coil)
    implementation(libs.coil.network.okhttp)

    // Bản đồ OpenStreetMap: B8 Bản đồ lịch trình (A22), D8 Chọn tọa độ (A24) dùng chung
    implementation(libs.osmdroid.android)

    // Chụp ảnh bằng camera: D6 chụp ảnh tour ở A14
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    testImplementation(libs.junit)
    testImplementation(libs.json)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // C5: Tạo và quét mã QR (dùng chung với E8 của Trúc Đào)
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // C7: WorkManager nhắc lịch (bỏ qua dòng này nếu file đã khai báo work-runtime-ktx)
    implementation("androidx.work:work-runtime-ktx:2.9.0")
}
