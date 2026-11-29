package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context and verify catalog`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("IRON FIGHT", appName)
    assertEquals(75, com.example.model.GameCatalog.items.size)
    assertEquals(24, com.example.model.GameCatalog.skills.size)
    assertEquals(16, com.example.model.GameCatalog.monsters.size)
    assertEquals(6, com.example.model.GameCatalog.zones.size)
  }
}
