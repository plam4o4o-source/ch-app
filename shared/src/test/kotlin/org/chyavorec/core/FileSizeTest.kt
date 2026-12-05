package org.chyavorec.core

import org.chyavorec.core.FileSize.SizeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Размерите от `/data/files.json`: „Kb“ и „KB“ са едно и също; числото — с местния знак. */
class FileSizeTest {
    @Test fun unitsAnyCaseAndScript() {
        assertEquals(FileSize(393.1, SizeUnit.KB), FileSize.parse("393.1 KB"))
        assertEquals(FileSize(988.2, SizeUnit.KB), FileSize.parse("988.2 Kb"))
        assertEquals(FileSize(988.2, SizeUnit.KB), FileSize.parse(" 988.2kb "))
        assertEquals(FileSize(4.1, SizeUnit.MB), FileSize.parse("4.1 MB"))
        assertEquals(FileSize(4.1, SizeUnit.MB), FileSize.parse("4,1 Mb"))
        assertEquals(FileSize(4.1, SizeUnit.MB), FileSize.parse("4,1 МБ"))
        assertEquals(FileSize(12.0, SizeUnit.KB), FileSize.parse("12 кб"))
        assertEquals(FileSize(2.0, SizeUnit.GB), FileSize.parse("2 GiB"))
        assertEquals(FileSize(512.0, SizeUnit.B), FileSize.parse("512 байта"))
        assertEquals(FileSize(512.0, SizeUnit.B), FileSize.parse("512"))
    }

    @Test fun largeValuesMoveToTheNextUnit() {
        assertEquals(FileSize(2.0, SizeUnit.MB), FileSize.parse("2048 KB"))
        assertEquals(FileSize(1.5, SizeUnit.KB), FileSize.parse("1536 B"))
        assertEquals(FileSize(1023.0, SizeUnit.KB), FileSize.parse("1023 KB"))
    }

    @Test fun notASize() {
        assertNull(FileSize.parse(null))
        assertNull(FileSize.parse(""))
        assertNull(FileSize.parse("около 1 MB"))
        assertNull(FileSize.parse("1 TB"))
        assertNull(FileSize.parse("2019 г."))
        assertNull(FileSize.parse("PDF"))
    }

    @Test fun numberWithLocalSeparator() {
        assertEquals("988,2", FileSize(988.2, SizeUnit.KB).number(','))
        assertEquals("393.1", FileSize(393.1, SizeUnit.KB).number('.'))
        assertEquals("4", FileSize(4.0, SizeUnit.MB).number(','))
        assertEquals("1,3", FileSize.parse("1.25 MB")!!.number(','))
        assertEquals("512", FileSize(512.0, SizeUnit.B).number(','))
        assertEquals("1,5", FileSize.parse("1536 KB")!!.number(','))
        // 10 → „10“, не „1E+1“ (stripTrailingZeros).
        assertEquals("10", FileSize(10.0, SizeUnit.MB).number(','))
    }
}
