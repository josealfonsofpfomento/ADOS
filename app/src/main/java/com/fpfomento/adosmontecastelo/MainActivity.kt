package com.fpfomento.adosmontecastelo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fpfomento.adosmontecastelo.ui.theme.ADOSMontecasteloTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ADOSMontecasteloTheme {


            }
        }
    }
}

@Preview
@Composable
fun Column() {
    ADOSMontecasteloTheme {
        Box(modifier = Modifier.height(500.dp)) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .size(40.dp, 80.dp)
                        .background(Color.Magenta)
                )
                Box(
                    Modifier
                        .width(40.dp)
                        .weight(1f)
                        .background(Color.Yellow)
                )
                Box(
                    Modifier
                        .size(40.dp, 80.dp)
                        .weight(1f, fill = false)
                        .background(Color.Green)
                )
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ADOSMontecasteloTheme {
        Greeting("Android")
    }
}