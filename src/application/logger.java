package application;

import java.util.List;
import java.util.ArrayList;

public class logger{
	
	static List<String> Logs = new ArrayList<>();
	
	static void AddLog(String s) {
		Logs.add(s);
	}
	
	static List<String> fetchLastNLogs(int n){
		List<String> LastLogs = new ArrayList<>();
		if(n == -1)n=Logs.size();
		for(int i=Logs.size()-1;i>=Math.max(0, Logs.size()-n);i--) {
			LastLogs.add(Logs.get(i));
		}
		
		return LastLogs;
	}
	
	static void clear() {
		Logs.clear();
	}
	
	
	
}