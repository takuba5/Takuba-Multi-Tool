package pl.takuba.modules.local.tools;

import pl.takuba.modules.local.LocalTool;
import java.io.File;


public class DiskInformation implements LocalTool {

    @Override
    public String getName() {
        return "Disk Information";
    }

    @Override
    public String getDescription() {
        return "Displays available disk drives and their total, free and usable storage space.";
    }

    @Override
    public String getInputLabel() {
        return "No input required. Press button RUN";
    }

    @Override
    public String execute(String input) {
        StringBuilder result = new StringBuilder();
        result.append("===== DISK INFORMATION =====\n");

        File[] drives = File.listRoots();
        if (drives == null || drives.length == 0) {
            return "No disk drives found.";
        }
        double gb = (1024.0 * 1024 *1024);
        for(File drive: drives){
            result.append("Drive: ").append(drive.getPath()).append("\n");
            result.append("Total space: ").append(drive.getTotalSpace()/gb).append(" GB\n");
            result.append("Free space: ").append(drive.getFreeSpace()/gb).append(" GB\n");
            result.append("Usable space: ").append(drive.getUsableSpace()/gb).append(" GB\n\n");
        }


        return result.toString();
    }
}