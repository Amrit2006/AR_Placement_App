package com.example.arplacementapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.arplacementapp.data.Drill
import com.example.arplacementapp.data.DrillRepository
import com.example.arplacementapp.ui.theme.ARPlacementAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ARPlacementAppTheme {
                AppNavigator()
            }
        }
    }
}

@Composable
fun AppNavigator() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "drill_list") {
        composable("drill_list") {
            DrillListScreen(navController = navController)
        }
        composable(
            route = "drill_detail/{drillId}",
            arguments = listOf(navArgument("drillId") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val drillId = backStackEntry.arguments?.getString("drillId")
            DrillDetailScreen(navController = navController, drillId = drillId)
        }
        // Inside AppNavigator, the composable for "ar_view"
        composable(
            route = "ar_view/{drillId}",
            arguments = listOf(navArgument("drillId") { type = NavType.StringType })
        ) { backStackEntry ->
            val drillId = backStackEntry.arguments?.getString("drillId")
            val context = LocalContext.current // Get context for starting activity

            // LaunchedEffect ensures this runs once when the composable enters composition
            // and drillId is available.
            LaunchedEffect(key1 = drillId) {
                val intent = Intent(context, ArExperienceActivity::class.java).apply {
                    putExtra("DRILL_ID_EXTRA", drillId)
                }
                context.startActivity(intent)
                // Optionally, pop this composable from backstack if you don't want to return to an empty screen
                // navController.popBackStack()
            }
            // You can show a loading indicator or message while the activity launches
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Launching AR Experience for Drill ID: $drillId...")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrillListScreen(navController: androidx.navigation.NavController) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Select Drill") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(DrillRepository.drills) { drill ->
                DrillListItem(drill = drill) {
                    navController.navigate("drill_detail/${drill.id}")
                }
            }
        }
    }
}

@Composable
fun DrillListItem(drill: Drill, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // You could add a small icon/image here if desired
            Text(text = drill.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrillDetailScreen(navController: androidx.navigation.NavController, drillId: String?) {
    val drill = remember(drillId) { DrillRepository.getDrillById(drillId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(drill?.name ?: "Drill Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (drill != null) {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.placeholder_image), // Replace with actual images if you add them
                    contentDescription = drill.name,
                    modifier = Modifier
                        .height(200.dp)
                        .fillMaxWidth()
                )
                Text("Description:", style = MaterialTheme.typography.titleMedium)
                Text(drill.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tips:", style = MaterialTheme.typography.titleMedium)
                Text(drill.tips, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        navController.navigate("ar_view/${drill.id}")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start AR Drill")
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Drill not found.")
            }
        }
    }
}

