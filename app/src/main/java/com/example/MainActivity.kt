package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CharacterCreationScreen
import com.example.ui.screens.GameWorldScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          val viewModel: GameViewModel = viewModel()
          val uiState by viewModel.uiState.collectAsState()

          Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            if (uiState.showCharacterCreator || uiState.character == null) {
              CharacterCreationScreen(
                onCharacterCreated = { name, cls, gender, hairStyle, hairColor, eyeColor, outfitStyle, outfitColor, aura ->
                  viewModel.createCharacter(
                    name = name,
                    classType = cls,
                    gender = gender,
                    hairStyle = hairStyle,
                    hairColorHex = hairColor,
                    eyeColorHex = eyeColor,
                    outfitStyle = outfitStyle,
                    outfitColorHex = outfitColor,
                    auraType = aura
                  )
                }
              )
            } else {
              GameWorldScreen(viewModel = viewModel)
            }
          }
        }
      }
    }
  }
}

