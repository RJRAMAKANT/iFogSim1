package org.fog.fogcloudtest;

public class MetricsCollector {
	 public double latencyCloud, latencyFog, latencyLocal;
	    public double energyCloud, energyFog, energyLocal;

	    public void simulate() {
	        int dataSize = 1000;

	        latencyCloud = dataSize / 100.0;
	        latencyFog   = dataSize / 200.0;
	        latencyLocal = dataSize / 300.0;

	        energyCloud = 500;
	        energyFog   = 250;
	        energyLocal = 100;
	    }

	    public String getSummary() {
	        return "Cloud -> Latency: " + latencyCloud + ", Energy: " + energyCloud + "\n" +
	               "Fog   -> Latency: " + latencyFog   + ", Energy: " + energyFog   + "\n" +
	               "Local -> Latency: " + latencyLocal + ", Energy: " + energyLocal;
	    }

		
}
