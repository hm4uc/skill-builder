//package com.example.skillbuilder.ui.components
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import com.example.skillbuilder.data.remote.dto.Goal
//
//// Các trường dữ liệu cho 1 SkillCard
//@Composable
//fun SkillCard(
//    goal: Goal,
//    onStartCourse: () -> Unit,
//    onDeleteCourse: () -> Unit,
//    modifier: Modifier = Modifier,
//) {
//    // Tạo Card cho 1 Course
//    Card(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(12.dp),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp)
//        ) {
//            Text(
//                text = goal.title,
//                style = MaterialTheme.typography.titleLarge.copy(
//                    fontWeight = FontWeight.Bold
//                )
//            )
//            Spacer(modifier = Modifier.height(8.dp))
//            Row(
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.spacedBy(16.dp)
//            ) {
//                Text(
//                    text = "${goal.totalUnitCount} lessons",
//                    style = MaterialTheme.typography.bodyMedium
//                )
//                LinearProgressIndicator(
//                    progress = { goal.progressPercent.toFloat() / 100 },
//                    modifier = Modifier
//                        .weight(1f)
//                        .height(8.dp),
//                    color = MaterialTheme.colorScheme.primary,
//                    trackColor = com.example.skillbuilder.ui.theme.onPrimaryLight,
//                )
//                Text(
//                    text = "${goal.progressPercent}% complete",
//                    style = MaterialTheme.typography.bodyMedium
//                )
//            }
//            Spacer(modifier = Modifier.height(8.dp))
////            Text(
////                text = "${goal.startDate} - ${goal.endDate}",
////                style = MaterialTheme.typography.bodySmall,
////                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
////            )
////            Spacer(modifier = Modifier.height(16.dp))
//            Row(
//                horizontalArrangement = Arrangement.spacedBy(16.dp),
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Button(
//                    onClick = onStartCourse,
//                    modifier = Modifier.weight(1f),
//                    shape = RoundedCornerShape(8.dp)
//                ) {
//                    Text("Start Course")
//                }
//                OutlinedButton(
//                    onClick = onDeleteCourse,
//                    modifier = Modifier.weight(1f),
//                    shape = RoundedCornerShape(8.dp),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = MaterialTheme.colorScheme.error
//                    )
//                ) {
//                    Text("Delete Course")
//                }
//            }
//        }
//    }
//}