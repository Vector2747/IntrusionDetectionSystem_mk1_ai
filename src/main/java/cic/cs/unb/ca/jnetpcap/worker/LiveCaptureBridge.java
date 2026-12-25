package cic.cs.unb.ca.jnetpcap.worker;

import cic.cs.unb.ca.jnetpcap.BasicFlow;

public final class LiveCaptureBridge {

    private LiveCaptureBridge() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || args[0].trim().isEmpty()) {
            System.err.println("Usage: LiveCaptureBridge <device>");
            System.exit(2);
        }

        final String device = args[0];
        final TrafficFlowWorker worker = new TrafficFlowWorker(device);

        worker.addPropertyChangeListener(event -> {
            String property = event.getPropertyName();

            if (TrafficFlowWorker.PROPERTY_FLOW.equals(property)) {
                Object value = event.getNewValue();

                if (value instanceof BasicFlow) {
                    BasicFlow flow = (BasicFlow) value;

                    System.out.println(
                        "IDS_FLOW\t" + flow.dumpFlowBasedFeaturesEx()
                    );
                    System.out.flush();
                }
            } else if ("progress".equals(property)) {
                System.err.println(
                    "IDS_STATUS\t" + event.getNewValue()
                );
            }
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            worker.cancel(true);
        }, "ids-live-shutdown"));

        System.err.println("IDS_STATUS\tstarting\t" + device);

        worker.execute();

        try {
            String result = worker.get();
            System.err.println("IDS_STATUS\tstopped\t" + result);
        } catch (java.util.concurrent.CancellationException e) {
            System.err.println("IDS_STATUS\tcancelled");
        }
    }
}