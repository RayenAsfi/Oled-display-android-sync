package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.model.BleConnectionState
import com.example.model.DeviceTelemetry
import com.example.model.OledScreenMode
import com.example.model.SyncToggles
import com.example.ui.components.DeviceStatusCard
import com.example.ui.components.FeatureGrid
import com.example.ui.components.HighDensityHeader
import com.example.ui.components.OledDisplayPreview
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        OledDisplayPreview(
          telemetry = DeviceTelemetry(),
          currentMode = OledScreenMode.CALL,
          onSelectMode = {},
          onTestCall = {},
          onTestMessage = {},
          onTestPower = {},
          onTestMusic = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

