package view;

public interface ISimuUI {
	
	// Kontrolleri tarvitsee syötteitä, jotka se välittää Moottorille
	public double getTime();
	public long getDelay();
	public int getTableAmount();
	public int getWaiterAmount();
	public int getChefAmount();
	
	//Kontrolleri antaa käyttöliittymälle tuloksia, joita Moottori tuottaa 
	public void setEndTime(double aika);
	
	// Kontrolleri tarvitsee  
	public IVisualization getVisu();

	void updateRevenue(double totalRevenue);

	void updateExpenses(double totalExpenses);

	void updateNetProfit(double netProfit);

	void updateTime(double time);

	void updateCustomersArrived(int amount);

	void updateTakeAwaysArrived(int amount);

	void updateCustomersServed(int amount);

	void updateTakeAwaysServed(int amount);

	void updateCustomerThroughput(double throughput);

	void updateTakeAwayThroughput(double throughput);

	void updateBusyTime(double busyTime);
}
