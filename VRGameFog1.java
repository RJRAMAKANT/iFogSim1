package org.fog.test.perfeval;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.chart.AxisPosition;
import org.apache.poi.xddf.usermodel.chart.ChartTypes;
import org.apache.poi.xddf.usermodel.chart.LegendPosition;
import org.apache.poi.xddf.usermodel.chart.XDDFCategoryAxis;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSourcesFactory;
import org.apache.poi.xddf.usermodel.chart.XDDFLineChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFNumericalDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFValueAxis;
import org.apache.poi.xssf.usermodel.XSSFChart;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.power.PowerHost;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.sdn.overbooking.BwProvisionerOverbooking;
import org.cloudbus.cloudsim.sdn.overbooking.PeProvisionerOverbooking;
import org.fog.application.*;
import org.fog.application.selectivity.FractionalSelectivity;
import org.fog.entities.*;
import org.fog.placement.*;
import org.fog.policy.AppModuleAllocationPolicy;
import org.fog.scheduler.StreamOperatorScheduler;
import org.fog.utils.*;
import org.fog.utils.distribution.DeterministicDistribution;
import java.io.FileOutputStream;
import java.io.File;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class VRGameFog1 {

    static List<FogDevice> fogDevices = new ArrayList<>();
    static List<Sensor> sensors = new ArrayList<>();
    static List<Actuator> actuators = new ArrayList<>();

    static boolean CLOUD = false;
    static int numOfDepts = 4;
    static int numOfMobilesPerDept = 6;
    static double EEG_TRANSMISSION_TIME = 5.1;

   /* public static void main(String[] args) {
        try {
            Log.disable();

            CloudSim.init(1, Calendar.getInstance(), false);

            String appId = "vr_game";
            FogBroker broker = new FogBroker("broker");

            Application application = createApplication(appId, broker.getId());
            application.setUserId(broker.getId());

            createFogDevices(broker.getId(), appId);

            ModuleMapping moduleMapping = ModuleMapping.createModuleMapping();
            moduleMapping.addModuleToDevice("connector", "cloud");

            Controller controller = new Controller("master-controller", fogDevices, sensors, actuators);

            controller.submitApplication(application, 0,
                    CLOUD
                            ? new ModulePlacementMapping(fogDevices, application, moduleMapping)
                            : new ModulePlacementEdgewards(fogDevices, sensors, actuators, application, moduleMapping));

            TimeKeeper.getInstance().setSimulationStartTime(Calendar.getInstance().getTimeInMillis());

            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            exportResultsToExcel();

            System.out.println("\n✔ Excel file generated: VR_EXCEL_DOWNLOAD.xlsx (inside project folder)");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/
    public static void main(String[] args) {

        try {
            Log.disable();
            CloudSim.init(1, Calendar.getInstance(), false);

            String appId = "vr_game";
            FogBroker broker = new FogBroker("broker");

            Application application = createApplication(appId, broker.getId());
            application.setUserId(broker.getId());

            createFogDevices(broker.getId(), appId);

            ModuleMapping moduleMapping = ModuleMapping.createModuleMapping();
            moduleMapping.addModuleToDevice("connector", "cloud");

            Controller controller = new Controller("master-controller", fogDevices, sensors, actuators);

            controller.submitApplication(application, 0,
                    CLOUD
                            ? new ModulePlacementMapping(fogDevices, application, moduleMapping)
                            : new ModulePlacementEdgewards(fogDevices, sensors, actuators, application, moduleMapping));

            TimeKeeper.getInstance().setSimulationStartTime(Calendar.getInstance().getTimeInMillis());
           
            System.out.println("Starting simulation...");

            CloudSim.startSimulation();   // runs full simulation
            System.out.println("DEBUG: Returned from simulation");
            CloudSim.stopSimulation();    // ensure simulation cleanup

            System.out.println("Simulation finished.");

            System.out.println("Starting Excel export...");
           // VRGameFog1.exportResultsToExcelStatic();       // ← NOW this WILL run
            System.out.println("Excel export finished.");

            
            


        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
            	//exportResultsToExcelStatic();   // ← ALWAYS EXECUTES
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }


    /* ================= EXCEL EXPORT ================= */



   /* public static void exportResultsToExcelStatic() throws Exception {

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("Simulation Results");

        int rowNum = 0;

        Row header = sheet.createRow(rowNum++);
        header.createCell(0).setCellValue("Metric");
        header.createCell(1).setCellValue("Value");


        double execTime = CloudSim.clock();
        Row r1 = sheet.createRow(rowNum++);
        r1.createCell(0).setCellValue("Execution Time");
        r1.createCell(1).setCellValue(execTime);


        double loopDelay =
            TimeKeeper.getInstance()
            .getLoopIdToCurrentAverage().values().iterator().next();

        Row r2 = sheet.createRow(rowNum++);
        r2.createCell(0).setCellValue("Application Loop Delay");
        r2.createCell(1).setCellValue(loopDelay);

 
        for (String tupleType :
                TimeKeeper.getInstance().getTupleTypeToAverageCpuTime().keySet()) {

            Row r = sheet.createRow(rowNum++);
            r.createCell(0).setCellValue(tupleType + " CPU Delay");
            r.createCell(1).setCellValue(
                TimeKeeper.getInstance().getTupleTypeToAverageCpuTime().get(tupleType)
            );
        }

  
        for (FogDevice dev : fogDevices) {
            Row r = sheet.createRow(rowNum++);
            r.createCell(0).setCellValue(dev.getName() + " Energy");
            r.createCell(1).setCellValue(dev.getEnergyConsumption());
        }


        double cloudCost = 0;
        for (FogDevice dev : fogDevices) {
            if (dev.getName().equals("cloud")) {
                cloudCost = dev.getTotalCost();
                break;
            }
        }

        Row costRow = sheet.createRow(rowNum++);
        costRow.createCell(0).setCellValue("Cloud Cost");
        costRow.createCell(1).setCellValue(cloudCost);

   
        Row netRow = sheet.createRow(rowNum++);
        netRow.createCell(0).setCellValue("Total Network Usage");
        netRow.createCell(1).setCellValue(NetworkUsageMonitor.getNetworkUsage());

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);

        String path = System.getProperty("user.dir") + "/VR_RESULTS.xlsx";
        FileOutputStream fos = new FileOutputStream(path);
        workbook.write(fos);
        fos.close();
        workbook.close();

        System.out.println("✅ Excel generated: " + path);
    }

*/


    public static void exportResultsToExcelStatic(Controller controller) {
        try {
            XSSFWorkbook workbook = new XSSFWorkbook();

            /* ================= SHEET 1 : LOOP DELAY ================= */
            XSSFSheet delaySheet = workbook.createSheet("Loop Delay");

            int row = 0;
            Row header = delaySheet.createRow(row++);
            header.createCell(0).setCellValue("Loop");
            header.createCell(1).setCellValue("Delay");

            for (Map.Entry<Integer, Double> e : controller.getLoopDelay().entrySet()) {
                Row r = delaySheet.createRow(row++);
                r.createCell(0).setCellValue("Loop " + e.getKey());
                r.createCell(1).setCellValue(e.getValue());
            }

            createLineChart(delaySheet, "Loop Delay Graph", 0, row - 1);


            /* ================= SHEET 2 : CPU TIME ================= */
            XSSFSheet cpuSheet = workbook.createSheet("CPU Time");

            row = 0;
            header = cpuSheet.createRow(row++);
            header.createCell(0).setCellValue("Tuple Type");
            header.createCell(1).setCellValue("CPU Time");

            for (Map.Entry<String, Double> e : controller.getTupleCpuTime().entrySet()) {
                Row r = cpuSheet.createRow(row++);
                r.createCell(0).setCellValue(e.getKey());
                r.createCell(1).setCellValue(e.getValue());
            }

            createLineChart(cpuSheet, "CPU Execution Graph", 0, row - 1);


            /* ================= SHEET 3 : ENERGY ================= */
            XSSFSheet energySheet = workbook.createSheet("Energy");

            row = 0;
            header = energySheet.createRow(row++);
            header.createCell(0).setCellValue("Device");
            header.createCell(1).setCellValue("Energy");

            for (FogDevice d : fogDevices) {
                Row r = energySheet.createRow(row++);
                r.createCell(0).setCellValue(d.getName());
                r.createCell(1).setCellValue(d.getEnergyConsumption());
            }

            createLineChart(energySheet, "Energy Consumption", 0, row - 1);


            /* ================= SHEET 4 : COST & NETWORK ================= */
            XSSFSheet summary = workbook.createSheet("Summary");

            Row r1 = summary.createRow(0);
            r1.createCell(0).setCellValue("Cloud Cost");
            r1.createCell(1).setCellValue(controller.getCloudCost());

            Row r2 = summary.createRow(1);
            r2.createCell(0).setCellValue("Network Usage");
            r2.createCell(1).setCellValue(controller.getNetworkUsage());


            /* ================= SAVE FILE ================= */
            //String path = System.getProperty("user.dir") + "/FINAL_FOG_RESULTS.xlsx";
            String path = "System.getProperty(\"user.dir\") + \"/FINAL_FOG_RESULTS"
                    + System.currentTimeMillis() + ".xlsx";

            FileOutputStream out = new FileOutputStream(path);
            workbook.write(out);
            out.close();
            workbook.close();

            System.out.println("\n✅ FINAL RESEARCH EXCEL GENERATED:");
            System.out.println(path);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void createLineChart(XSSFSheet sheet, String title, int startRow, int endRow) {

        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 3, 1, 10, 20);

        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText(title);

        XDDFCategoryAxis bottomAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
        XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);

        XDDFDataSource<String> x =
                XDDFDataSourcesFactory.fromStringCellRange(sheet, new CellRangeAddress(startRow + 1, endRow, 0, 0));

        XDDFNumericalDataSource<Double> y =
                XDDFDataSourcesFactory.fromNumericCellRange(sheet, new CellRangeAddress(startRow + 1, endRow, 1, 1));

        XDDFLineChartData data =
                (XDDFLineChartData) chart.createData(ChartTypes.LINE, bottomAxis, leftAxis);

        data.addSeries(x, y);
        chart.plot(data);
    }


    /* ================= FOG SETUP ================= */

    private static void createFogDevices(int userId, String appId) {
        FogDevice cloud = createFogDevice("cloud", 44800, 40000, 100, 10000, 0, 0.01, 16 * 103, 16 * 83.25);
        cloud.setParentId(-1);

        FogDevice proxy = createFogDevice("proxy-server", 2800, 4000, 10000, 10000, 1, 0, 107.339, 83.4333);
        proxy.setParentId(cloud.getId());
        proxy.setUplinkLatency(100);

        fogDevices.add(cloud);
        fogDevices.add(proxy);

        for (int i = 0; i < numOfDepts; i++)
            addGw(i + "", userId, appId, proxy.getId());
    }

    private static FogDevice addGw(String id, int userId, String appId, int parentId) {
        FogDevice dept = createFogDevice("d-" + id, 2800, 4000, 10000, 10000, 1, 0, 107.339, 83.4333);
        fogDevices.add(dept);
        dept.setParentId(parentId);
        dept.setUplinkLatency(4);

        for (int i = 0; i < numOfMobilesPerDept; i++) {
            FogDevice mobile = addMobile(id + "-" + i, userId, appId, dept.getId());
            mobile.setUplinkLatency(2);
            fogDevices.add(mobile);
        }
        return dept;
    }

    private static FogDevice addMobile(String id, int userId, String appId, int parentId) {
        FogDevice mobile = createFogDevice("m-" + id, 1000, 1000, 10000, 270, 3, 0, 87.53, 82.44);
        mobile.setParentId(parentId);

        Sensor eeg = new Sensor("s-" + id, "EEG", userId, appId, new DeterministicDistribution(EEG_TRANSMISSION_TIME));
        sensors.add(eeg);

        Actuator display = new Actuator("a-" + id, userId, appId, "DISPLAY");
        actuators.add(display);

        eeg.setGatewayDeviceId(mobile.getId());
        eeg.setLatency(6.0);

        display.setGatewayDeviceId(mobile.getId());
        display.setLatency(1.0);

        return mobile;
    }

    private static FogDevice createFogDevice(String name, long mips, int ram, long upBw, long downBw, int level,
            double ratePerMips, double busyPower, double idlePower) {

        List<Pe> peList = new ArrayList<>();
        peList.add(new Pe(0, new PeProvisionerOverbooking(mips)));

        PowerHost host = new PowerHost(FogUtils.generateEntityId(), new RamProvisionerSimple(ram),
                new BwProvisionerOverbooking(10000), 1000000, peList, new StreamOperatorScheduler(peList),
                new FogLinearPowerModel(busyPower, idlePower));

        List<Host> hostList = new ArrayList<>();
        hostList.add(host);

        FogDeviceCharacteristics ch = new FogDeviceCharacteristics("x86", "Linux", "Xen", host, 10.0, 3.0, 0.05,
                0.001, 0);

        FogDevice dev = null;
        try {
            dev = new FogDevice(name, ch, new AppModuleAllocationPolicy(hostList), new LinkedList<>(), 10, upBw, downBw,
                    0, ratePerMips);
        } catch (Exception e) {
            e.printStackTrace();
        }

        dev.setLevel(level);
        return dev;
    }

    private static Application createApplication(String appId, int userId) {

        Application app = Application.createApplication(appId, userId);

        app.addAppModule("client", 10);
        app.addAppModule("concentration_calculator", 10);
        app.addAppModule("connector", 10);

        app.addAppEdge("EEG", "client", 3000, 500, "EEG", Tuple.UP, AppEdge.SENSOR);
        app.addAppEdge("client", "concentration_calculator", 3500, 500, "_SENSOR", Tuple.UP, AppEdge.MODULE);
        app.addAppEdge("concentration_calculator", "client", 14, 500, "CONCENTRATION", Tuple.DOWN, AppEdge.MODULE);
        app.addAppEdge("client", "DISPLAY", 1000, 500, "SELF_STATE_UPDATE", Tuple.DOWN, AppEdge.ACTUATOR);

        app.addTupleMapping("client", "EEG", "_SENSOR", new FractionalSelectivity(0.9));
        app.addTupleMapping("concentration_calculator", "_SENSOR", "CONCENTRATION", new FractionalSelectivity(1.0));
        app.addTupleMapping("client", "CONCENTRATION", "SELF_STATE_UPDATE", new FractionalSelectivity(1.0));

        final AppLoop loop = new AppLoop(new ArrayList<String>() {{
            add("EEG");
            add("client");
            add("concentration_calculator");
            add("client");
            add("DISPLAY");
        }});

        app.setLoops(new ArrayList<AppLoop>() {{
            add(loop);
        }});

        return app;
    }
}