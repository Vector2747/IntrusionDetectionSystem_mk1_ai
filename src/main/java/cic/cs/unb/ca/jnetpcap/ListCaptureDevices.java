package cic.cs.unb.ca.jnetpcap;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapIf;

import java.util.ArrayList;
import java.util.List;

public final class ListCaptureDevices {

    private ListCaptureDevices() {
    }

    public static void main(String[] args) {
        List<PcapIf> devices = new ArrayList<>();
        StringBuilder errbuf = new StringBuilder();

        int result = Pcap.findAllDevs(devices, errbuf);

        if (result != Pcap.OK) {
            System.err.println("PCAP_ERROR\t" + errbuf);
            System.exit(1);
        }

        for (int i = 0; i < devices.size(); i++) {
            PcapIf device = devices.get(i);

            System.out.println(
                "PCAP_DEVICE\t" + i
                + "\t" + device.getName()
                + "\t" + device.getDescription()
            );
        }

        if (devices.isEmpty()) {
            System.err.println(
                "Aucun périphérique trouvé. Vérifier Npcap et ses permissions."
            );
        }
    }
}