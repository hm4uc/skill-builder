package com.example.skillbuilder.ui.onboarding

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skillbuilder.ui.profile.ProfileViewModel
import com.example.skillbuilder.ui.profile.UpdateResult
import kotlinx.coroutines.flow.collectLatest

@Composable
fun OnboardingProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onOnboardingComplete: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val isUpdating by viewModel.isUpdating.collectAsState()
    var fullName by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var job by remember { mutableStateOf("") }
    var field by remember { mutableStateOf("") }
    var freeTime by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    // Lắng nghe kết quả cập nhật từ ViewModel
    // Khi thành công, điều hướng đến HomeScreen
    LaunchedEffect(Unit) {
        viewModel.updateResult.collectLatest { result ->
            when (result) {
                is UpdateResult.Success -> {
                    onOnboardingComplete()
                }

                is UpdateResult.Error -> {
                    snackbarHostState.showSnackbar(result.message)
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Text(
                    text = "Chào mừng bạn mới!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Vui lòng cập nhật một vài thông tin để chúng tôi có thể cá nhân hóa trải nghiệm học tập của bạn.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Các trường nhập thông tin
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Họ và tên") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Tuổi") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = job,
                    onValueChange = { job = it },
                    label = { Text("Nghề nghiệp") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = field,
                    onValueChange = { field = it },
                    label = { Text("Lĩnh vực quan tâm") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = freeTime,
                    onValueChange = { freeTime = it },
                    label = { Text("Thời gian rảnh mỗi ngày (giờ)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(32.dp))

                // Nút Hoàn tất
                Button(
                    onClick = {
                        val ageInt = age.toIntOrNull() ?: 0
                        val freeTimeInt = freeTime.toIntOrNull() ?: 0
                        // Kiểm tra các trường bắt buộc
                        if (fullName.isNotBlank() && age.isNotBlank() && job.isNotBlank() && field.isNotBlank() && freeTime.isNotBlank()) {
                            viewModel.updateUserProfile(fullName, ageInt, job, field, freeTimeInt)
                        } else {
                            // TODO: Hiển thị lỗi yêu cầu nhập đủ thông tin
                        }
                    },
                    enabled = !isUpdating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(32.dp)
                ) {
                    if (isUpdating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Hoàn tất", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        // Khi bỏ qua, chúng ta vẫn phải đánh dấu là đã hoàn thành onboarding
                        // để không hiển thị lại màn này nữa.
                        // ViewModel sẽ lật cờ và sau đó `onOnboardingComplete` sẽ được gọi.
                        viewModel.markOnboardingAsSkipped()
                    }
                ) {
                    Text("Bỏ qua")
                }
            }
        }
    }
}