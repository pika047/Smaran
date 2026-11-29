package com.smaran.core.ui.component

import org.junit.Assert.assertEquals
import org.junit.Test

/** The hour arrows walk round the 12-hour face; AM/PM only changes with the AM and PM buttons. */
class TimeChooserTest {
    @Test fun `9 am up is 10 am`() = assertEquals(10, stepHour12(9, +1))
    @Test fun `5 pm down is 4 pm`() = assertEquals(16, stepHour12(17, -1))
    @Test fun `11 am up is 12 am, staying on the AM side`() = assertEquals(0, stepHour12(11, +1))
    @Test fun `12 pm down is 11 pm, staying on the PM side`() = assertEquals(23, stepHour12(12, -1))
    @Test fun `12 am down is 11 am`() = assertEquals(11, stepHour12(0, -1))
}
