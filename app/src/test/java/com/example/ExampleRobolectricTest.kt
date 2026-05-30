package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.NCodeViewModel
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
    assertEquals("N-Code Generator", appName)
  }

  @Test
  fun `verify conversion logic`() {
    // K=1, L=2, M=3, N=4, O=5, P=6, Q=7, R=8, S=9, Z=0
    val viewModel = NCodeViewModel(ApplicationProvider.getApplicationContext())
    
    assertEquals("NK", viewModel.convertDigitsToNCode("1"))
    assertEquals("NKL", viewModel.convertDigitsToNCode("12"))
    assertEquals("NKLM", viewModel.convertDigitsToNCode("123"))
    assertEquals("NKLM + NZO", viewModel.convertDigitsToNCode("123 + 05"))
  }
}
