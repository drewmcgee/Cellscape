package org.example;

import java.util.ArrayList;
import java.util.List;

public class DirtyBuffer implements DirtyWriter {
    private static List<int[]> changeLog = new ArrayList<int[]>();

    @Override
    public void write(int x, int y) {
        changeLog.add(new int[]{x, y});
    }

    public void clear() {
        changeLog.clear();
    }

    public List<int[]> getChangeLog() {
        return changeLog;
    }
}
