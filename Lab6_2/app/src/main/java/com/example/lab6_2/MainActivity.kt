
package com.example.lab6_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ArtSpaceScreen()
            }
        }
    }
}

@Composable
fun ArtSpaceScreen() {
    var currentImage by remember { mutableIntStateOf(0) }

    val images = listOf(
        R.drawable.art_1,
        R.drawable.art_2,
        R.drawable.art_3
    )

    val titles = listOf(
        "art_1.jpg",
        "art_2.jpg",
        "art_3.jpg"
    )

    val authors = listOf(
        ":)",
        ":)",
        ":("
    )

    val isLandscape =
        LocalConfiguration.current.screenWidthDp >
                LocalConfiguration.current.screenHeightDp

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                ArtworkImage(
                    image = images[currentImage],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ArtworkDescription(
                        title = titles[currentImage],
                        author = authors[currentImage]
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    NavigationButtons(
                        onPrevious = {
                            currentImage =
                                (currentImage - 1 + images.size) % images.size
                        },
                        onNext = {
                            currentImage =
                                (currentImage + 1) % images.size
                        }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ArtworkImage(
                    image = images[currentImage],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                ArtworkDescription(
                    title = titles[currentImage],
                    author = authors[currentImage]
                )

                Spacer(modifier = Modifier.height(24.dp))

                NavigationButtons(
                    onPrevious = {
                        currentImage =
                            (currentImage - 1 + images.size) % images.size
                    },
                    onNext = {
                        currentImage =
                            (currentImage + 1) % images.size
                    }
                )
            }
        }
    }
}

@Composable
fun ArtworkImage(image: Int, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = image),
        contentDescription = null,
        modifier = modifier.padding(8.dp),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun ArtworkDescription(title: String, author: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = author,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun NavigationButtons(
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Button(onClick = onPrevious) {
            Text("Назад")
        }

        Button(onClick = onNext) {
            Text("Вперёд")
        }
    }
}
