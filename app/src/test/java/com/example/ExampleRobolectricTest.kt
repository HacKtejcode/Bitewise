package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AccountStatus
import com.example.data.model.CrowdLevel
import com.example.data.model.UserRole
import com.example.data.repository.BiteWiseRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read app name from strings resource`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("BiteWise", appName)
  }

  @Test
  fun `login with valid mall admin credentials succeeds`() {
    val repo = BiteWiseRepository()
    val result = repo.login("admin@grandgalleria.com", "admin123")
    assertTrue(result.isSuccess)
    val user = result.getOrNull()
    assertNotNull(user)
    assertEquals(UserRole.MALL_ADMIN, user?.role)
    assertEquals(AccountStatus.ACTIVE, user?.status)
    assertEquals(user, repo.currentUser.value)
  }

  @Test
  fun `login with invalid password fails`() {
    val repo = BiteWiseRepository()
    val result = repo.login("admin@grandgalleria.com", "wrongpass")
    assertTrue(result.isFailure)
  }

  @Test
  fun `vendor sign-up creates pending approval account and requires mall admin approval`() {
    val repo = BiteWiseRepository()
    val regResult = repo.register(
      name = "Luigi",
      email = "luigi@pastafan.com",
      password = "mypassword",
      role = UserRole.FOOD_VENDOR,
      mallId = "mall-1",
      proposedStallName = "Luigi Fresh Pasta",
      proposedCuisine = "Italian Pasta"
    )
    assertTrue(regResult.isSuccess)
    val newUser = regResult.getOrNull()
    assertEquals(AccountStatus.PENDING_APPROVAL, newUser?.status)

    // Cannot log in while pending
    val loginResult = repo.login("luigi@pastafan.com", "mypassword")
    assertTrue("Pending vendor should not be allowed to log in", loginResult.isFailure)

    // Mall Admin approves vendor
    repo.approveVendor(newUser!!.id, "FC-110")

    // Now login succeeds
    val approvedLogin = repo.login("luigi@pastafan.com", "mypassword")
    assertTrue("Approved vendor can log in", approvedLogin.isSuccess)
    val approvedUser = approvedLogin.getOrNull()
    assertEquals(AccountStatus.ACTIVE, approvedUser?.status)
    assertNotNull(approvedUser?.vendorId)
  }

  @Test
  fun `customer registration is active immediately`() {
    val repo = BiteWiseRepository()
    val regResult = repo.register(
      name = "Sarah Diner",
      email = "sarah@gmail.com",
      password = "sarahpass",
      role = UserRole.CUSTOMER,
      mallId = null,
      proposedStallName = null,
      proposedCuisine = null
    )
    assertTrue(regResult.isSuccess)
    val user = regResult.getOrNull()
    assertEquals(AccountStatus.ACTIVE, user?.status)
    assertEquals(UserRole.CUSTOMER, user?.role)
    assertEquals(user, repo.currentUser.value)
  }
}
