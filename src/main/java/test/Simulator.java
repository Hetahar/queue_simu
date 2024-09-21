package test;

import simu.framework.*;
import simu.framework.Trace;
import simu.model.MyEngine;

public class Simulator { //Tekstipohjainen
	public static void main(String[] args) {
		
		Trace.setTraceLevel(Trace.Level.INFO);
		Engine e = new MyEngine();
		e.setSimuTime(100);
		e.work();
		///
	}
}
