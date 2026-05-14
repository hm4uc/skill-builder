package com.example.skillbuilder.ui.getstarted

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skillbuilder.R

// ---------- Screen 1 ----------
@Composable
fun OnboardingScreen1(
    onNextClick: () -> Unit = {},
    onSkipClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_ai_plan),
                contentDescription = "AI Learning Plan",
                modifier = Modifier.size(250.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "Lộ trình học cá nhân hóa",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 27.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "AI sẽ tạo lộ trình học tối ưu dựa trên mục tiêu và trình độ của bạn",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                fontSize = 16.sp

            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onSkipClick) {
                Text("Bỏ qua")
            }

            Button(
                onClick = onNextClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Text("Tiếp theo")
            }
        }
    }
}

// ---------- Screen 2 ----------
@Composable
fun OnboardingScreen2(
    onNextClick: () -> Unit = {},
    onSkipClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_ai_learn),
                contentDescription = "AI Learning Method",
                modifier = Modifier.size(250.dp)
            )

            Text(
                "Phương pháp ghi nhớ tối ưu",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 27.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "AI tạo bài học theo phương pháp spaced repetition giúp bạn nhớ lâu hơn 300%",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                fontSize = 16.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onSkipClick) {
                Text("Bỏ qua")
            }

            Button(
                onClick = onNextClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Text("Tiếp theo")
            }
        }
    }
}

// ---------- Screen 3 ----------
@Composable
fun OnboardingScreen3(
    onGetStartedClick: () -> Unit = {},
    onSkipClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_ai_stats),
                contentDescription = "AI Learning Analytics",
                modifier = Modifier.size(250.dp)
            )

            Text(
                "Theo dõi tiến độ thông minh",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 27.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "AI phân tích hiệu quả học tập và đưa ra đánh giá để bạn cải thiện liên tục",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                fontSize = 16.sp
            )
        }

        Button(
            onClick = onGetStartedClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text("Bắt đầu học ngay")
        }
    }
}

@Preview(name = "Onboarding 1", showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreen1Preview() {
    OnboardingScreen1()
}

@Preview(name = "Onboarding 2", showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreen2Preview() {
    OnboardingScreen2()
}

@Preview(name = "Onboarding 3", showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreen3Preview() {
        OnboardingScreen3()
}

