package pl.takuba.modules.local.tools;

import oshi.hardware.*;
import oshi.spi.*;
import pl.takuba.modules.local.LocalTool;
import java.util.List;


public class HardwareInformation implements LocalTool {

    @Override
    public String getName() {
        return "Hardware Information";
    }

    @Override
    public String getDescription() {
        return "Displays information about the computer's CPU, RAM, GPU, motherboard and BIOS.";
    }

    @Override
    public String getInputLabel() {
        return "No input required (Press button RUN)";
    }

    @Override
    public String execute(String input) {

        StringBuilder result  = new StringBuilder();
        SystemInfoProvider systemInfoProvider = SystemInfoFactory.create();
        HardwareAbstractionLayer hardwareAbstractionLayer = systemInfoProvider.getHardware();

        result.append("===== HARDWARE INFORMATION =====\n\n\n");

        result.append("===== CPU (PROCESSOR) =====\n");
        result.append(cpuInfo(hardwareAbstractionLayer.getProcessor())).append("\n\n");


        result.append("===== MEMORY =====\n");
        result.append(ramInfo(hardwareAbstractionLayer.getMemory())).append("\n\n");

        result.append("===== GRAPHICS =====\n");
        result.append(gpuInfo(hardwareAbstractionLayer.getGraphicsCards())).append("\n\n");

        result.append("===== MOTHERBOARD =====\n");
        result.append(motherboardInfo(hardwareAbstractionLayer.getComputerSystem())).append("\n\n");

        result.append("===== BIOS =====\n");
        result.append(biosInfo(hardwareAbstractionLayer.getComputerSystem()));

        return result.toString();
    }

    private String cpuInfo(CentralProcessor processor){
        StringBuilder result = new StringBuilder();
        CentralProcessor.ProcessorIdentifier identifier = processor.getProcessorIdentifier();



        result.append("Name: ").append(identifier.getName()).append("\n");
        result.append("Vendor: ").append(identifier.getVendor()).append("\n");
        result.append("Physical Cores: ").append(processor.getPhysicalProcessorCount()).append("\n");
        result.append("Logical Cores: ").append(processor.getLogicalProcessorCount());

        long maxHZ = processor.getMaxFreq();
        if(maxHZ>0){
            double maxFrexGHz = maxHZ /1000000000.0;
            result.append(String.format("Max Frequency:    %.2f GHz (%d Hz)%n", maxFrexGHz, maxHZ)).append("\n");
        }

        return result.toString();
    }

    private String ramInfo(GlobalMemory memory){
        StringBuilder result  = new StringBuilder();

        long total = memory.getTotal();
        long available = memory.getAvailable();
        long used = total - available;
        long pageSize = memory.getPageSize();

        double gb = 1024*1024*1024;

        result.append("Total RAM: ").append(total/gb).append(" GB \n");
        result.append("Used RAM: ").append(used/gb).append(" GB\n");
        result.append("Available: ").append(available/gb).append(" GB\n");
        result.append("Page Size: ").append(pageSize).append(" bytes\n");

        return result.toString();
    }

    private String gpuInfo(List<GraphicsCard> graphicsCardList){
        StringBuilder result = new StringBuilder();

        if(graphicsCardList.isEmpty()){
            return "No graphics cards detected.";
        }
        double gb = 1024.0 * 1024.0 * 1024.0;

        for(GraphicsCard list:graphicsCardList){
            result.append("GPU name: ").append(list.getName()).append("\n");
            result.append("Vendor: ").append(list.getVendor()).append("\n");
            result.append("Device ID: ").append(list.getDeviceId()).append("\n");
            result.append("VRAM: ").append(list.getVRam() / gb).append(" GB\n\n");
        }

        return result.toString();
    }

    private String motherboardInfo(ComputerSystem  computerSystem){
        StringBuilder result = new StringBuilder();
        result.append("Manufacturer: ").append(computerSystem.getManufacturer()).append("\n");
        result.append("Model: ").append(computerSystem.getModel()).append("\n");

        return  result.toString();

    }
    private String biosInfo(ComputerSystem computerSystem){
        StringBuilder result = new StringBuilder();
        Firmware firmware = computerSystem.getFirmware();

        result.append("Manufacturer: ").append(firmware.getManufacturer()).append("\n");
        result.append("Name: ").append(firmware.getName()).append("\n");
        result.append("Version: ").append(firmware.getVersion()).append("\n");
        result.append("Release Date: ").append(firmware.getReleaseDate()).append("\n");


        return result.toString();
    }

}