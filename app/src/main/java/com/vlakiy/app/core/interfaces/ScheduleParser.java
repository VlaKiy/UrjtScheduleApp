package com.vlakiy.app.core.interfaces;

import com.vlakiy.app.core.ScheduleEntities.ScheduleGroup;

import java.io.IOException;

public interface ScheduleParser {
    ScheduleGroup[] getGroupsData() throws IOException, IndexOutOfBoundsException;
    public String getTableFilename();
}
