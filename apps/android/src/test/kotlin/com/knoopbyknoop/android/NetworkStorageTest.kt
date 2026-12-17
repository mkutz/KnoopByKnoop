package com.knoopbyknoop.android

import com.knoopbyknoop.core.IndexedNetworkType
import java.io.File
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/** The map layers cached by [NetworkStorage.mapLayer], see `map-planning`. */
class NetworkStorageTest {

  private val directory: File = Files.createTempDirectory("network-storage").toFile()
  private val storage = NetworkStorage(directory)
  private val network = IndexedNetworkType.values().first()

  @AfterTest fun deleteDirectory() = directory.deleteRecursively().let {}

  private fun layerFiles(): List<String> =
    File(directory, "networks").listFiles()?.map { it.name }.orEmpty().sorted()

  @Test
  fun `Build that does not finish`() {
    assertFailsWith<IllegalStateException> {
      storage.mapLayer(network, "courses", withGeometry = true) { out ->
        out.append("""{"type":"FeatureCollection","features":[""")
        error("out of memory")
      }
    }
    assertEquals(emptyList(), layerFiles())

    val file = storage.mapLayer(network, "courses", withGeometry = true) { it.append("{}") }

    assertEquals("{}", file.readText())
    assertEquals(listOf(file.name), layerFiles())
  }

  @Test
  fun `Same layer built twice at once`() {
    val firstStarted = CountDownLatch(1)
    val secondFinished = CountDownLatch(1)
    val first =
      Executors.newSingleThreadExecutor().submit<File> {
        storage.mapLayer(network, "courses", withGeometry = true) { out ->
          out.append("""{"type":""")
          firstStarted.countDown()
          secondFinished.await(10, TimeUnit.SECONDS)
          out.append(""""FeatureCollection"}""")
        }
      }
    firstStarted.await(10, TimeUnit.SECONDS)

    val second =
      storage.mapLayer(network, "courses", withGeometry = true) {
        it.append("""{"type":"FeatureCollection"}""")
      }
    secondFinished.countDown()

    assertEquals(second, first.get(10, TimeUnit.SECONDS))
    assertEquals("""{"type":"FeatureCollection"}""", second.readText())
    assertEquals(listOf(second.name), layerFiles())
  }

  @Test
  fun `a layer is written as UTF-8`() {
    val file =
      storage.mapLayer(network, "knot-badges", withGeometry = false) {
        it.append("""{"ref":"Zülpich – 1"}""")
      }

    assertEquals("""{"ref":"Zülpich – 1"}""", file.readText(Charsets.UTF_8))
    assertEquals(
      """{"ref":"Zülpich – 1"}""".encodeToByteArray().toList(),
      file.readBytes().toList(),
    )
  }

  @Test
  fun `a built layer is used again without building it`() {
    val first = storage.mapLayer(network, "lines", withGeometry = false) { it.append("first") }
    var built = false

    val again =
      storage.mapLayer(network, "lines", withGeometry = false) {
        built = true
        it.append("second")
      }

    assertEquals(first, again)
    assertEquals("first", again.readText())
    assertFalse(built)
  }
}
