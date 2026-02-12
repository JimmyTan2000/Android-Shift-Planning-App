package com.example.shiftplanningapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.shiftplanningapp.ui.components.BottomIconRow
import com.example.shiftplanningapp.ui.components.TopBar
import com.example.shiftplanningapp.model.PendingRequest
import com.example.shiftplanningapp.viewmodel.ViewModelManager
import kotlinx.coroutines.delay

@Composable
fun AdminDashboardScreen(vmManager: ViewModelManager, navController: NavHostController) {
    // Read the list directly.
    // Since it's a StateList, Compose observes it automatically.
    val requests = vmManager.shiftVM.pendingRequests

    Column(Modifier.fillMaxSize().background(Color.White)) {
        TopBar(showBack = false, title = "Pending Approvals")

        if (requests.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No pending requests.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Use a key to help Compose identify items correctly during removal
                items(
                    items = requests,
                    key = { "${it.dayIndex}-${it.weekOffset}-${it.slot}-${it.entry.username}" }
                ) { req ->
                    RequestCard(
                        req = req,
                        onApprove = { vmManager.shiftVM.approveShift(req) },
                        onReject = { vmManager.shiftVM.rejectShift(req) }
                    )
                }
            }
        }

        BottomIconRow(vmManager, navController)
    }
}

// Enum to track the local animation state of the card
enum class CardStatus { NORMAL, APPROVED, REJECTED }

@Composable
fun RequestCard(req: PendingRequest, onApprove: () -> Unit, onReject: () -> Unit) {
    // Local state to manage the visual transition
    var cardStatus by remember { mutableStateOf(CardStatus.NORMAL) }

    // Constants for colors
    val approvedColor = Color(0xFFC8E6C9) // Light Green
    val rejectedColor = Color(0xFFFFCDD2) // Light Red
    val normalColor = Color(0xFFF5F5F5)   // Light Gray

    // Decide background color based on status
    val backgroundColor = when (cardStatus) {
        CardStatus.APPROVED -> approvedColor
        CardStatus.REJECTED -> rejectedColor
        CardStatus.NORMAL -> normalColor
    }

    LaunchedEffect(cardStatus) {
        if (cardStatus == CardStatus.APPROVED) {
            delay(1000)
            onApprove()
        } else if (cardStatus == CardStatus.REJECTED) {
            delay(1000)
            onReject()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (cardStatus == CardStatus.NORMAL) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // [CHANGED] Metadata Column
                Column(Modifier.weight(1f)) {
                    Text(text = req.entry.username, fontWeight = FontWeight.Bold, fontSize = 18.sp)

                    // Spacer for a little breathing room
                    Spacer(modifier = Modifier.height(4.dp))

                    // Line 1: Date (Always on its own line)
                    Text(text = req.dateDisplay, color = Color.Gray, fontSize = 14.sp)

                    // Line 2: Shift Slot (Always on its own line below date)
                    // This ensures "NIGHT" and "MORNING" look exactly the same
                    Text(text = req.slot.toString(), color = Color.Gray, fontSize = 14.sp)
                }

                Row {
                    Button(
                        onClick = { cardStatus = CardStatus.REJECTED },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Reject")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { cardStatus = CardStatus.APPROVED },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Approve")
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (cardStatus == CardStatus.APPROVED) "Approved" else "Rejected",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black
                )
            }
        }
    }
}