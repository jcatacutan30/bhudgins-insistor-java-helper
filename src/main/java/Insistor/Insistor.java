package Insistor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

import JLog2.JLog;

public class Insistor<T> {
	
	private InsistAction<T> action;
	private int timeout;
	private int maxRetries;
	private String name;
	private Collection<Exception> errors ;

//	public Insistor(InsistAction<T> action) {
//		this(action, defaultTimeout, defaultMaxRetries, defaultActionName);
//	}

	
	/**
	 * 
	 * @param action
	 * @param timeout
	 * @param maxRetries
	 * @param name
	 */
	public Insistor(InsistAction<T> action, int timeout, int maxRetries, String name) {
		this.action = action;
		this.maxRetries = maxRetries;
		this.timeout = timeout;
		this.name = name;
		this.errors = new ArrayList<>();
	}
	
	public Collection<Exception> getErrors() {
		return errors;
	}
	
	public T run() throws Exception {
		
		int retries = -1;
		
		while (true) {
			
			retries++;
			if (maxRetries > 0 && retries == maxRetries) {
				
				String errMsg = "";
				for (Exception exc : getErrors())
					errMsg = errMsg + exc.getMessage() + System.lineSeparator();

				JLog.error("Insisted Action Error");
				throw new Exception(errMsg);
			}
			
			try {
				
				return action.start();
			}
			catch (Exception exc) {
				
				if (maxRetries == 0)
					JLog.printStackTrace(exc);
				else
					errors.add(exc);

				JLog.debug("Retrying: " + name);
				
				try { TimeUnit.SECONDS.sleep(timeout); }
				catch (Exception exc1) { errors.add(exc1); }
			}
		}
	}
	
	static int defaultTimeout = 2;
	public static void setDefaultTimeout(int to) {
		defaultTimeout = to;
	}
	
	static int defaultMaxRetries = 3;
	public static void setDefaultMaxRetries(int mr) {
		defaultMaxRetries = mr;
	}
	
	static String defaultActionName = "action";
	public static void setDefaultActionName(String nm) {
		defaultActionName = nm;
	}
}
