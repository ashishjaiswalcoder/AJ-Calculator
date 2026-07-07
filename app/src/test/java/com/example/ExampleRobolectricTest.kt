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
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Glass Calculator", appName)
  }

  @Test
  fun `test math parser with special minus`() {
    val expr = "10−4"
    val sanitized = expr.replace("−", "-")
    val result = MathParser(sanitized).parse()
    assertEquals(6.0, result, 0.001)
  }
}
