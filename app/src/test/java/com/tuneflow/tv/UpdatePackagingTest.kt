package com.tuneflow.tv

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class UpdatePackagingTest {
    @Test
    fun `every published variant can install its updates`() {
        val manifests = File("src").walkTopDown().filter { it.name == "AndroidManifest.xml" }.toList()
        val main = File("src/main/AndroidManifest.xml").readText()

        assertTrue(main.contains("android.permission.REQUEST_INSTALL_PACKAGES"))
        assertTrue(main.contains("androidx.core.content.FileProvider"))
        // A variant that removes one of them makes the update button crash that application.
        assertTrue(manifests.none { it.readText().contains("tools:node=\"remove\"") })
    }
}
