package org.immregistries.lonestar.tools;

import org.junit.jupiter.api.Test;

/******************************************************************************/
/* ScheduleToolTest.java                                                      */
/*                                                                            */
/* Verifies schedule tool behavior through automated tests.                   */
/******************************************************************************/
class ScheduleToolTest {

    /**************************************************************************/
    /* Checks that all checked-in schedule sources pass validation.           */
    /**************************************************************************/
    @Test
    void validatesAllCheckedInScheduleSources() throws Exception {
        ScheduleTool.main(new String[] { "validate" });
    }
}